use std::sync::Arc;
use std::time::Duration;
use tokio::sync::{Mutex, mpsc};
use tokio::time::sleep;

use crate::api::ApiClient;
use crate::message::model::MessageResponse;
use crate::ws::client::connect_ws;
use crate::ws::model::{WsEventType, WsOutboundType, WsResponseMessage, WsSendMessageRequest};

pub mod client;
pub mod model;

pub struct WsSession {
    pub tx: mpsc::Sender<WsSendMessageRequest>,
    pub events: mpsc::Receiver<Result<WsResponseMessage, String>>,
}

#[derive(Clone)]
pub enum WsIncomingEvent {
    NewMessage(MessageResponse),
    MessageUpdated(serde_json::Value),
    MessageDeleted(serde_json::Value),
    UserTyping(serde_json::Value),
    Error(serde_json::Value),
    ProtocolError(String),
}

impl WsSession {
    pub fn connect_with_retry(api: &ApiClient) -> Self {
        let url = api.ws_url("ws");
        let token = api.token().map(str::to_owned);

        let (out_tx, out_rx) = mpsc::channel::<WsSendMessageRequest>(32);
        let (events_tx, events_rx) = mpsc::channel::<Result<WsResponseMessage, String>>(64);

        let rx_shared = Arc::new(Mutex::new(out_rx));
        let tx_monitor = out_tx.clone();

        tokio::spawn(async move {
            let mut backoff = Duration::from_secs(1);

            loop {
                let (cycle_tx, cycle_rx) = mpsc::channel::<WsSendMessageRequest>(32);
                let rx_for_loop = Arc::clone(&rx_shared);

                let forwarder = tokio::spawn(async move {
                    let mut guard = rx_for_loop.lock().await;
                    while let Some(msg) = guard.recv().await {
                        if cycle_tx.send(msg).await.is_err() {
                            break;
                        }
                    }
                });

                let res = connect_ws(url.clone(), token.clone(), cycle_rx, events_tx.clone()).await;
                forwarder.abort();

                if tx_monitor.is_closed() {
                    break;
                }

                if let Err(err) = res {
                    let _ = events_tx
                        .send(Err(format!("WS disconnected ({err}), attempting to reconnect...")))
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
            Err(err) => WsIncomingEvent::ProtocolError(err),
            Ok(msg) => match msg.r#type {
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