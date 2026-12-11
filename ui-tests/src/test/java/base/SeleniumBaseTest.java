package base;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;

public abstract class SeleniumBaseTest {

    protected static WebDriver driver;
    protected static WebDriverWait wait;

    // Конфигурация
    // protected static final String BASE_URL = "http://localhost:8080";
    // protected static final String ADMIN_USERNAME = "admin";
    // protected static final String ADMIN_PASSWORD = "secret123";

    protected static final String BASE_URL = Config.BASE_URL;
    protected static final String ADMIN_USERNAME = Config.ADMIN_LOGIN;
    protected static final String ADMIN_PASSWORD = Config.ADMIN_PASSWORD;

    // Пути
    protected static final String SCREENSHOTS_DIR = "screenshots/e2e";
    protected static final String FAIL_SCREENSHOTS_DIR = "screenshots/e2e/failed";

    @BeforeAll
    static void initBrowser() {
        Config.printConfiguration();
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--remote-allow-origins=*");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-gpu");
        options.addArguments("--window-size=1920,1080");

        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        System.out.println("✅ Браузер запущен.");
    }

    @AfterAll
    static void closeBrowser() {
        if (driver != null) {
            driver.quit();
            System.out.println("✅ Браузер закрыт.");
        }
    }

    // --- ВСПОМОГАТЕЛЬНЫЕ МЕТОДЫ ---

    /**
     * Сохраняет страницу (HTML) в файл
     */
    protected void savePageSource(String fileName) {
        try {
            String pageSource = driver.getPageSource();
            String path = "screenshots/" + fileName;
            File file = new File(path);
            if (file.getParentFile() != null && !file.getParentFile().exists()) {
                file.getParentFile().mkdirs();
            }
            try (FileWriter writer = new FileWriter(file)) {
                writer.write(pageSource);
            }
            System.out.println("📄 HTML сохранён: " + path);
        } catch (Exception e) {
            System.err.println("Не удалось сохранить HTML: " + e.getMessage());
        }
    }

    /**
     * Сохраняет скриншот
     */
    protected void saveScreenshot(String name) {
        try {
            Path dir = Path.of(SCREENSHOTS_DIR);
            Files.createDirectories(dir);
            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            Path dst = dir.resolve(name + ".png");
            Files.copy(src.toPath(), dst, StandardCopyOption.REPLACE_EXISTING);
            System.out.println("📸 Скриншот: " + dst);
        } catch (IOException e) {
            System.err.println("Ошибка скриншота: " + e.getMessage());
        }
    }

    /**
     * Сохраняет скриншот ошибки
     */
    protected void saveFailedScreenshot(String name) {
        try {
            Path dir = Path.of(FAIL_SCREENSHOTS_DIR);
            Files.createDirectories(dir);
            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            Path dst = dir.resolve(name + ".png");
            Files.copy(src.toPath(), dst, StandardCopyOption.REPLACE_EXISTING);
            System.out.println("📸 Скриншот ошибки: " + dst);
        } catch (IOException e) {
            System.err.println("Ошибка скриншота ошибки: " + e.getMessage());
        }
    }

    /**
     * Выход из админки (очистка сессии)
     */
    protected void logoutFromAdmin() {
        try {
            driver.get(BASE_URL);
            driver.manage().deleteAllCookies();
            System.out.println("🔚 Выход из админки (cookies очищены).");
        } catch (Exception e) {
            System.out.println("⚠️ Warning clearing cookies: " + e.getMessage());
        }
    }

    /**
     * Логин в админку через UI
     */
    protected void loginToAdmin() {
        try {
            // 1. Переходим на главную
            driver.get(BASE_URL);

            // 2. Ждём загрузки витрины
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".product-card")));

            // 3. Нажимаем "Администрирование"
            By adminLink = By.cssSelector("a[href='/admin']");
            wait.until(ExpectedConditions.elementToBeClickable(adminLink));
            driver.findElement(adminLink).click();

            // 4. Ждём появления формы логина
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("username")));

            // 5. Заполняем логин и пароль
            driver.findElement(By.id("username")).clear();
            driver.findElement(By.id("username")).sendKeys(ADMIN_USERNAME);

            driver.findElement(By.id("password")).clear();
            driver.findElement(By.id("password")).sendKeys(ADMIN_PASSWORD);

            // 6. Нажимаем "Sign In"
            By signInBtn = By.cssSelector("button[type='submit']");
            wait.until(ExpectedConditions.elementToBeClickable(signInBtn));
            driver.findElement(signInBtn).click();

            // 7. Ждём перехода на админку
            wait.until(ExpectedConditions.urlContains("/admin"));

            System.out.println("Логин успешен. Мы на странице админки.");

        } catch (Exception e) {
            saveFailedScreenshot("login_error");
            savePageSource("login_page.html");
            throw new RuntimeException("Ошибка при логине в админку", e);
        }
    }

    /**
     * Добавляет товар в корзину через UI (если товар уже есть)
     */
    protected void addToCart(String productName) {
        try {
            driver.get(BASE_URL);
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".product-card")));

            By productCard = By.cssSelector("div.product-card[data-name='" + productName + "']");
            wait.until(ExpectedConditions.presenceOfElementLocated(productCard));

            WebElement card = driver.findElement(productCard);
            WebElement btn = card.findElement(By.cssSelector("button[data-action='add-to-cart']"));
            wait.until(ExpectedConditions.elementToBeClickable(btn));
            btn.click();

            wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("#toast-container .toast")));
            wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector("#toast-container .toast")));

            System.out.println("Товар '" + productName + "' добавлен в корзину.");

        } catch (Exception e) {
            saveFailedScreenshot("add_to_cart_error");
            savePageSource("cart_page.html");
            throw new RuntimeException("Ошибка при добавлении в корзину", e);
        }
    }
}
