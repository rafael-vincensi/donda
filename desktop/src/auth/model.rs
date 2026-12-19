use serde::Serialize;
use serde::Deserialize;

#[derive(Serialize, Clone)]
pub struct LoginRequest {
    pub email: String,
    pub password: String
}