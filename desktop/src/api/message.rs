use uuid::Uuid;
use crate::api::ApiClient;
use crate::message::{MessageResponse, SendMessage};

impl ApiClient {

    pub async fn send_message(&self, channel_id: Uuid, content: String) -> Result<MessageResponse, String> {
        let url = self.url(&format!("/channels/{channel_id}/messages"));
        let payload = SendMessage { content };

        let resp = self
            .authed(self.http.post(url).json(&payload))
            .send()
            .await
            .map_err(|e| format!("Connection failure during send message: {e}"))?;

        Self::parse_response(resp, "Send message failure").await
    }
}