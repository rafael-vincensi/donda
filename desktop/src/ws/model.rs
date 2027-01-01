use serde::{Deserialize, Serialize};
use uuid::Uuid;

#[derive(Debug, Clone, Serialize, Deserialize)]
#[serde(rename_all = "SCREAMING_SNAKE_CASE")]
pub enum WsEventType {
    SendMessage,
    UpdateMessage,
    DeleteMessage,
    Typing,
}

#[derive(Debug, Clone, Serialize, Deserialize)]
#[serde(rename_all = "SCREAMING_SNAKE_CASE")]
pub enum WsOutboundType {
    NewMessage,
    MessageUpdated,
    MessageDeleted,
    UserTyping,
    Error,
}

#[derive(Debug, Clone, Serialize)]
#[serde(rename_all = "camelCase")]
pub struct WsSendMessageRequest {
    pub r#type: WsEventType,
    pub channel_id: Uuid,
    pub message_id: Option<Uuid>,
    pub content: Option<String>,
}

#[derive(Debug, Clone, Deserialize)]
pub struct WsResponseMessage {
    pub r#type: WsOutboundType,
    pub data: serde_json::Value,
}