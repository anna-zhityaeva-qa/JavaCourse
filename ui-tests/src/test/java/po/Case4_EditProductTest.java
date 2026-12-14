package po;

import base.Config;
import base.SelenideBaseTest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import pages.AdminPage;
import pages.LoginPage;
import pages.MainPage;

public class Case4_EditProductTest extends SelenideBaseTest {

    /** Префикс для самоподготовки данных и последующей очистки */
    private static final String PREFIX = "Гематоген_";

    @Test
    void editProductAndCheckChanges() {
        String originalName = PREFIX + System.currentTimeMillis();

        AdminPage admin = new LoginPage().openLoginPage()
                .loginAs(Config.ADMIN_LOGIN, Config.ADMIN_PASSWORD);

        // Шаг 1. Кейс сам готовит данные: создаёт товар, который будет редактировать
        admin.addProduct(originalName, "65")
                .check()
                .productPresentInTable(originalName);

        // Шаг 2. Редактируем созданный товар и проверяем в списке админки
        String newName = PREFIX + "edited_" + System.currentTimeMillis();
        admin.editProduct(originalName, newName)
                .check()
                .productPresentInTable(newName);

        // Шаг 3. Проверяем, что изменение применилось на публичной витрине
        new MainPage().openMainPage().check().productCardVisible(newName);
    }

    @AfterEach
    void cleanUp() {
        try {
            new AdminPage().openAdminPage().deleteProductsByPrefix(PREFIX);
        } catch (Throwable ignored) {
            // Очистка не должна маскировать результат теста
        }
    }
}
