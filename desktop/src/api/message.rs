use std::fmt::format;
use uuid::Uuid;
use crate::api::ApiClient;
use crate::message::{MessageResponse, SendMessage, UpdateMessageRequest};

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

    pub async fn update_message(&self, channel_id: Uuid, message_id: Uuid, content: String)  -> Result<MessageResponse, String> {
        let url = self.url(&format!("/channel/{channel_id}/messages/{message_id}"));
        let payload = UpdateMessageRequest {content};

        let resp = self
            .authed(self.http.post(url).json(&payload))
            .send()
            .await
            .map_err(|e| format!("Failure during send message: {e}"))?;

        Self::parse_response(resp, "Update message failure").await
    }
}