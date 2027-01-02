pub mod client;
pub mod model;

use tokio::sync::mpsc;

use crate::api::ApiClient;
use client::{WsHandle, connect_ws};
use model::{WsEventType, WsOutboundType, WsResponseMessage, WsSendMessageRequest};
use crate::message::MessageResponse;

pub struct WsSession {
    pub handle: WsHandle,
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
    pub async fn connect(api: &ApiClient) -> Result<Self, String> {
        let url = api.ws_url("ws");
        let token = api.token().map(str::to_owned);

        let (out_tx, out_rx) = mpsc::channel::<WsSendMessageRequest>(32);
        let (events_tx, events_rx) = mpsc::channel::<Result<WsResponseMessage, String>>(64);

        tokio::spawn(async move {
            if let Err(err) = connect_ws(url, token, out_rx, events_tx).await {
                eprintln!("{err}");
            }
        });

        Ok(Self {
            handle: WsHandle { tx: out_tx },
            events: events_rx,
        })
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

    pub async fn send_message(&self, channel_id: uuid::Uuid, content: String) -> Result<(), String> {
        self.handle
            .tx
            .send(WsSendMessageRequest {
                r#type: WsEventType::SendMessage,
                channel_id,
                message_id: None,
                content: Some(content),
            })
            .await
            .map_err(|e| format!("Failed to send WS message: {e}"))
    }
}