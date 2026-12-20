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
    
}