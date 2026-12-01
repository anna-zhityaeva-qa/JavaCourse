package selenide;

import base.SelenideBaseTest;
import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$x;
import static com.codeborne.selenide.Selenide.open;

public class Test9_Selenide_EditProduct extends SelenideBaseTest {

    @Test
    void testEditProduct() {
        loginAsAdmin();
        System.out.println("Logged in as admin");

        open("/admin");
        waitUntilTableLoaded();

        // Берём первую строку по id
        SelenideElement firstInput = $("#nm-1");
        firstInput.shouldBe(Condition.visible, Duration.ofSeconds(10));
        String originalName = firstInput.getValue();
        System.out.println("Original: '" + originalName + "'");

        // Меняем название
        String newProductName = "Edited_Product_" + System.currentTimeMillis();
        firstInput.clear();
        firstInput.setValue(newProductName);
        System.out.println("New: '" + newProductName + "'");

        // Нажимаем "Сохранить"
        SelenideElement saveBtn = $x(
                "//input[@id='nm-1']/ancestor::tr/.//button[contains(., 'Сохранить')]"
        );
        saveBtn.shouldBe(Condition.visible, Duration.ofSeconds(10));
        saveBtn.click();
        System.out.println("Clicked 'Сохранить'");

        // Ждём обновления значения
        firstInput.shouldHave(Condition.value(newProductName), Duration.ofSeconds(15));
        System.out.println("Updated to: '" + newProductName + "'");

        // Возвращаем исходное значение
        firstInput.clear();
        firstInput.setValue(originalName);
        saveBtn.click();
        firstInput.shouldHave(Condition.value(originalName), Duration.ofSeconds(15));
        System.out.println("Restored to: '" + originalName + "'");

        System.out.println("TEST 9 PASSED! Product edited and restored successfully.");
    }

    private void waitUntilTableLoaded() {
        SelenideElement tbody = $("#tbody");
        tbody.shouldBe(Condition.visible, Duration.ofSeconds(10));
        tbody.find("tr").shouldBe(Condition.visible, Duration.ofSeconds(10));
    }
}