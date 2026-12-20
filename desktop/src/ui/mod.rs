use iced::Task;
use crate::api::ApiClient;
use crate::auth::{LoginResponse};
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

    pub fn update(&mut self, message: Message) -> Task<Message> {
        match message {
            Message::SwitchScreen(screen) => {
                self.screen = screen;
                self.error = None;
                self.info = None;
                Task::none()
            }
            Message::LoginEmailChanged(v) => {
                self.login_email = v;
                Task::none()
            }
            Message::LoginPasswordChanged(v) => {
                self.login_password = v;
                Task::none()
            }
            Message::ToggleLoginPassword => {
                self.show_login_password = !self.show_login_password;
                Task::none()
            }
            Message::SubmitLogin => self.submit_login(),
            Message::LoginFinished(res) => self.finish_login(res),
            Message::MeFinished(res) => self.finish_me(res),

            Message::RegUsernameChanged(v) => {
                self.reg_username = v;
                Task::none()
            }
            Message::RegNameChanged(v) => {
                self.reg_name = v;
                Task::none()
            }
            Message::RegEmailChanged(v) => {
                self.reg_email = v;
                Task::none()
            }
            Message::RegPasswordChanged(v) => {
                self.reg_password = v;
                Task::none()
            }
            Message::ToggleRegPassword => {
                self.show_reg_password = !self.show_reg_password;
                Task::none()
            }
            Message::SubmitRegister => self.submit_register(),
            Message::RegisterFinished(res) => self.finish_register(res),

            Message::Logout => self.logout(),
        }
    }

    fn submit_login(&mut self) -> Task<Message> {
        if self.loading {
            return Task::none();
        }
        self.loading = true;
        self.error = None;
        self.info = None;

        let api = self.api.clone();
        let email = self.login_email.clone();
        let password = self.login_password.clone();

        Task::perform(
            async move { api.login(email, password).await },
            Message::LoginFinished
        )
    }

    fn finish_login(&mut self, res: Result<LoginResponse, String>) -> Task<Message> {
        match res {
            Err(err) => {
                self.loading = false;
                self.error = Some(err);
                Task::none()
            }

            Ok(tokens) => {
                self.api.set_token(Some(tokens.token));
                self.refresh_token = Some(tokens.refresh_token);

                let api = self.api.clone();
                Task::perform(async move { api.me().await }, Message::MeFinished)
            }
        }
    }
}
