package pages;

import org.assertj.core.api.AbstractAssert;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;

public class LoginPageAssert extends AbstractAssert<LoginPageAssert, LoginPage> {

    public LoginPageAssert(LoginPage actual) {
        super(actual, LoginPageAssert.class);
    }

    public LoginPageAssert loginFieldIsVisible() {
        actual.loginField.shouldBe(visible);
        return this;
    }

    public LoginPageAssert passwordFieldIsVisible() {
        actual.passwordField.shouldBe(visible);
        return this;
    }

    public LoginPageAssert signInButtonIsVisible() {
        actual.signInButton.shouldBe(visible);
        return this;
    }

    public LoginPageAssert errorAlertIsVisible() {
        actual.errorAlert.shouldBe(visible);
        return this;
    }

    public LoginPageAssert errorAlertHasText(String expected) {
        actual.errorAlert.shouldBe(visible).shouldHave(text(expected));
        return this;
    }

    public LoginPage page() {
        return actual;
    }
}
