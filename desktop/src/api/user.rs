use uuid::Uuid;
use crate::api::ApiClient;
use crate::user::model::{UpdateUserRequest, UserResponse};

impl ApiClient {

    pub async fn update_profile(&self, username: String, name: String, bio: String, avatar_file: Option<(String, Vec<u8>, String)>) -> Result<UserResponse, String> {
        let url = self.url("users/me");
        let payload = UpdateUserRequest { username: Some(username), name: Some(name), bio: Some(bio) };

        let data_bytes = serde_json::to_vec(&payload)
            .map_err(|e| format!("Failed to serialize request payload: {e}"))?;

        let data_part = reqwest::multipart::Part::bytes(data_bytes)
            .file_name("data.json")
            .mime_str("application/json")
            .map_err(|e| format!("Invalid data part mime type: {e}"))?;

        let mut form = reqwest::multipart::Form::new().part("data", data_part);

        if let Some((file_name, bytes, mime)) = avatar_file {
            let file_part = reqwest::multipart::Part::bytes(bytes)
                .file_name(file_name)
                .mime_str(&mime)
                .map_err(|e| format!("Invalid file mime type: {e}"))?;

            form = form.part("file", file_part);
        }

        let resp = self
            .authed(self.http.patch(url).multipart(form))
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