use serde::{Deserialize, Serialize};

#[derive(Serialize, Clone)]
pub struct SendMessage {
    pub content: String,
}

#[derive(Serialize, Deserialize, Clone)]
pub struct UpdateMessageRequest {
    pub content: String
}