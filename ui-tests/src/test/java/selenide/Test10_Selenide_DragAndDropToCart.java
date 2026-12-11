package selenide;

import base.SelenideBaseTest;
import com.codeborne.selenide.DragAndDropOptions;
import com.codeborne.selenide.SelenideElement;
import org.junit.jupiter.api.Test;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.*;

public class Test10_Selenide_DragAndDropToCart extends SelenideBaseTest {

    @Test
    void testDragAndDropToCart() {
        System.out.println("Открываем страницу...");
        open("/");
        sleep(1000);

        System.out.println("Ждём загрузки товаров...");
        $("#products-list").shouldBe(visible);
        sleep(1000);

        SelenideElement firstCard = $$(".product-card").first();
        firstCard.shouldBe(visible);
        System.out.println("Нашли первый товар");

        SelenideElement cartButton = $("#open-cart-btn");
        cartButton.shouldBe(visible);
        System.out.println("Нашли кнопку корзины");
        sleep(1000);

        System.out.println("Перетаскиваем товар в корзину...");
        firstCard.dragAndDrop(DragAndDropOptions.to(cartButton));
        sleep(2000);

        System.out.println("Проверяем счётчик корзины...");
        $("#cart-count").shouldHave(text("1"));
        System.out.println("Drag-and-Drop выполнен, счётчик корзины = 1");
        sleep(1000);
    }
}
