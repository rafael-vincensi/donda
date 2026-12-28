use crate::api::ApiClient;
use crate::auth::LoginResponse;
use crate::user::model::UserResponse;
use iced::window;
use iced::Task;

pub mod home;
pub mod login;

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

    WindowMinimize,
    WindowToggleMaximize,
    WindowMaximizeToggled(bool),
    WindowClose,
}

impl App {
    pub fn view(&self) -> iced::Element<'_, Message> {
        login::view(self)
    }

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

            Message::WindowMinimize => window::oldest()
                .and_then(|id| window::minimize(id, true)),

            Message::WindowToggleMaximize => window::oldest().then(|id| match id {
                Some(id) => window::is_maximized(id)
                    .then(move |is_max| window::maximize(id, !is_max)),
                None => Task::none(),
            }),
            
            Message::WindowMaximizeToggled(_) => Task::none(),

            Message::WindowClose => window::oldest()
                .and_then(window::close),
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
            Message::LoginFinished,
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

    fn submit_register(&mut self) -> Task<Message> {
        if self.loading {
            return Task::none();
        }

        let username = self.reg_username.trim().to_string();
        let name = self.reg_name.trim().to_string();
        let email = self.reg_email.trim().to_string();
        let password = self.reg_password.clone();

        if username.is_empty() || name.is_empty() || email.is_empty() || password.is_empty() {
            self.error = Some("Fill in all the registration fields.".to_string());
            return Task::none();
        }

        self.loading = true;
        self.error = None;
        self.info = None;

        let api = self.api.clone();

        Task::perform(
            async move { api.register(username, name, email, password).await },
            Message::RegisterFinished,
        )
    }

    fn finish_register(&mut self, res: Result<UserResponse, String>) -> Task<Message> {
        self.loading = false;

        match res {
            Err(err) => {
                self.error = Some(err);
                Task::none()
            }
            Ok(user) => {
                self.reg_password.clear();
                self.info = Some(format!(
                    "Account created for {}! Log in to continue.",
                    user.username
                ));
                self.screen = AuthScreen::Login;
                self.login_email = user.email;
                self.login_password.clear();
                Task::none()
            }
        }
    }

    fn finish_me(&mut self, res: Result<UserResponse, String>) -> Task<Message> {
        self.loading = false;

        match res {
            Err(err) => {
                self.error = Some(err);
                Task::none()
            }
            Ok(user) => {
                self.login_password.clear();
                self.current_user = Some(user);
                self.info = Some("Session started successfully.".to_string());
                Task::none()
            }
        }
    }

    fn logout(&mut self) -> Task<Message> {
        self.api.set_token(None);
        self.refresh_token = None;
        self.current_user = None;
        self.login_password.clear();
        self.reg_password.clear();
        self.error = None;
        self.info = Some("You have signed out of the account.".to_string());
        self.screen = AuthScreen::Login;
        Task::none()
    }
}