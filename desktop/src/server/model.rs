use serde::{Deserialize, Serialize};
use uuid::Uuid;

#[derive(Serialize, Clone)]
pub struct CreateServerRequest{
    pub name: String,
}

#[derive(Deserialize, Clone)]
#[serde(rename_all = "camelCase")]
pub struct ServerResponse {
    pub id: Uuid,
    pub name: String,
    pub invite_code: String,
    pub owner_id: Uuid,
    pub members_count: i64,
    pub max_members: i32,
}

#[derive(Deserialize, Clone)]
pub struct UpdateServerRequest {
    pub name: String
}

