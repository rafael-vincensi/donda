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
