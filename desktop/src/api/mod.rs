pub mod auth;
pub mod user;
pub mod server;
pub mod channel;
pub mod message;

use reqwest::{Client, Response};
use serde::{Deserialize, de::DeserializeOwned};

const BASE_URL: &str = "http://localhost:8080";

#[derive(Debug, Clone, Deserialize)]
#[serde(rename_all = "camelCase")]
pub struct PageResponse<T> {
    pub content: Vec<T>,
    pub total_elements: u64,
    pub total_pages: u32,
    pub number: u32,
    pub size: u32,
    pub first: bool,
    pub last: bool,
    pub empty: bool,
}

#[derive(Clone)]
pub struct ApiClient {
    pub(crate) base_url: String,
    pub(crate) http: Client,
    token: Option<String>
}

impl ApiClient {
    pub fn new() -> Self {
        Self {
            base_url: BASE_URL.trim_end_matches('/').to_string(),
            http: Client::new(),
            token: None,
        }
    }

    pub(crate) fn authed(&self, req: reqwest::RequestBuilder) -> reqwest::RequestBuilder {
        match &self.token {
            Some(t) => req.bearer_auth(t),
            None => req
        }
    }

    pub(crate) fn url(&self, path: &str) -> String {
        let path = path.trim_start_matches('/');
        format!("{}/{}", self.base_url, path)
    }

    pub(crate) async fn parse_response<T: DeserializeOwned>(resp: Response, context: &str) -> Result<T, String> {
        if !resp.status().is_success() {
            let status = resp.status();
            let body = resp.text().await.unwrap_or_default();
            return Err(format!("{context} ({status}): {body}"));
        }

        resp.json::<T>()
            .await
            .map_err(|e| format!("Invalid JSON in {context}: {e}"))
    }

    pub(crate) async fn parse_empty_response(resp: Response, context: &str) -> Result<(), String> {
        let status = resp.status();
        if status.is_success() {
            return Ok(());
        }

        let body = resp.text().await.unwrap_or_default();
        let body = body.trim();

        if body.is_empty() {
            Err(format!("{context}: {status}"))
        } else {
            Err(format!("{context}: {status} - {body}"))
        }
    }

    pub fn set_token(&mut self, token: Option<String>) {
        self.token = token;
    }

    pub(crate) fn page_query(page: u32, size: u32) -> [(&'static str, u32); 2] {
        [("page", page), ("size", size)]
    }

    pub fn token(&self) -> Option<&str> {
        self.token.as_deref()
    }

    pub fn ws_url(&self, path: &str) -> String {
        let path = path.trim_start_matches('/');
        let ws_base = if let Some(rest) = self.base_url.strip_prefix("https://") {
            format!("wss://{rest}")
        } else if let Some(rest) = self.base_url.strip_prefix("http://") {
            format!("ws://{rest}")
        } else {
            self.base_url.clone()
        };
        format!("{ws_base}/{path}")
    }
}