package selenide;

import base.SelenideBaseTest;
import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.SelenideElement;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.Random;

import static com.codeborne.selenide.Selenide.*;

import base.Config;

/**
 * 3.3: Войти в админку и добавить товар. Проверить уведомление.
 * 3.5: Генерация тестовых данных.
 */
public class Test8_Selenide_AddProductAlert extends SelenideBaseTest {

    @Test
    void testAddProductWithAlert() {
        Configuration.timeout = 30000;
        Configuration.timeout = Config.ELEMENT_TIMEOUT;

        // === 3.5: Генерация данных ===
        String productName = "Товар_Тест_" + System.currentTimeMillis();
        Random random = new Random();
        int price = 50 + random.nextInt(200); // 50-250
        System.out.println("Generated: name='" + productName + "', price=" + price);

        // === 3.3: Вход в админку ===
        loginAsAdmin();
        System.out.println("Logged in as admin");

        // === Переход на страницу админки ===
        open("/admin");
        sleep(1000);

        // === Заполняем форму добавления товара ===
        SelenideElement nameField = $("#n-name");
        SelenideElement priceField = $("#n-price");

        nameField.shouldBe(Condition.visible);
        priceField.shouldBe(Condition.visible);

        nameField.clear();
        nameField.setValue(productName);

        priceField.clear();
        priceField.setValue(String.valueOf(price));

        System.out.println("Form filled: name='" + productName + "', price=" + price);

        // === Отправляем форму ===
        SelenideElement addBtn = $("#add-btn");
        addBtn.shouldBe(Condition.visible).click();
        System.out.println("Clicked 'Создать'");

        // === Проверяем уведомление ===
        SelenideElement toast = $("#toast-container .toast");
        toast.shouldBe(Condition.visible, Duration.ofSeconds(10));
        toast.shouldHave(Condition.text("Товар успешно добавлен!"));
        System.out.println("Toast: '" + toast.getText() + "'");
        System.out.println("✅ Уведомление проверено успешно");

        // === Ждём, пока товар появится в таблице ===
        sleep(1500);

        // === Проверяем, что товар появился в таблице ===
        SelenideElement productInput = $x(
                "//*[@id='tbody']//input[contains(@value, '" + productName + "')]"
        );

        productInput.shouldBe(Condition.visible, Duration.ofSeconds(10));
        System.out.println("✅ Product found in table: " + productName);

        System.out.println("TEST 3.3 PASSED! Product '" + productName + "' added successfully.");
    }
}