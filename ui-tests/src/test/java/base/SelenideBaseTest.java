package base;

import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.Selenide;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

import static com.codeborne.selenide.Condition.*;

public abstract class SelenideBaseTest {

    @BeforeEach
    void setUp() {
        Configuration.headless = false;
        Configuration.timeout = Config.ELEMENT_TIMEOUT;
        Configuration.baseUrl = Config.BASE_URL;
        Configuration.browser = "chrome";
        Configuration.pageLoadTimeout = 30_000;

        // Вывод параметров перед запуском теста (кроме credentials)
        Config.printConfiguration();
    }

    @AfterEach
    void tearDown() {
        Selenide.closeWebDriver();
    }

    /**
     * Логин администратора.
     */
    protected void loginAsAdmin() {
        Selenide.open("/login");
        Selenide.$("#username").setValue(Config.ADMIN_LOGIN);
        Selenide.$("#password").setValue(Config.ADMIN_PASSWORD);
        Selenide.$("button.primary").click();

        // Ждём, пока URL станет /admin
        Selenide.$("#add-btn").should(appear);

    }
}