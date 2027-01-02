use uuid::Uuid;
use crate::api::{ApiClient, PageResponse};
use crate::message::{MessageResponse, SendMessage, UpdateMessageRequest};

impl ApiClient {

    pub async fn send_message(&self, channel_id: Uuid, content: String) -> Result<MessageResponse, String> {
        let url = self.url(&format!("channels/{channel_id}/messages"));
        let payload = SendMessage { content };

        let resp = self
            .authed(self.http.post(url).json(&payload))
            .send()
            .await
            .map_err(|e| format!("Connection failure during send message: {e}"))?;

        Self::parse_response(resp, "Send message failure").await
    }

    pub async fn update_message(&self, channel_id: Uuid, message_id: Uuid, content: String) -> Result<MessageResponse, String> {
        let url = self.url(&format!("channels/{channel_id}/messages/{message_id}"));
        let payload = UpdateMessageRequest { content };

        let resp = self
            .authed(self.http.patch(url).json(&payload))
            .send()
            .await
            .map_err(|e| format!("Failure during send message: {e}"))?;

        Self::parse_response(resp, "Update message failure").await
    }

    pub async fn list_message(&self, channel_id: Uuid, page: u32, size: u32) -> Result<PageResponse<MessageResponse>, String> {
        let url = self.url(&format!("channels/{channel_id}/messages"));
        let query = Self::page_query(page, size);

        let resp = self
            .authed(self.http.get(url).query(&query))
            .send()
            .await
            .map_err(|e| format!("Connection failure listing messages: {e}"))?;

        Self::parse_response(resp, "List messages failure").await
    }

    pub async fn delete_message(&self, channel_id: Uuid, message_id: Uuid) -> Result<(), String> {
        let url = self.url(&format!("channels/{channel_id}/messages/{message_id}"));

        let resp = self
            .authed(self.http.delete(url))
            .send()
            .await
            .map_err(|e| format!("Connection failure deleting message: {e}"))?;

        Self::parse_empty_response(resp, "Delete message failure").await
    }
}