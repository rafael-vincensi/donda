use iced::font::{Family, Font, Weight};
use iced::widget::svg::{Handle as SvgHandle, Svg};
use iced::widget::{button, column, container, row, text, text_input, Column, Space};
use iced::{Alignment, Background, Border, Color, Element, Length, Padding, Theme};

use crate::ui::{App, AuthScreen, Message};

const DONDA_LOGO_SVG: &[u8] = include_bytes!("../../assets/donda.svg");
const BG_BLACK: Color = Color::BLACK;
const BORDER_SUBTLE: Color = Color::from_rgb(0.14, 0.14, 0.14);
const TEXT_WHITE: Color = Color::WHITE;
const TEXT_MUTED: Color = Color::from_rgb(0.55, 0.55, 0.55);
const MAGENTA_HOVER: Color = Color::from_rgb(0.75, 0.0, 0.35);

const FUSTAT_REGULAR: Font = Font {
    family: Family::Name("Fustat"),
    weight: Weight::Normal,
    ..Font::DEFAULT
};

const FUSTAT_MEDIUM: Font = Font {
    family: Family::Name("Fustat"),
    weight: Weight::Medium,
    ..Font::DEFAULT
};

const FUSTAT_BOLD: Font = Font {
    family: Family::Name("Fustat"),
    weight: Weight::Bold,
    ..Font::DEFAULT
};

fn vspace(h: f32) -> Element<'static, Message> {
    container(Space::new()).height(h).into()
}

fn top_bar() -> Element<'static, Message> {
    let logo = Svg::new(SvgHandle::from_memory(DONDA_LOGO_SVG))
        .height(Length::Fixed(24.0))
        .width(Length::Shrink);

    let min_btn = button(
        container(text("—").size(13).font(FUSTAT_MEDIUM))
            .width(Length::Fill)
            .height(Length::Fill)
            .center_x(Length::Fill)
            .center_y(Length::Fill),
    )
        .width(Length::Fixed(40.0))
        .height(Length::Fixed(30.0))
        .padding(0)
        .style(window_control_style(false))
        .on_press(Message::WindowMinimize);

    let max_btn = button(
        container(text("□").size(12).font(FUSTAT_MEDIUM))
            .width(Length::Fill)
            .height(Length::Fill)
            .center_x(Length::Fill)
            .center_y(Length::Fill),
    )
        .width(Length::Fixed(40.0))
        .height(Length::Fixed(30.0))
        .padding(0)
        .style(window_control_style(false))
        .on_press(Message::WindowToggleMaximize);

    let close_btn = button(
        container(text("×").size(16).font(FUSTAT_MEDIUM))
            .width(Length::Fill)
            .height(Length::Fill)
            .center_x(Length::Fill)
            .center_y(Length::Fill),
    )
        .width(Length::Fixed(42.0))
        .height(Length::Fixed(30.0))
        .padding(0)
        .style(window_control_style(true))
        .on_press(Message::WindowClose);

    let controls = row![min_btn, max_btn, close_btn].spacing(0);

    container(
        row![logo, Space::new().width(Length::Fill), controls].align_y(Alignment::Center),
    )
        .width(Length::Fill)
        .height(Length::Fixed(44.0))
        .padding(Padding {
            top: 0.0,
            right: 8.0,
            bottom: 0.0,
            left: 20.0,
        })
        .style(|_: &Theme| container::Style {
            background: Some(Background::Color(BG_BLACK)),
            ..Default::default()
        })
        .into()
}

pub fn view(app: &App) -> Element<'_, Message> {
    let card_content = match app.screen {
        AuthScreen::Login => view_login(app),
        AuthScreen::Register => view_register(app),
    };

    let card = container(card_content)
        .width(360)
        .padding(Padding {
            top: 28.0,
            right: 24.0,
            bottom: 24.0,
            left: 24.0,
        })
        .style(|_: &Theme| container::Style {
            background: Some(Background::Color(BG_BLACK)),
            border: Border {
                color: BORDER_SUBTLE,
                width: 1.0,
                radius: 0.0.into(),
            },
            ..Default::default()
        });

    let (switch_label, target_screen) = match app.screen {
        AuthScreen::Login => ("REGISTER", AuthScreen::Register),
        AuthScreen::Register => ("BACK TO SIGN IN", AuthScreen::Login),
    };

    let switch_btn = button(text(switch_label).size(11).font(FUSTAT_MEDIUM))
        .on_press_maybe((!app.loading).then_some(Message::SwitchScreen(target_screen)))
        .style(link_button_style);

    let content = column![card, vspace(16.0), switch_btn].align_x(Alignment::Center);

    let body = container(content)
        .width(Length::Fill)
        .height(Length::Fill)
        .center_x(Length::Fill)
        .center_y(Length::Fill)
        .style(|_: &Theme| container::Style {
            background: Some(Background::Color(BG_BLACK)),
            ..Default::default()
        });

    column![top_bar(), body]
        .width(Length::Fill)
        .height(Length::Fill)
        .into()
}

