use chrono::{DateTime, Utc};
use serde::{Deserialize, Serialize};
use uuid::Uuid;

#[derive(Serialize, Clone)]
pub struct SendMessage {
    pub content: String,
}

#[derive(Serialize, Deserialize, Clone)]
pub struct UpdateMessageRequest {
    pub content: String,
}

#[derive(Serialize, Deserialize, Clone)]
#[serde(rename_all = "camelCase")]
pub struct MessageResponse {
    pub id: Uuid,
    pub content: String,
    pub author_username: String,
    pub author_name: String,
    #[serde(default)]
    pub author_avatar: Option<String>,
    pub channel_id: Uuid,
    #[serde(default)]
    pub created_at: Option<DateTime<Utc>>,
    #[serde(default)]
    pub updated_at: Option<DateTime<Utc>>,
}