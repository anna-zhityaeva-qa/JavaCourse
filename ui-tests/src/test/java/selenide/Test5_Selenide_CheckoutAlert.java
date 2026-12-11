package selenide;

import base.SelenideBaseTest;
import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.SelenideElement;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static com.codeborne.selenide.CollectionCondition.size;
import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.*;

import base.Config;

public class Test5_Selenide_CheckoutAlert extends SelenideBaseTest {

    @Test
    void testCheckoutAlert() {
        // Configuration.timeout = 15000;
        Configuration.timeout = Config.ELEMENT_TIMEOUT;
        System.out.println("Старт теста: Оформление заказа");

        // 1. Авторизация
        loginAsAdmin();

        // 2. Добавляем товар
        open("/");
        $$("button[data-action='add-to-cart']").first().click();
        sleep(1000); // Ждем, пока JS добавит товар в массив

        // 3. Открываем корзину
        $("#open-cart-btn").click();
        $("#cartModal").shouldBe(visible, Duration.ofSeconds(5));

        // Проверяем, что товар есть
        int itemsBefore = $("#cartModal").findAll(".cart-item").size();
        Assertions.assertTrue(itemsBefore > 0, "Корзина пуста");
        System.out.println("Товаров в корзине: " + itemsBefore);

        // 4. Нажимаем "Оформить заказ"
        $("#makeOrder").click();

        // 5. ЖДЕМ ТОСТ МГНОВЕННО
        // Так как тост живет всего 5 секунд, искать нужно сразу
        SelenideElement toast = $(".toast");

        // Ждем появления тоста
        toast.shouldBe(visible, Duration.ofSeconds(5));

        // Проверяем текст (из скриншота JS: "Заказ принят в обработку")
        toast.shouldHave(text("Заказ принят в обработку"));
        System.out.println("Уведомление получено: " + toast.getText());

        // 6. Проверяем очистку корзины
        // Ждем, пока список товаров опустеет
        $("#cartModal").findAll(".cart-item").shouldHave(size(0), Duration.ofSeconds(5));
        System.out.println("Корзина очищена");

        System.out.println("Тест пройден успешно!");
    }
}