package po;

import base.SelenideBaseTest;
import pages.MainPage;
import io.qameta.allure.Allure;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Issue;
import io.qameta.allure.Owner;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import io.qameta.allure.TmsLink;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@Epic("Витрина интернет-магазина")
@Feature("Корзина и оформление заказа")
public class Case1_PayOrderTest extends SelenideBaseTest {

    private static final int    UNITS     = 3;
    private static final int    BUDGET    = 300;
    private static final String EXPECTED_ALERT = "Заказ принят в обработку";

    @Test
    @Story("Оплата 3 единиц самого дешёвого товара")
    @DisplayName("Кейс 3.1 — оплатить 3 единицы товара на сумму не более 300 ₽")
    @Severity(SeverityLevel.CRITICAL)
    @Owner("qa-team")
    @TmsLink("SHOP-3.1")
    @Issue("SHOP-142")
    @Description("""
            Шаги:
             1. Открыть витрину и очистить корзину от остатков прошлых прогонов
             2. Найти самый дешёвый товар, зафиксировать его цену
             3. Добавить 3 единицы этого товара, открыть корзину
             4. Проверить: 1 позиция, итог = цена × 3, итог не превышает 300 ₽
             5. Оформить заказ
            Ожидаемый результат: показан toast "Заказ принят в обработку", корзина очищена
            """)
    void payThreeUnitsUnder300() {

        MainPage shop = new MainPage().openMainPage();

        Allure.step("Подготовка: очистить корзину от остатков прошлых прогонов", () -> {
            shop.clearCart();
        });

        int index     = shop.cheapestProductIndex();
        int unitPrice = shop.productPrice(index);

        Allure.parameter("Индекс самого дешёвого товара", index);
        Allure.parameter("Цена за единицу", unitPrice + " ₽");
        Allure.parameter("Количество", UNITS);
        Allure.parameter("Бюджет", "не более " + BUDGET + " ₽");

        Allure.step("Действие: добавить " + UNITS + " единиц товара и открыть корзину", () -> {
            shop.addProductToCart(index)
                    .addProductToCart(index)
                    .addProductToCart(index)
                    .openCart();
        });

        Allure.step("Проверка: состав и сумма корзины соответствуют ожиданию", () -> {
            shop.check()
                    .cartModalIsVisible()
                    .cartItemsCountIs(1)
                    .cartTotalEquals(unitPrice * UNITS)
                    .cartTotalNotExceeds(BUDGET);
        });

        Allure.step("Проверка: заказ оформлен, toast показан, корзина очищена", () -> {
            shop.openMainPage()
                    .makeOrder()
                    .check()
                    .orderNotificationHasText(EXPECTED_ALERT)
                    .cartItemsCountIs(0);
        });
    }
}