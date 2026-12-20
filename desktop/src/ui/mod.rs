use iced::Task;
use crate::api::ApiClient;
use crate::auth::LoginResponse;
use crate::user::model::UserResponse;

#[derive(Clone, Copy, PartialEq, Eq, Debug)]
pub enum AuthScreen {
    Login,
    Register,
}

pub struct App {
    pub api: ApiClient,
    pub screen: AuthScreen,

    pub login_email: String,
    pub login_password: String,
    pub show_login_password: bool,

    pub reg_username: String,
    pub reg_name: String,
    pub reg_email: String,
    pub reg_password: String,
    pub show_reg_password: bool,

    pub loading: bool,
    pub error: Option<String>,
    pub info: Option<String>,

    pub current_user: Option<UserResponse>,
    pub refresh_token: Option<String>,
}

#[derive(Clone)]
pub enum Message {
    SwitchScreen(AuthScreen),
    LoginEmailChanged(String),
    LoginPasswordChanged(String),
    ToggleLoginPassword,
    SubmitLogin,
    LoginFinished(Result<LoginResponse, String>),

    RegUsernameChanged(String),
    RegNameChanged(String),
    RegEmailChanged(String),
    RegPasswordChanged(String),
    ToggleRegPassword,
    SubmitRegister,
    RegisterFinished(Result<UserResponse, String>),

    MeFinished(Result<UserResponse, String>),
    Logout,
}

impl App {
    pub fn new() -> (Self, Task<Message>) {
        (
            Self {
                api: ApiClient::new(),
                screen: AuthScreen::Login,
                login_email: String::new(),
                login_password: String::new(),
                show_login_password: false,
                reg_username: String::new(),
                reg_name: String::new(),
                reg_email: String::new(),
                reg_password: String::new(),
                show_reg_password: false,
                loading: false,
                error: None,
                info: None,
                current_user: None,
                refresh_token: None,
            },
            Task::none(),
        )
    }
