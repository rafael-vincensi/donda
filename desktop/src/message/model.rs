use serde::{Deserialize, Serialize};

#[derive(Serialize, Clone)]
pub struct SendMessage {
    pub content: String,
}
