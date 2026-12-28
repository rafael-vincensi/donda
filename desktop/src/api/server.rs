use crate::api::ApiClient;
use crate::server::CreateServerRequest;
use crate::server::model::ServerResponse;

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

}