use serde::Serialize;
use serde::Deserialize;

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
