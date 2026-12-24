package po;

import base.Config;
import base.SelenideBaseTest;
import pages.MainPage;
import pages.LoginPage;
import pages.AdminPage;
import io.qameta.allure.Allure;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Issue;
import io.qameta.allure.Owner;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import io.qameta.allure.TmsLink;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@Epic("Панель администратора")
@Feature("Управление товарами")
public class Case4_EditProductTest extends SelenideBaseTest {

    /** Префикс для самоподготовки данных и последующей очистки */
    private static final String PREFIX     = "Гематоген_";
    private static final String INITIAL_PRICE = "65";

    @Test
    @Story("Редактирование названия товара")
    @DisplayName("Изменить товар в админке и увидеть изменения на публичной витрине")
    @Severity(SeverityLevel.NORMAL)
    @Owner("qa-team")
    @TmsLink("SHOP-4.1")
    @Issue("SHOP-142")
    @Description("""
            Кейс самодостаточен: сам создаёт данные, редактирует их и удаляет после себя.
             1. Авторизоваться в админке
             2. Создать товар с уникальным названием
             3. Переименовать созданный товар
             4. Проверить новое название в списке админки
             5. Проверить новое название на публичной витрине
            """)
    void editProductAndCheckChanges() {

        String originalName = PREFIX + System.currentTimeMillis();
        String newName      = PREFIX + "edited_" + System.currentTimeMillis();

        Allure.parameter("Прежнее название", originalName);
        Allure.parameter("Новое название", newName);

        AdminPage admin = new LoginPage().openLoginPage()
                .loginAs(Config.ADMIN_LOGIN, Config.ADMIN_PASSWORD);

        // Шаг 1. Кейс сам готовит данные: создаёт товар, который будет редактировать
        Allure.step("Шаг 1. Создать тестовый товар '" + originalName + "'", () -> {
            admin.addProduct(originalName, INITIAL_PRICE)
                    .check()
                    .productPresentInTable(originalName);
        });

        // Шаг 2. Редактируем созданный товар и проверяем в списке админки
        Allure.step("Шаг 2. Переименовать товар", () -> {
            admin.editProduct(originalName, newName)
                    .check()
                    .productPresentInTable(newName);
        });

        // Шаг 3. Проверяем, что изменение применилось на публичной витрине
        Allure.step("Шаг 3. Проверить новое название на публичной витрине", () -> {
            new MainPage().openMainPage().check().productCardVisible(newName);
        });
    }

    @AfterEach
    void cleanUp() {
        try {
            Allure.step("Очистка: удалить товары с префиксом " + PREFIX, () -> {
                new AdminPage().openAdminPage().deleteProductsByPrefix(PREFIX);
            });
        } catch (Throwable ignored) {
            // Очистка не должна маскировать результат теста
        }
    }
}