use serde::{Deserialize, Serialize};
use uuid::Uuid;
use chrono::{DateTime, Utc};

#[derive(Serialize, Clone)]
pub struct CreateServerRequest{
    pub name: String,
}

#[derive(Serialize, Deserialize, Clone)]
#[serde(rename_all = "camelCase")]
pub struct ServerResponse {
    pub id: Uuid,
    pub name: String,
    pub invite_code: String,
    pub owner_id: Uuid,
    pub members_count: i64,
    pub max_members: i32,
    pub created_at: DateTime<Utc>,
    pub icon_url: Option<String>,
}

#[derive(Serialize, Deserialize, Clone)]
pub struct UpdateServerRequest {
    pub name: String
}

#[derive(Serialize, Deserialize, Clone)]
#[serde(rename_all = "camelCase")]
pub struct ServerMemberResponse {
    pub user_id: Uuid,
    pub username: String,
    pub name: String,
    pub server_role: ServerRole,
    pub joined_at: DateTime<Utc>,
}

#[derive(Serialize, Deserialize, Clone)]
#[serde(rename_all = "SCREAMING_SNAKE_CASE")]
#[serde(rename = "role")]
pub enum ServerRole {
    Owner,
    Member,
}