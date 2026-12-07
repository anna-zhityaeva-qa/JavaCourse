package selenide;

import base.SelenideBaseTest;
import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static com.codeborne.selenide.Selenide.*;

import base.Config;

public class Test6_Selenide_PayOrder extends SelenideBaseTest {

    @Test
    void test3_1_PayThreeUnitsUnder300() {
        // Configuration.timeout = 30000;
        Configuration.timeout = Config.ELEMENT_TIMEOUT;
        System.out.println("Test 3.1: Pay 3 units under 300 rub");

        open("/");

        ElementsCollection addButtons = $$("button[data-action='add-to-cart']");
        System.out.println("Found add-to-cart buttons: " + addButtons.size());

        SelenideElement targetAddBtn = addButtons.get(1);
        targetAddBtn.click();
        sleep(500);
        System.out.println("Added 'gematogen' (65 rub) to cart");

        // 2. Открываем корзину
        $("#open-cart-btn").click();
        SelenideElement cartModal = $("#cartModal");
        cartModal.shouldBe(Condition.visible, Duration.ofSeconds(15));
        System.out.println("Cart modal is visible");

        // 3. Увеличиваем количество до 3 (два клика на '+')
        SelenideElement plusBtn = cartModal.find("button[data-action='cart-qty'][data-step='1']");
        plusBtn.shouldBe(Condition.visible);
        plusBtn.click();
        sleep(300);
        plusBtn.click();
        sleep(300);
        System.out.println("Quantity increased to 3");

        // 4. Проверяем сумму
        // Ищем последний span с "₽" (это общая сумма)
        ElementsCollection allSpans = cartModal.findAll("span");
        SelenideElement totalSpan = null;

        for (int i = allSpans.size() - 1; i >= 0; i--) {
            SelenideElement span = allSpans.get(i);
            if (span.getText().contains("₽")) {
                totalSpan = span;
                break;
            }
        }

        Assertions.assertNotNull(totalSpan, "Сумма в корзине не найдена");
        totalSpan.shouldBe(Condition.visible);

        String totalText = totalSpan.getText();
        String digitsOnly = totalText.replaceAll("\\D", "");
        int totalSum = Integer.parseInt(digitsOnly);
        System.out.println("Total sum in cart: " + totalSum + " rub");

        // 5. Проверяем: сумма <= 300
        Assertions.assertTrue(totalSum <= 300,
                "Total sum " + totalSum + " rub exceeds limit 300 rub!");
        System.out.println("Budget OK (<=300 rub)");

        // 6. Нажимаем "Оформить заказ"
        SelenideElement orderBtn = cartModal.find("#makeOrder");
        orderBtn.shouldBe(Condition.visible);
        orderBtn.shouldBe(Condition.not(Condition.disabled));
        orderBtn.click();
        System.out.println("Clicked 'Make order' button");

        // 7. Проверяем уведомление
        SelenideElement toast = $(".toast");
        toast.shouldBe(Condition.visible, Duration.ofSeconds(10));
        toast.shouldHave(Condition.text("Заказ принят в обработку"));
        System.out.println("Toast received: 'Zakaz prinyat v obrabotku'");

        System.out.println("TEST 3.1 PASSED!");
    }
}