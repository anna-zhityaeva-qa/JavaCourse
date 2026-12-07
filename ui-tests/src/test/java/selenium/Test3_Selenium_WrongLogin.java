package selenium;

import base.SeleniumBaseTest;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class Test3_Selenium_WrongLogin extends SeleniumBaseTest {

    @Test
    void test1_3_WrongLogin() throws InterruptedException {
        System.out.println("=== ТЕСТ: Вход с неверным логином ===");

        try {
            // 1. Переходим на главную
            driver.get(BASE_URL);
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".product-card")));

            // 2. Нажимаем "Администрирование"
            By adminLink = By.cssSelector("a[href='/admin']");
            wait.until(ExpectedConditions.elementToBeClickable(adminLink));
            driver.findElement(adminLink).click();

            // 3. Ждём появления формы логина
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("username")));

            // 4. Заполняем неправильные данные
            driver.findElement(By.id("username")).clear();
            driver.findElement(By.id("username")).sendKeys("wrong_user");

            driver.findElement(By.id("password")).clear();
            driver.findElement(By.id("password")).sendKeys("wrong_password");

            // 5. Нажимаем "Sign In"
            By signInBtn = By.cssSelector("button[type='submit']");
            wait.until(ExpectedConditions.elementToBeClickable(signInBtn));
            driver.findElement(signInBtn).click();

            // 6. Ждём появления ошибки
            boolean errorFound = false;
            long start = System.currentTimeMillis();

            while (System.currentTimeMillis() - start < 10000) {
                // Проверяем тосты
                var toasts = driver.findElements(By.cssSelector("#toast-container .toast"));
                for (var toast : toasts) {
                    String text = toast.getText().toLowerCase();
                    if (text.contains("неверн") || text.contains("ошибк") || text.contains("error")) {
                        System.out.println("Найдена ошибка в тосте: " + text);
                        errorFound = true;
                        break;
                    }
                }

                if (errorFound) break;

                // Проверяем статические ошибки на странице
                var staticErrors = driver.findElements(By.cssSelector(".alert-danger, .error-message, .invalid-feedback"));
                if (!staticErrors.isEmpty()) {
                    errorFound = true;
                    break;
                }

                Thread.sleep(500);
            }

            if (!errorFound) {
                saveFailedScreenshot("1_3_no_error_shown");
                savePageSource("1_3_login_page.html");
                throw new RuntimeException("Сообщение об ошибке не найдено");
            }

            saveScreenshot("1_3_wrong_login_success");
            System.out.println("Ошибка отображается корректно");

        } catch (Exception e) {
            saveFailedScreenshot("1_3_error");
            throw e;
        }
    }
}
