use crate::api::ApiClient;
use crate::auth::{LoginRequest, LoginResponse};

impl ApiClient {
    pub async fn login(&self, email: String, password: String) -> Result<LoginResponse, String> {
        let url = self.url("/auth/login");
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
}