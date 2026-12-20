use uuid::Uuid;
use crate::api::ApiClient;
use crate::user::model::{UpdateUserRequest, UserResponse};

impl ApiClient {

    pub async fn update_profile(&self, username: String, name: String, bio: String) -> Result<UserResponse, String> {
        let url = self.url("users/me");
        let payload = UpdateUserRequest { username: Some(username), name: Some(name), bio: Some(bio) };

        let resp = self
            .authed(self.http.patch(url).json(&payload))
            .send()
            .await
            .map_err(|e| format!("Connection failure during update: {e}"))?;

        Self::parse_response(resp, "Update failure").await
    }

    pub async fn find_user_by_id(&self, id: Uuid) -> Result<UserResponse, String> {
        let url = self.url(&format!("users/{id}"));

        let resp = self
            .authed(self.http.get(url))
            .send()
            .await
            .map_err(|e| format!("Connection failure during finding: {e}"))?;

        Self::parse_response(resp, "Find failure").await
    }

    pub async fn find_by_username(&self, username: String) -> Result<UserResponse, String> {
        let url = self.url(&format!("users/username/{username}"));

        let resp = self
            .authed(self.http.get(url))
            .send()
            .await
            .map_err(|e| format!("Connection failure during finding: {e}"))?;

        Self::parse_response(resp, "Find failure").await
    }

    pub async fn me(&self) -> Result<UserResponse, String> {
        let url = self.url("users/me");

        let resp = self
            .authed(self.http.get(url))
            .send()
            .await
            .map_err(|e| format!("Connection failure during finding actual profile: {e}"))?;

        Self::parse_response(resp, "Find actual profile failure").await
    }
}