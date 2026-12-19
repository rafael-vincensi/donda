use serde::Serialize;
use serde::Deserialize;
use uuid::Uuid;

#[derive(Serialize, Clone)]
pub struct LoginRequest {
    pub email: String,
    pub password: String
}

#[derive(Deserialize, Clone)]
#[serde(rename_all = "camelCase")]
pub struct LoginResponse {
    pub token: String,
    pub refresh_token: String
}

#[derive(Serialize, Clone)]
#[serde(rename_all = "camelCase")]
pub struct RefreshTokenRequest {
    pub refresh_token: String
}