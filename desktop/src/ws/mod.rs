use std::sync::Arc;
use std::time::Duration;
use tokio::sync::mpsc;
use tokio::time::sleep;

use crate::api::ApiClient;
use crate::message::model::MessageResponse;
use crate::ws::client::{connect_ws, WsWireEvent};
use crate::ws::model::{WsEventType, WsOutboundType, WsSendMessageRequest};

pub mod client;
pub mod model;

pub struct WsSession {
    pub tx: mpsc::Sender<WsSendMessageRequest>,
    pub events: mpsc::Receiver<WsWireEvent>,
}

#[derive(Clone)]
pub enum WsIncomingEvent {
    Connected,
    NewMessage(MessageResponse),
    MessageUpdated(serde_json::Value),
    MessageDeleted(serde_json::Value),
    UserTyping(serde_json::Value),
    Error(serde_json::Value),
    ProtocolError(String),
}

pub trait TokenProvider: Send + Sync {
    fn token(&self) -> Option<String>;
}

impl TokenProvider for ApiClient {
    fn token(&self) -> Option<String> {
        ApiClient::token(self).map(str::to_owned)
    }
}

impl WsSession {
    pub fn connect_with_retry(api: &ApiClient) -> Self {
        let url = api.ws_url("ws");
        let token_provider: Arc<dyn TokenProvider> = Arc::new(api.clone());

        let (out_tx, mut out_rx) = mpsc::channel::<WsSendMessageRequest>(32);
        let (events_tx, events_rx) = mpsc::channel::<WsWireEvent>(64);
        let tx_monitor = out_tx.clone();

        tokio::spawn(async move {
            let mut backoff = Duration::from_secs(1);
            let mut pending: Option<WsSendMessageRequest> = None;

            loop {
                if tx_monitor.is_closed() {
                    break;
                }

                let (cycle_tx, cycle_rx) = mpsc::channel::<WsSendMessageRequest>(32);

                if let Some(msg) = pending.take() {
                    if cycle_tx.try_send(msg).is_err() {
                        sleep(backoff).await;
                        backoff = (backoff * 2).min(Duration::from_secs(15));
                        continue;
                    }
                }

                let token = token_provider.token();
                let ws_fut = connect_ws(url.clone(), token, cycle_rx, events_tx.clone());
                tokio::pin!(ws_fut);

                let mut res = Ok(());

                loop {
                    tokio::select! {
                        r = &mut ws_fut => {
                            res = r;
                            break;
                        }
                        maybe_msg = out_rx.recv() => {
                            match maybe_msg {
                                Some(msg) => {
                                    if let Err(err) = cycle_tx.try_send(msg) {
                                        pending = Some(err.into_inner());
                                        break;
                                    }
                                }
                                None => return,
                            }
                        }
                    }
                }

                if tx_monitor.is_closed() {
                    break;
                }

                if let Err(err) = res {
                    let _ = events_tx
                        .send(WsWireEvent::Message(Err(format!(
                            "WS disconnected ({err}), attempting to reconnect..."
                        ))))
                        .await;
                }

                sleep(backoff).await;
                backoff = (backoff * 2).min(Duration::from_secs(15));
            }
        });

        Self {
            tx: out_tx,
            events: events_rx,
        }
    }

    pub async fn send_message(&self, channel_id: uuid::Uuid, content: String) -> Result<(), String> {
        self.tx
            .send(WsSendMessageRequest {
                r#type: WsEventType::SendMessage,
                channel_id,
                message_id: None,
                content: Some(content),
            })
            .await
            .map_err(|e| format!("Failed to queue WS message: {e}"))
    }

    pub async fn next_event(&mut self) -> Option<WsIncomingEvent> {
        let item = self.events.recv().await?;
        Some(match item {
            WsWireEvent::Connected => WsIncomingEvent::Connected,
            WsWireEvent::Message(Err(err)) => WsIncomingEvent::ProtocolError(err),
            WsWireEvent::Message(Ok(msg)) => match msg.r#type {
                WsOutboundType::NewMessage => match serde_json::from_value::<MessageResponse>(msg.data) {
                    Ok(message) => WsIncomingEvent::NewMessage(message),
                    Err(err) => WsIncomingEvent::ProtocolError(format!("Invalid NEW_MESSAGE: {err}")),
                },
                WsOutboundType::MessageUpdated => WsIncomingEvent::MessageUpdated(msg.data),
                WsOutboundType::MessageDeleted => WsIncomingEvent::MessageDeleted(msg.data),
                WsOutboundType::UserTyping => WsIncomingEvent::UserTyping(msg.data),
                WsOutboundType::Error => WsIncomingEvent::Error(msg.data),
            },
        })
    }
}