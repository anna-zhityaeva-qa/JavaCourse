package smoke;

import base.SelenideBaseTest;
import pages.MainPage;
import pages.LoginPage;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Owner;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.junit.jupiter.api.Tag;
import io.qameta.allure.TmsLink;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@Epic("Витрина интернет-магазина")
@Feature("Smoke: доступность базовых элементов")
public class PagesSmokeTest extends SelenideBaseTest {

    @Test
    @Story("Главная страница загружается и содержит ключевые элементы")
    @DisplayName("Главная страница: кнопка корзины, счётчик и список товаров видны")
    @Severity(SeverityLevel.BLOCKER)
    @Owner("qa-team")
    @Tag("smoke")
    @TmsLink("SHOP-SMOKE-1")
    @Description("""
            Шаги:
             1. Открыть главную страницу
             2. Убедиться, что видны: кнопка корзины, счётчик корзины, список товаров
             3. Убедиться, что количество товаров больше 0
            Ожидаемый результат: все элементы отрисованы, витрина работоспособна
            """)
    void mainPageElementsAreAccessible() {
        MainPage mainPage = new MainPage().openMainPage();

        mainPage.check()
                .cartButtonIsVisible()
                .cartCounterIsVisible()
                .productsAreVisible()
                .productsCountMoreThan(0);
    }

    @Test
    @Story("Страница логина загружается и содержит форму входа")
    @DisplayName("Страница логина: поля логина/пароля и кнопка входа видны")
    @Severity(SeverityLevel.BLOCKER)
    @Owner("qa-team")
    @Tag("smoke")
    @TmsLink("SHOP-SMOKE-2")
    @Description("""
            Шаги:
             1. Открыть /login
             2. Убедиться, что видны: поле логина, поле пароля, кнопка входа
            Ожидаемый результат: форма авторизации отрисована
            """)
    void loginPageElementsAreAccessible() {
        LoginPage loginPage = new LoginPage().openLoginPage();

        loginPage.check()
                .loginFieldIsVisible()
                .passwordFieldIsVisible()
                .signInButtonIsVisible();
    }
}