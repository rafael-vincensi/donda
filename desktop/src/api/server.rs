use std::fmt::format;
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

    pub async fn update_server(&self, server_id: Uuid, name: String) -> Result<ServerResponse, String> {
        let url = self.url(&format!("servers/{server_id}"));
        let payload = UpdateServerRequest { name };

        let resp = self
            .authed(self.http.patch(url)).json(&payload)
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

        Self::parse_response(resp, "Leave server failure").await
    }

    pub async fn kick_member(&self, server_id: Uuid, target_id: Uuid) -> Result<(), String> {
        let url = self.url(&format!("servers/{server_id}/kick/{target_id}"));

        let resp = self
            .authed(self.http.delete(url))
            .send()
            .await
            .map_err(|e| format!("Connection failure during kick member: {e}"))?;

        Self::parse_response(resp, "Kick member failure").await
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

        Self::parse_response(resp, "Delete server failure").await
    }
}

