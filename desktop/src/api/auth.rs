use crate::api::ApiClient;
use crate::auth::{LoginRequest, LoginResponse, RefreshTokenRequest};
use crate::user::CreateUserRequest;
use crate::user::model::UserResponse;

impl ApiClient {
    pub async fn login(&self, email: String, password: String) -> Result<LoginResponse, String> {
        let url = self.url("auth/login");
        let payload = LoginRequest {email, password};

        let resp = self
            .http
            .post(url)
            .json(&payload)
            .send()
            .await
            .map_err(|e| format!("Connection failure during login: {e}"))?;

        Self::parse_response(resp, "Login failure").await
    }

    pub async fn register(&self, username: String, name: String, email: String, password: String) -> Result<UserResponse, String>{
        let url = self.url("auth/register");
        let payload = CreateUserRequest {username, name, email, password};

        let resp = self
            .http
            .post(url)
            .json(&payload)
            .send()
            .await
            .map_err(|e| format!("Connection failure during register: {e}"))?;

        Self::parse_response(resp, "Register failure").await
    }

    pub async fn refresh(&self, refresh_token: String) -> Result<LoginResponse, String> {
        let url = self.url("auth/refresh");
        let payload = RefreshTokenRequest{ refresh_token };

        let resp = self
            .http
            .post(url)
            .json(&payload)
            .send()
            .await
            .map_err(|e| format!("Connection failure during refresh token: {e}"))?;

        Self::parse_response(resp, "Refresh failure").await
    }

    pub async fn logout(&self,  refresh_token: String) -> Result<(), String> {
        let url = self.url("auth/logout");
        let payload = RefreshTokenRequest { refresh_token };

        let resp = self
            .http
            .post(url)
            .json(&payload)
            .send()
            .await
            .map_err(|e| format!("Connection failure during logout: {e}"))?;

        Self::parse_empty_response(resp, "Logout failure").await
    }
}