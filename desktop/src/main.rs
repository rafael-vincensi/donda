use crate::ui::App;

mod auth;
mod api;
mod user;
mod ui;
mod server;
mod channel;

use iced::window;

pub fn main() -> iced::Result {
    iced::application(App::new, App::update, App::view)
        .title("DONDA")
        .window(window::Settings {
            decorations: false,
            ..Default::default()
        })
        .font(include_bytes!("../assets/fonts/Fustat[wght].ttf").as_slice())
        .run()
}