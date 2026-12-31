use uuid::Uuid;
use crate::api::ApiClient;
use crate::channel::CreateChannelRequest;
use crate::channel::model::{ChannelResponse, ChannelType, UpdateChannelRequest};

impl ApiClient {
    pub async fn create_channel(&self, server_id: Uuid, name: String, channel_type: ChannelType) -> Result<ChannelResponse, String> {
        let url = self.url(&format!("servers/{server_id}/channels"));
        let payload = CreateChannelRequest {name, channel_type };

        let resp = self
            .authed(self.http.post(url).json(&payload))
            .send()
            .await
            .map_err(|e| format!("Connection failure during create channel: {e}"))?;

        Self::parse_response(resp, "Create channel failure").await
    }

    pub async fn list_channels(&self, server_id: Uuid) -> Result<Vec<ChannelResponse>, String> {
        let url = self.url(&format!("servers/{server_id}/channels"));

        let resp = self
            .authed(self.http.get(url))
            .send()
            .await
            .map_err(|e| format!("Connection failure during get channels list: {e}"))?;

        Self::parse_response(resp, "List channels failure").await
    }

    pub async fn update_channel(&self, channel_id: Uuid, server_id: Uuid, name: String) -> Result<ChannelResponse, String> {
        let url = self.url(&format!("servers/{server_id}/channels/{channel_id}"));
        let payload = UpdateChannelRequest { name };

        let resp = self
            .authed(self.http.post(url).json(&payload))
            .send()
            .await
            .map_err(|e| format!("Connection failure during update: {e}"))?;

        Self::parse_response(resp, "Update channel failure").await
    }

    pub async fn delete_channel(&self, server_id: Uuid, channel_id: Uuid) -> Result<(), String> {
        let url = self.url(&format!("servers/{server_id}/channels/{channel_id}"));

        let resp = self
            .authed(self.http.delete(url))
            .send()
            .await
            .map_err(|e| format!("Connection failure during delete: {e}"))?;

        Self::parse_response(resp, "Delete channel failure").await
    }
}