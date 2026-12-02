package selenium;

import base.SeleniumBaseTest;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

public class Test2_Selenium_AddToCart extends SeleniumBaseTest {

    @Test
    void test1_2_AddToCart() {
        System.out.println("=== ТЕСТ: Добавление товара в корзину ===");
        try {
            // 1. Переходим на главную и ждём загрузки витрины
            driver.get(BASE_URL);
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".product-card")));

            // 2. Берём первый товар
            List<WebElement> products = driver.findElements(By.cssSelector(".product-card"));
            if (products.isEmpty()) {
                throw new RuntimeException("Нет товаров на витрине");
            }
            WebElement firstProduct = products.get(0);

            // 3. Читаем название товара (в разметке SmartShop оно в h4)
            String productName = firstProduct.findElement(By.tagName("h4")).getText();
            System.out.println("Добавляем в корзину: " + productName);

            // 4. Кнопка внутри карточки — это WebElement
            WebElement addToCartBtn = firstProduct.findElement(By.cssSelector("button[data-action='add-to-cart']"));
            wait.until(ExpectedConditions.elementToBeClickable(addToCartBtn));
            addToCartBtn.click();

            // 5. Ждём появления и исчезновения тоста
            wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("#toast-container .toast")));
            wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector("#toast-container .toast")));

            // 6. Открываем корзину
            By cartBtn = By.id("open-cart-btn");
            wait.until(ExpectedConditions.elementToBeClickable(cartBtn));
            driver.findElement(cartBtn).click();
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("cartModal")));

            // 7. Проверяем, что товар есть в корзине
            // contains(.) ищет текст во всех вложенных элементах, а не только в прямом тексте узла
            By productInCart = By.xpath(
                    "//div[@id='cartModal']//div[contains(@class, 'cart-item')][contains(., '"
                            + productName + "')]");
            wait.until(ExpectedConditions.presenceOfElementLocated(productInCart));

            System.out.println("Товар успешно добавлен в корзину");
            saveScreenshot("1_2_cart_success");

        } catch (Exception e) {
            saveFailedScreenshot("1_2_error");
            savePageSource("1_2_cart_page.html");
            throw e;
        }
    }
}
