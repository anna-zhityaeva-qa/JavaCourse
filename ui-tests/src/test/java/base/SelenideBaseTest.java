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
        Configuration.timeout = 15_000;
        Configuration.baseUrl = "http://localhost:8080";
        Configuration.browser = "chrome";
        Configuration.pageLoadTimeout = 30_000;
    }

    @AfterEach
    void tearDown() {
        // Закрываем браузер после каждого теста
        Selenide.closeWebDriver();
    }

    /**
     * Логин администратора.
     */
    protected void loginAsAdmin() {
        Selenide.open("/login");
        Selenide.$("#username").setValue("admin");
        Selenide.$("#password").setValue("secret123");
        Selenide.$("button.primary").click();

        // Ждём, пока URL станет /admin
        Selenide.$("#add-btn").should(appear);

    }
}