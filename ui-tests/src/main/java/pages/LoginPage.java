package pages;

import com.codeborne.selenide.SelenideElement;

import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.open;

public class LoginPage {

    SelenideElement loginField = $("#username").as("Поле 'Логин'");
    SelenideElement passwordField = $("#password").as("Поле 'Пароль'");
    SelenideElement signInButton = $("button.primary").as("Кнопка 'Войти'");
    SelenideElement errorAlert = $(".alert-danger").as("Плашка с ошибкой");

    public LoginPage openLoginPage() {
        open("/login");
        return this;
    }

    public LoginPage typeLogin(String login) {
        loginField.setValue(login);
        return this;
    }

    public LoginPage typePassword(String password) {
        passwordField.setValue(password);
        return this;
    }

    public LoginPage clickSignIn() {
        signInButton.click();
        return this;
    }

    /** Полный логин; после успешного входа возвращаем страницу админки */
    public AdminPage loginAs(String login, String password) {
        typeLogin(login);
        typePassword(password);
        clickSignIn();
        return new AdminPage();
    }

    /** Текст плашки с ошибкой при неверном логине */
    public String errorAlertText() {
        return errorAlert.getText().trim();
    }

    public LoginPageAssert check() {
        return new LoginPageAssert(this);
    }
}
