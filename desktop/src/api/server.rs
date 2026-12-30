use tokio::net::tcp::ReuniteError;
use crate::api::ApiClient;
use crate::server::CreateServerRequest;
use crate::server::model::{ServerMemberResponse, ServerResponse};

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
        let url = self.url("servers/{invite_code}");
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
}