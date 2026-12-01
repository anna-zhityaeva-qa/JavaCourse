package selenium;

import base.SeleniumBaseTest;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class Test1_Selenium_AddProduct extends SeleniumBaseTest {

    private String uniqueProductName() {
        return "Тест_" + System.currentTimeMillis();
    }

    @Test
    void test1_1_AddProductViaAdmin() {
        String productName = uniqueProductName();
        String productPrice = "1";

        System.out.println("=== ТЕСТ: Добавление товара через админку ===");

        try {
            // 1. Логин в админку
            loginToAdmin();

            // 2. Ждём загрузки формы добавления товара
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("n-name")));

            // 3. Заполняем форму
            WebElement nameField = driver.findElement(By.id("n-name"));
            nameField.clear();
            nameField.sendKeys(productName);

            WebElement priceField = driver.findElement(By.id("n-price"));
            priceField.clear();
            priceField.sendKeys(productPrice);

            // Контрольная точка: убедимся, что поля реально заполнены
            System.out.println("Поле имени содержит: '" + nameField.getAttribute("value") + "'");
            System.out.println("Поле цены содержит: '" + priceField.getAttribute("value") + "'");

            // 4. Нажимаем кнопку "Добавить товар"
            By addBtn = By.id("add-btn");
            wait.until(ExpectedConditions.elementToBeClickable(addBtn));
            driver.findElement(addBtn).click();

            // 5. Ждём тост и читаем его текст — успех это или ошибка
            wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("#toast-container .toast")));
            String toastText = driver.findElement(By.cssSelector("#toast-container .toast")).getText();
            System.out.println("Текст тоста: " + toastText);

            if (toastText.toLowerCase().contains("ошибк") || toastText.toLowerCase().contains("error")) {
                saveFailedScreenshot("1_1_add_rejected");
                throw new RuntimeException("Сервер отклонил добавление товара: " + toastText);
            }

            // 6. Ждём исчезновения тоста
            wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector("#toast-container .toast")));

            // 7. Переходим на витрину
            driver.get(BASE_URL);
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".product-card")));

            // 8. Проверяем наличие товара на витрине — по data-name карточки
            WebDriverWait wait15 = new WebDriverWait(driver, Duration.ofSeconds(15));
            By productCard = By.cssSelector("div.product-card[data-name='" + productName + "']");
            wait15.until(ExpectedConditions.presenceOfElementLocated(productCard));

            System.out.println("Товар создан и виден на витрине");

            saveScreenshot("1_1_product_added_and_visible");

        } catch (Exception e) {
            saveFailedScreenshot("1_1_error");
            savePageSource("1_1_page.html");
            throw e;
        } finally {
            logoutFromAdmin();
        }
    }
}
