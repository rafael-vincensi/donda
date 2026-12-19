use serde::Serialize;

#[derive(Serialize, Clone)]
pub struct CreateUserRequest {
    pub username: String,
    pub name: String,
    pub email: String,
    pub password: String,
}