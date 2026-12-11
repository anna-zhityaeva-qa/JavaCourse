package po;

import base.Config;
import base.SelenideBaseTest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import pages.AdminPage;
import pages.LoginPage;

public class Case3_AddProductTest extends SelenideBaseTest {

    private static final String PREFIX = "АвтоТест_";
    private String productName;

    @Test
    void addProductAndCheckNotification() {
        productName = PREFIX + System.currentTimeMillis();

        LoginPage loginPage = new LoginPage().openLoginPage();
        loginPage.check()
                .loginFieldIsVisible()
                .passwordFieldIsVisible()
                .signInButtonIsVisible();

        AdminPage admin = loginPage.loginAs(Config.ADMIN_LOGIN, Config.ADMIN_PASSWORD);
        int rowsBefore = admin.productsCount();

        admin.addProduct(productName, "199")
                .check()
                .addedToastHasText("Товар успешно добавлен!")
                .productsCountIncreasedTo(rowsBefore + 1)
                .productPresentInTable(productName);
    }

    @AfterEach
    void cleanupTestProducts() {
        // Сессия ещё жива: браузер закрывается в SelenideBaseTest.tearDown() после этого метода
        new AdminPage().openAdminPage().deleteProductsByPrefix(PREFIX);
    }
}