fn view_login(app: &App) -> Element<'_, Message> {
    let email_field = underline_input(
        "EMAIL",
        &app.login_email,
        false,
        Message::LoginEmailChanged,
        (!app.loading).then_some(Message::SubmitLogin),
    );

    let password_field = password_field(
        "PASSWORD",
        &app.login_password,
        app.show_login_password,
        Message::LoginPasswordChanged,
        Message::ToggleLoginPassword,
        (!app.loading).then_some(Message::SubmitLogin),
    );

    let mut col = column![
        text("SIGN IN").size(16).font(FUSTAT_BOLD).color(TEXT_WHITE),
        vspace(8.0),
        text("ENTER YOUR CREDENTIALS")
            .size(11)
            .font(FUSTAT_REGULAR)
            .color(TEXT_MUTED),
        vspace(36.0),
        email_field,
        vspace(18.0),
        password_field,
        vspace(24.0),
    ];

    col = push_feedback(col, app);

    let label = if app.loading { "LOADING..." } else { "ENTER" };
    let submit = button(
        container(text(label).size(12).font(FUSTAT_MEDIUM))
            .width(Length::Fill)
            .center_x(Length::Fill),
    )
        .width(Length::Fill)
        .padding([10, 16])
        .style(primary_button_style)
        .on_press_maybe((!app.loading).then_some(Message::SubmitLogin));

    col.push(submit).into()
}

fn view_register(app: &App) -> Element<'_, Message> {
    let username_field = underline_input(
        "USERNAME",
        &app.reg_username,
        false,
        Message::RegUsernameChanged,
        None,
    );
    let name_field = underline_input("NAME", &app.reg_name, false, Message::RegNameChanged, None);
    let email_field = underline_input(
        "EMAIL",
        &app.reg_email,
        false,
        Message::RegEmailChanged,
        None,
    );
    let password_field = password_field(
        "PASSWORD",
        &app.reg_password,
        app.show_reg_password,
        Message::RegPasswordChanged,
        Message::ToggleRegPassword,
        (!app.loading).then_some(Message::SubmitRegister),
    );

    let mut col = column![
        text("REGISTER")
            .size(16)
            .font(FUSTAT_BOLD)
            .color(TEXT_WHITE),
        vspace(8.0),
        text("CREATE YOUR ACCOUNT")
            .size(11)
            .font(FUSTAT_REGULAR)
            .color(TEXT_MUTED),
        vspace(28.0),
        username_field,
        vspace(14.0),
        name_field,
        vspace(14.0),
        email_field,
        vspace(14.0),
        password_field,
        vspace(24.0),
    ];

    col = push_feedback(col, app);

    let label = if app.loading { "LOADING..." } else { "REGISTER" };
    let submit = button(
        container(text(label).size(12).font(FUSTAT_MEDIUM))
            .width(Length::Fill)
            .center_x(Length::Fill),
    )
        .width(Length::Fill)
        .padding([10, 16])
        .style(primary_button_style)
        .on_press_maybe((!app.loading).then_some(Message::SubmitRegister));

    col.push(submit).into()
}

fn underline_input<'a>(
    placeholder: &str,
    value: &str,
    is_secure: bool,
    on_input: impl Fn(String) -> Message + 'a,
    on_submit: Option<Message>,
) -> Element<'a, Message> {
    let mut input = text_input(placeholder, value)
        .on_input(on_input)
        .secure(is_secure)
        .font(FUSTAT_REGULAR)
        .size(12)
        .padding([6, 0])
        .style(underline_input_style);

    if let Some(msg) = on_submit {
        input = input.on_submit(msg);
    }

    let line = container(Space::new())
        .width(Length::Fill)
        .height(1.0)
        .style(|_: &Theme| container::Style {
            background: Some(Background::Color(BORDER_SUBTLE)),
            ..Default::default()
        });

    column![input, line].spacing(2).into()
}

