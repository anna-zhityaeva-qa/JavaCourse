package selenide;

import base.SelenideBaseTest;
import com.codeborne.selenide.SelenideElement;
import org.junit.jupiter.api.Test;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.*;

public class Test2_Selenide_AddToCart extends SelenideBaseTest {

    @Test
    void testAddToCartAndCheckInCart() {
        // 1. Открываем главную страницу
        System.out.println("Открываем страницу...");
        open("/");
        sleep(1000); // Пауза 1 секунда после открытия

        // 2. Ждём, пока загрузится список товаров
        System.out.println("Ждём загрузки товаров...");
        $("#products-list").shouldBe(visible);
        sleep(1000); // Пауза, чтобы увидеть товары

        // 3. Берём первый товар из списка
        SelenideElement firstProduct = $$(".product-card").first();
        firstProduct.shouldBe(visible);
        System.out.println("Нашли первый товар");
        sleep(1000); // Пауза, чтобы увидеть выделение товара

        // 4. Извлекаем название товара
        SelenideElement productTitle = firstProduct.$("h4");
        String productName = productTitle.getText().trim();
        System.out.println("🛒 Добавляем в корзину: " + productName);
        sleep(1000); // Пауза перед кликом

        // 5. Нажимаем кнопку "В корзину"
        SelenideElement addBtn = firstProduct.$("button[data-action='add-to-cart']");
        addBtn.shouldBe(visible);
        System.out.println("Кликаем по кнопке 'В корзину'...");
        addBtn.click();
        sleep(2000); // Пауза 2 секунды, чтобы увидеть, как изменился счётчик

        // 6. Проверяем, что счётчик стал 1
        System.out.println("Проверяем счётчик корзины...");
        $("#cart-count").shouldBe(text("1"));
        System.out.println("Счётчик корзины = 1");
        sleep(1000); // Пауза, чтобы увидеть результат

        // 7. Открываем корзину
        System.out.println("Открываем корзину...");
        $("#open-cart-btn").click();
        sleep(1500); // Пауза, чтобы увидеть, как открывается модалка

        // 8. Ждём, пока появится модалка
        $("#cartModal").shouldBe(visible);
        System.out.println("Корзина открыта");
        sleep(1000); // Пауза, чтобы увидеть содержимое

        // 9. Проверяем, что товар появился в корзине
        SelenideElement cartItem = $$(".cart-item").first();
        cartItem.shouldBe(visible);

        SelenideElement cartItemName = cartItem.$("b");
        cartItemName.shouldHave(text(productName));

        System.out.println("Товар " + productName + " успешно добавлен в корзину");
        sleep(2000); // Финальная пауза, чтобы увидеть результат перед закрытием
    }
}