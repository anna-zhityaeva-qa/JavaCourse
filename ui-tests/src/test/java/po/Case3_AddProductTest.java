package po;

import base.Config;
import base.SelenideBaseTest;
import pages.LoginPage;
import pages.AdminPage;
import io.qameta.allure.Allure;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Link;
import io.qameta.allure.Owner;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.junit.jupiter.api.Tag;
import io.qameta.allure.TmsLink;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInfo;

@Epic("Панель администратора")
@Feature("Управление товарами")
public class Case3_AddProductTest extends SelenideBaseTest {

    private static final String PREFIX = "АвтоТест_";
    private static final String PRICE  = "199";
    private static final String EXPECTED_TOAST = "Товар успешно добавлен!";

    private String productName;

    @BeforeEach
    void generateTestData(TestInfo info) {
        productName = PREFIX + System.currentTimeMillis();

        Allure.parameter("Название товара", productName);
        Allure.parameter("Цена товара", PRICE + " ₽");
        Allure.parameter("Префикс очистки", PREFIX);
    }

    @Test
    @Story("Добавление товара через форму админки")
    @DisplayName("Кейс 3.3 — добавить товар и проверить toast-уведомление")
    @Severity(SeverityLevel.BLOCKER)
    @Owner("qa-team")
    @TmsLink("SHOP-3.3")
    @Tag("admin")
    @Link(name = "Форма добавления товара", url = "https://example.ru/admin/products")
    @Description("""
            Шаги:
             1. Открыть страницу логина, убедиться что форма на месте
             2. Авторизоваться как администратор
             3. Зафиксировать количество товаров в таблице
             4. Добавить товар с уникальным названием и ценой 199
            Ожидаемый результат:
             - toast "Товар успешно добавлен!"
             - количество строк увеличилось на 1
             - товар присутствует в таблице
            """)
    void addProductAndCheckNotification() {

        LoginPage loginPage = new LoginPage().openLoginPage();

        Allure.step("Проверка: форма авторизации отображается", () -> {
            loginPage.check()
                    .loginFieldIsVisible()
                    .passwordFieldIsVisible()
                    .signInButtonIsVisible();
        });

        AdminPage admin = loginPage.loginAs(Config.ADMIN_LOGIN, Config.ADMIN_PASSWORD);

        int rowsBefore = admin.productsCount();
        Allure.parameter("Товаров в таблице до", rowsBefore);

        Allure.step("Действие: добавить товар '" + productName + "' c ценой " + PRICE, () -> {
            admin.addProduct(productName, PRICE);
        });

        Allure.step("Проверка: toast, рост счётчика и наличие товара в таблице", () -> {
            admin.check()
                    .addedToastHasText(EXPECTED_TOAST)
                    .productsCountIncreasedTo(rowsBefore + 1)
                    .productPresentInTable(productName);
        });
    }

    @AfterEach
    void cleanupTestProducts() {
        // Сессия ещё жива: браузер закрывается в SelenideBaseTest.tearDown() после этого метода
        Allure.step("Очистка: удалить все товары с префиксом " + PREFIX, () -> {
            new AdminPage().openAdminPage().deleteProductsByPrefix(PREFIX);
        });
    }
}