fn password_field<'a>(
    placeholder: &str,
    value: &str,
    show: bool,
    on_input: impl Fn(String) -> Message + 'a,
    on_toggle: Message,
    on_submit: Option<Message>,
) -> Element<'a, Message> {
    let mut input = text_input(placeholder, value)
        .on_input(on_input)
        .secure(!show)
        .font(FUSTAT_REGULAR)
        .size(12)
        .padding([6, 0])
        .style(underline_input_style);

    if let Some(msg) = on_submit {
        input = input.on_submit(msg);
    }

    let eye_btn = button(
        text(if show { "HIDE" } else { "SHOW" })
            .size(10)
            .font(FUSTAT_MEDIUM),
    )
        .on_press(on_toggle)
        .padding([2, 4])
        .style(link_button_style);

    let top = row![input, eye_btn].align_y(Alignment::Center).spacing(8);
    let line = container(Space::new())
        .width(Length::Fill)
        .height(1.0)
        .style(|_: &Theme| container::Style {
            background: Some(Background::Color(BORDER_SUBTLE)),
            ..Default::default()
        });

    column![top, line].spacing(2).into()
}

fn push_feedback<'a>(mut col: Column<'a, Message>, app: &App) -> Column<'a, Message> {
    if let Some(err) = &app.error {
        col = col
            .push(
                text(err.clone())
                    .size(11)
                    .font(FUSTAT_REGULAR)
                    .color(MAGENTA_HOVER),
            )
            .push(vspace(12.0));
    } else if let Some(info) = &app.info {
        col = col
            .push(
                text(info.clone())
                    .size(11)
                    .font(FUSTAT_REGULAR)
                    .color(TEXT_MUTED),
            )
            .push(vspace(12.0));
    }
    col
}

fn primary_button_style(_: &Theme, status: button::Status) -> button::Style {
    match status {
        button::Status::Hovered | button::Status::Pressed => button::Style {
            background: Some(Background::Color(MAGENTA_HOVER)),
            text_color: TEXT_WHITE,
            border: Border::default(),
            ..Default::default()
        },
        button::Status::Disabled => button::Style {
            background: Some(Background::Color(BORDER_SUBTLE)),
            text_color: TEXT_MUTED,
            border: Border::default(),
            ..Default::default()
        },
        button::Status::Active => button::Style {
            background: Some(Background::Color(TEXT_WHITE)),
            text_color: BG_BLACK,
            border: Border::default(),
            ..Default::default()
        },
    }
}

fn link_button_style(_: &Theme, status: button::Status) -> button::Style {
    let color = match status {
        button::Status::Hovered | button::Status::Pressed => TEXT_WHITE,
        _ => TEXT_MUTED,
    };
    button::Style {
        background: None,
        text_color: color,
        border: Border::default(),
        ..Default::default()
    }
}

fn window_control_style(is_close: bool) -> impl Fn(&Theme, button::Status) -> button::Style {
    move |_: &Theme, status: button::Status| {
        let (bg, fg) = match status {
            button::Status::Hovered | button::Status::Pressed if is_close => {
                (Some(Background::Color(MAGENTA_HOVER)), TEXT_WHITE)
            }
            button::Status::Hovered | button::Status::Pressed => (
                Some(Background::Color(Color::from_rgb(0.12, 0.12, 0.12))),
                TEXT_WHITE,
            ),
            _ => (None, TEXT_MUTED),
        };

        button::Style {
            background: bg,
            text_color: fg,
            border: Border::default(),
            ..Default::default()
        }
    }
}

fn underline_input_style(_: &Theme, status: text_input::Status) -> text_input::Style {
    let border_color = match status {
        text_input::Status::Focused { .. } => TEXT_WHITE,
        _ => BORDER_SUBTLE,
    };

    text_input::Style {
        background: Background::Color(Color::TRANSPARENT),
        border: Border {
            color: border_color,
            width: 0.0,
            radius: 0.0.into(),
        },
        icon: TEXT_MUTED,
        placeholder: TEXT_MUTED,
        value: TEXT_WHITE,
        selection: MAGENTA_HOVER,
    }
}