package selenide;

import base.Config;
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

/**
 * Кейс 3.2: Добавить в корзину несколько разных товаров и проверить,
 * что общая цена в корзине считается корректно.
 */
public class Test7_Selenide_CartTotal extends SelenideBaseTest {

    @Test
    void test3_2_CartTotalCalculationCorrect() {
        // Configuration.timeout = 30000;
        Configuration.timeout = Config.ELEMENT_TIMEOUT;
        System.out.println("Test 3.2: Cart total calculation with multiple items");

        open("/");
        clearCartIfNeeded();

        // === 1. Добавляем 2 разных товара ===
        ElementsCollection addBtns = $$("button[data-action='add-to-cart']");
        Assertions.assertTrue(addBtns.size() >= 2,
                "На витрине должно быть минимум 2 товара, найдено: " + addBtns.size());
        System.out.println("Found " + addBtns.size() + " products");

        addBtns.get(0).click();
        sleep(500);
        addBtns.get(1).click();
        sleep(500);
        System.out.println("Added 2 products to cart");

        // === 2. Открываем корзину ===
        $("#open-cart-btn").click();
        SelenideElement cartModal = $("#cartModal");
        cartModal.shouldBe(Condition.visible, Duration.ofSeconds(15));
        System.out.println("Cart modal is visible");

        // === 3. Читаем цены товаров ===
        ElementsCollection cartItems = cartModal.findAll("div.cart-item");
        Assertions.assertTrue(cartItems.size() == 2,
                "В корзине должно быть 2 товара, найдено: " + cartItems.size());

        int expectedTotal = 0;
        for (int i = 0; i < cartItems.size(); i++) {
            SelenideElement item = cartItems.get(i);

            SelenideElement priceDiv = item.find("div[style*='width:70px']");
            priceDiv.shouldBe(Condition.visible);

            String priceText = priceDiv.getText().trim();
            System.out.println("Product #" + (i + 1) + " price: '" + priceText + "'");

            String digits = priceText.replaceAll("\\D", "");
            Assertions.assertFalse(digits.isEmpty(),
                    "Не удалось извлечь число из цены: '" + priceText + "'");

            int price = Integer.parseInt(digits);
            expectedTotal += price;
        }

        System.out.println("Expected total: " + expectedTotal + " rub");

        // === 4. Читаем общую сумму ===
        SelenideElement totalDiv = cartModal.find("div[style*='margin-top:20px']");
        totalDiv.shouldBe(Condition.visible);

        String totalText = totalDiv.getText().trim();
        System.out.println("Total div text: '" + totalText + "'");

        // Извлекаем число перед "₽"
        String digits = totalText.replaceAll("[^0-9₽]", "").replace("₽", "");
        Assertions.assertFalse(digits.isEmpty(),
                "Не удалось извлечь сумму из: '" + totalText + "'");

        int actualTotal = Integer.parseInt(digits);
        System.out.println("Actual total: " + actualTotal + " rub");

        // === 5. Проверяем корректность ===
        Assertions.assertEquals(expectedTotal, actualTotal,
                "Сумма в корзине (" + actualTotal + ") != сумма цен (" + expectedTotal + ")");

        System.out.println("TOTAL MATCHES: " + expectedTotal + " rub ✓");
        System.out.println("TEST 3.2 PASSED!");
    }

    private void clearCartIfNeeded() {
        SelenideElement openCartBtn = $("#open-cart-btn");
        if (!openCartBtn.exists()) return;
        openCartBtn.click();
        SelenideElement cartModal = $("#cartModal");
        if (!cartModal.exists()) return;
        cartModal.shouldBe(Condition.visible, Duration.ofSeconds(5));

        ElementsCollection removeBtns = cartModal.findAll("button[data-action='remove']");
        for (int i = removeBtns.size() - 1; i >= 0; i--) {
            removeBtns.get(i).click();
            sleep(200);
        }

        SelenideElement closeBtn = $("#close-modal");
        if (closeBtn.exists() && closeBtn.is(Condition.visible)) {
            closeBtn.click();
            sleep(300);
        }
    }
}