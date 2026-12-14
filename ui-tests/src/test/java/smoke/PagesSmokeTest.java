package smoke;

import org.junit.jupiter.api.Test;
import pages.LoginPage;
import pages.MainPage;
import base.SelenideBaseTest;

public class PagesSmokeTest extends SelenideBaseTest {

    @Test
    void mainPageElementsAreAccessible() {
        MainPage mainPage = new MainPage().openMainPage();
        mainPage.check()
                .cartButtonIsVisible()
                .cartCounterIsVisible()
                .productsAreVisible()
                .productsCountMoreThan(0);
    }

    @Test
    void loginPageElementsAreAccessible() {
        LoginPage loginPage = new LoginPage().openLoginPage();
        loginPage.check()
                .loginFieldIsVisible()
                .passwordFieldIsVisible()
                .signInButtonIsVisible();
    }
}
