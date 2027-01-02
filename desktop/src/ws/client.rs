use futures_util::{SinkExt, StreamExt};
use tokio::sync::mpsc;
use tokio_tungstenite::{
    connect_async,
    tungstenite::{Message, client::IntoClientRequest, http::HeaderValue},
};
use crate::ws::model::{WsResponseMessage, WsSendMessageRequest};

pub struct WsHandle {
    pub tx: mpsc::Sender<WsSendMessageRequest>,
}

pub enum WsWireEvent {
    Connected,
    Message(Result<WsResponseMessage, String>),
}

pub async fn connect_ws(url: String, token: Option<String>, mut out_rx: mpsc::Receiver<WsSendMessageRequest>, events_tx: mpsc::Sender<WsWireEvent>) -> Result<(), String> {
    let connect_url = match token.as_deref() {
        Some(t) if !t.is_empty() => {
            let sep = if url.contains('?') { '&' } else { '?' };
            let encoded = t
                .replace('%', "%25")
                .replace('&', "%26")
                .replace('=', "%3D")
                .replace('+', "%2B");
            format!("{url}{sep}token={encoded}")
        }
        _ => url,
    };

    let mut req = connect_url
        .into_client_request()
        .map_err(|e| format!("Invalid WS request: {e}"))?;

    if let Some(t) = token.filter(|t| !t.is_empty()) {
        let value = HeaderValue::from_str(&format!("Bearer {t}"))
            .map_err(|e| format!("Invalid Authorization header: {e}"))?;
        req.headers_mut().insert("Authorization", value);
    }

    let (ws_stream, _) = connect_async(req)
        .await
        .map_err(|e| format!("WS connection error: {e}"))?;

    let _ = events_tx.send(WsWireEvent::Connected).await;

    let (mut write, mut read) = ws_stream.split();

    loop {
        tokio::select! {
            outbound = out_rx.recv() => {
                match outbound {
                    Some(payload) => match serde_json::to_string(&payload) {
                        Ok(json) => {
                            if let Err(e) = write.send(Message::Text(json.into())).await {
                                let _ = events_tx
                                    .send(WsWireEvent::Message(Err(format!("WS send error: {e}"))))
                                    .await;
                                break;
                            }
                        }
                        Err(e) => {
                            let _ = events_tx
                                .send(WsWireEvent::Message(Err(format!("WS serialize error: {e}"))))
                                .await;
                        }
                    },
                    None => {
                        let _ = write.send(Message::Close(None)).await;
                        break;
                    }
                }
            }
            incoming = read.next() => {
                match incoming {
                    Some(Ok(Message::Text(text))) => {
                        let parsed = serde_json::from_str::<WsResponseMessage>(&text)
                            .map_err(|e| format!("Invalid WS JSON ({e}): {text}"));
                        let _ = events_tx.send(WsWireEvent::Message(parsed)).await;
                    }
                    Some(Ok(Message::Ping(data))) => {
                        let _ = write.send(Message::Pong(data)).await;
                    }
                    Some(Ok(Message::Close(_))) | None => break,
                    Some(Err(e)) => {
                        let _ = events_tx
                            .send(WsWireEvent::Message(Err(format!("WS read error: {e}"))))
                            .await;
                        break;
                    }
                    _ => {}
                }
            }
        }
    }

    Ok(())
}