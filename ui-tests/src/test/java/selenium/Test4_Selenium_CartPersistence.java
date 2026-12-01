package selenium;

import base.SeleniumBaseTest;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class Test4_Selenium_CartPersistence extends SeleniumBaseTest {

    /**
     * Выводит содержимое localStorage и sessionStorage в консоль
     */
    private void dumpStorage(String label) {
        JavascriptExecutor js = (JavascriptExecutor) driver;
        String local = (String) js.executeScript(
                "let o = {}; for (let i = 0; i < localStorage.length; i++) " +
                        "{ let k = localStorage.key(i); o[k] = localStorage.getItem(k); } " +
                        "return JSON.stringify(o);");
        String session = (String) js.executeScript(
                "let o = {}; for (let i = 0; i < sessionStorage.length; i++) " +
                        "{ let k = sessionStorage.key(i); o[k] = sessionStorage.getItem(k); } " +
                        "return JSON.stringify(o);");
        System.out.println("[" + label + "]");
        System.out.println("   localStorage:  " + local);
        System.out.println("   sessionStorage: " + session);
    }

    @Test
    void test1_4_CartPersistence() throws InterruptedException {
        String uniqueProductName = "Persist_" + System.currentTimeMillis();
        String uniquePrice = "50";

        System.out.println("=== ТЕСТ: Сохранение корзины после перезагрузки ===");

        try {
            // ЭТАП 1: Создание товара через админку
            loginToAdmin();

            wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("n-name")));

            driver.findElement(By.id("n-name")).clear();
            driver.findElement(By.id("n-name")).sendKeys(uniqueProductName);

            driver.findElement(By.id("n-price")).clear();
            driver.findElement(By.id("n-price")).sendKeys(uniquePrice);

            driver.findElement(By.id("add-btn")).click();

            wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("#toast-container .toast")));
            String toastText = driver.findElement(By.cssSelector("#toast-container .toast")).getText();
            System.out.println("Текст тоста: " + toastText);

            if (toastText.toLowerCase().contains("ошибк") || toastText.toLowerCase().contains("error")) {
                saveFailedScreenshot("1_4_add_rejected");
                throw new RuntimeException("Сервер отклонил добавление товара: " + toastText);
            }

            wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector("#toast-container .toast")));

            logoutFromAdmin();

            // ЭТАП 2: Добавление товара в корзину
            driver.get(BASE_URL);
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".product-card")));

            By productCard = By.cssSelector("div.product-card[data-name='" + uniqueProductName + "']");
            wait.until(ExpectedConditions.presenceOfElementLocated(productCard));

            WebElement card = driver.findElement(productCard);
            WebElement addToCartBtn = card.findElement(By.cssSelector("button[data-action='add-to-cart']"));
            wait.until(ExpectedConditions.elementToBeClickable(addToCartBtn));
            addToCartBtn.click();

            wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("#toast-container .toast")));
            wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector("#toast-container .toast")));

            String countBeforeReload = driver.findElement(By.id("cart-count")).getText();
            System.out.println("Счетчик корзины ДО перезагрузки: " + countBeforeReload);
            dumpStorage("ДО перезагрузки");

            // ЭТАП 3: Перезагрузка страницы
            driver.navigate().refresh();
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".product-card")));

            // ЭТАП 4: Проверка состояния корзины
            dumpStorage("ПОСЛЕ перезагрузки");

            By cartCount = By.id("cart-count");
            wait.until(ExpectedConditions.visibilityOfElementLocated(cartCount));
            wait.until(ExpectedConditions.not(
                    ExpectedConditions.textToBe(cartCount, "0")));

            String countAfterReload = driver.findElement(cartCount).getText();
            System.out.println("Счетчик корзины после перезагрузки: " + countAfterReload);

            driver.findElement(By.id("open-cart-btn")).click();
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("cartModal")));

            By productInCart = By.xpath(
                    "//div[@id='cartModal']//div[contains(@class, 'cart-item')][contains(., '"
                            + uniqueProductName + "')]");
            wait.until(ExpectedConditions.presenceOfElementLocated(productInCart));

            System.out.println("Корзина сохранилась после перезагрузки");
            saveScreenshot("1_4_persistence_success");

        } catch (Exception e) {
            // При падении тоже смотрим, что лежит в хранилище
            try {
                dumpStorage("НА МОМЕНТ ОШИБКИ");
            } catch (Exception ignored) { }
            saveFailedScreenshot("1_4_error");
            savePageSource("1_4_cart_page.html");
            throw e;
        }
    }
}
