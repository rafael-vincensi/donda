use serde::{Deserialize, Serialize};

#[derive(Serialize, Clone)]
pub struct CreateChannelRequest {
    pub name: String,
    pub channel_type: ChannelType
}

#[derive(Serialize, Deserialize, Clone)]
#[serde(rename_all = "SCREAMING_SNAKE_CASE")]
#[serde(rename = "type")]
pub enum ChannelType {
    Voice,
    Text,
}

#[derive(Serialize, Deserialize, Clone)]
pub struct UpdateChannelRequest {
    pub name: String
}