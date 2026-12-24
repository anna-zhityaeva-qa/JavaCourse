package base;

import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.logevents.SelenideLogger;
import io.qameta.allure.Allure;
import io.qameta.allure.Step;
import io.qameta.allure.selenide.AllureSelenide; // <--- ВАЖНО: Импорт слушателя
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.TestInfo;

import static com.codeborne.selenide.Selenide.*;

public abstract class SelenideBaseTest {

    // --- НОВЫЙ БЛОК: Регистрация слушателя (Пункт 1.6 ДЗ) ---
    @BeforeAll
    static void setUpAll() {
        // Добавляем слушатель, чтобы Allure ловил все действия Selenide и делал скриншоты
        SelenideLogger.addListener("AllureSelenide", new AllureSelenide());
    }

    @AfterAll
    static void tearDownAll() {
        // Обязательно удаляем слушатель в конце прогона
        SelenideLogger.removeListener("AllureSelenide");
    }
    // ---------------------------------------------------------

    @BeforeEach
    void setUp(TestInfo info) {
        Configuration.baseUrl = Config.BASE_URL;
        Configuration.browser = Config.BROWSER;
        Configuration.headless = Config.HEADLESS;
        Configuration.timeout = Config.ELEMENT_TIMEOUT;
        Configuration.browserSize = "1920x1080";
        Configuration.holdBrowserOpen = false;
        Configuration.pageLoadTimeout = 30_000;

        Config.printConfiguration();

        Allure.parameter("Тест", info.getDisplayName());
        Allure.label("host", System.getenv().getOrDefault("HOSTNAME", "localhost"));
    }

    @AfterEach
    void tearDown() {
        Selenide.closeWebDriver();
    }

    @Step("Открыть страницу админки и авторизоваться под '{login}'")
    protected void loginAsAdmin() {
        Allure.parameter("Логин", Config.ADMIN_LOGIN);
        open("/login");
        $("#username").setValue(Config.ADMIN_LOGIN);
        $("#password").setValue(Config.ADMIN_PASSWORD);
        $("button[type='submit']").click();
    }

    @Step("Открыть главную страницу магазина")
    protected void openMainPage() {
        open("/");
    }
}
