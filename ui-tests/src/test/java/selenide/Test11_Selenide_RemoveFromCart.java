package selenide;

import base.SelenideBaseTest;
import com.codeborne.selenide.DragAndDropOptions;
import com.codeborne.selenide.SelenideElement;
import org.junit.jupiter.api.Test;

import static com.codeborne.selenide.CollectionCondition.size;
import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.*;

public class Test11_Selenide_RemoveFromCart extends SelenideBaseTest {

    @Test
    void testRemoveItemFromCart() {
        System.out.println("Открываем страницу...");
        open("/");
        sleep(1000);

        $("#products-list").shouldBe(visible);
        sleep(1000);

        // 3. Добавляем товар в корзину через Drag-and-Drop
        SelenideElement firstCard = $$(".product-card").first();
        firstCard.shouldBe(visible);
        SelenideElement cartButton = $("#open-cart-btn");
        cartButton.shouldBe(visible);

        System.out.println("Перетаскиваем товар в корзину...");
        firstCard.dragAndDrop(DragAndDropOptions.to(cartButton));
        sleep(2000);

        if ($("#cart-count").getText().trim().equals("0")) {
            System.out.println("Счётчик = 0, повторяем Drag-and-Drop...");
            firstCard.dragAndDrop(DragAndDropOptions.to(cartButton));
            sleep(2000);
        }

        $("#cart-count").shouldHave(text("1"));
        System.out.println("Счётчик корзины = 1");

        System.out.println("Открываем корзину...");
        $("#open-cart-btn").click();
        sleep(1500);

        $("#cartModal").shouldBe(visible);
        System.out.println("Корзина открыта");
        sleep(1000);

        SelenideElement removeBtn = $$("button[data-action='remove']").first();
        removeBtn.shouldBe(visible, enabled);
        System.out.println("Удаляем товар из корзины...");
        removeBtn.click();
        sleep(2000);

        $$(".cart-item").shouldHave(size(0));
        System.out.println("Товар исчез из корзины");

        $("#cart-count").shouldHave(text("0"));
        System.out.println("Корзина пуста, счётчик = 0");
        sleep(1000);
    }
}
