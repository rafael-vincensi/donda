use uuid::Uuid;
use crate::api::ApiClient;
use crate::server::CreateServerRequest;
use crate::server::model::{ServerMemberResponse, ServerResponse, UpdateServerRequest};

impl ApiClient {
    pub async fn create_server(&self, name: String) -> Result<ServerResponse, String> {
        let url = self.url("servers");
        let payload = CreateServerRequest { name };

        let resp = self
            .authed(self.http.post(url).json(&payload))
            .send()
            .await
            .map_err(|e| format!("Connection failure during create server: {e}"))?;

        Self::parse_response(resp, "Create server failure").await
    }

    pub async fn find_by_code(&self, invite_code: String) -> Result<ServerResponse, String> {
        let url = self.url(&format!("servers/{invite_code}"));
        let resp = self
             .authed(self.http.get(url))
             .send()
             .await
             .map_err(|e| format!("Connection failure during updating server: {e}"))?;

        Self::parse_response(resp, "Update server failure").await
    }

    pub async fn join_server(&self, invite_code: String) -> Result<ServerMemberResponse, String> {
        let url = self.url(&format!("servers/join/{invite_code}"));

        let resp = self
            .authed(self.http.post(url))
            .send()
            .await
            .map_err(|e| format!("Connection failure during join server: {e}"))?;

        Self::parse_response(resp, "Join server failure").await
    }

    pub async fn update_server(&self, server_id: Uuid, name: String, icon_file: Option<(String, Vec<u8>, String)>,) -> Result<ServerResponse, String> {
        let url = self.url(&format!("servers/{server_id}"));
        let payload = UpdateServerRequest { name };

        let data_bytes = serde_json::to_vec(&payload)
            .map_err(|e| format!("Failed to serialize request payload: {e}"))?;

        let data_part = reqwest::multipart::Part::bytes(data_bytes)
            .file_name("data.json")
            .mime_str("application/json")
            .map_err(|e| format!("Invalid data part mime type: {e}"))?;

        let mut form = reqwest::multipart::Form::new().part("data", data_part);

        if let Some((file_name, bytes, mime)) = icon_file {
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
            .map_err(|e| format!("Connection failure during server update: {e}"))?;

        Self::parse_response(resp, "Update server failure").await
    }

    pub async fn leave_server(&self, server_id: Uuid) -> Result<(), String> {
        let url = self.url(&format!("servers/{server_id}/leave"));

        let resp = self
            .authed(self.http.delete(url))
            .send()
            .await
            .map_err(|e| format!("Connection failure during leave server: {e}"))?;

        Self::parse_empty_response(resp, "Leave server failure").await
    }

    pub async fn kick_member(&self, server_id: Uuid, target_id: Uuid) -> Result<(), String> {
        let url = self.url(&format!("servers/{server_id}/kick/{target_id}"));

        let resp = self
            .authed(self.http.delete(url))
            .send()
            .await
            .map_err(|e| format!("Connection failure during kick member: {e}"))?;

        Self::parse_empty_response(resp, "Kick member failure").await
    }

    pub async fn list_members(&self, server_id: Uuid) -> Result<Vec<ServerMemberResponse>, String> {
        let url = self.url(&format!("servers/{server_id}/members"));

        let resp = self
            .authed(self.http.get(url))
            .send()
            .await
            .map_err(|e| format!("Connection failure during list members: {e}"))?;

        Self::parse_response(resp, "List members failure").await
    }

    pub async fn list_servers(&self) -> Result<Vec<ServerResponse>, String> {
        let url = self.url("servers/me");

        let resp = self
            .authed(self.http.get(url))
            .send()
            .await
            .map_err(|e| format!("Connection failure during list servers: {e}"))?;

        Self::parse_response(resp, "List servers failure").await
    }

    pub async fn delete_server(&self, server_id: Uuid) -> Result<(), String> {
        let url = self.url(&format!("servers/{server_id}"));

        let resp = self
            .authed(self.http.delete(url))
            .send()
            .await
            .map_err(|e| format!("Connection failure during delete server: {e}"))?;

        Self::parse_empty_response(resp, "Delete server failure").await
    }
}

