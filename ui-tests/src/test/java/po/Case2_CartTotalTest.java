package po;

import base.SelenideBaseTest;
import pages.MainPage;
import io.qameta.allure.Allure;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Owner;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import io.qameta.allure.TmsLink;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@Epic("Витрина интернет-магазина")
@Feature("Корзина и оформление заказа")
public class Case2_CartTotalTest extends SelenideBaseTest {

    private static final int FIRST_INDEX  = 0;
    private static final int SECOND_INDEX = 1;

    @Test
    @Story("Подсчёт итоговой суммы корзины")
    @DisplayName("Кейс 3.2 — итоговая сумма корзины равна сумме позиций")
    @Severity(SeverityLevel.CRITICAL)
    @Owner("qa-team")
    @TmsLink("SHOP-3.2")
    @Description("""
            Шаги:
             1. Открыть витрину, очистить корзину
             2. Добавить два РАЗНЫХ товара
             3. Открыть корзину
            Ожидаемый результат: 2 позиции, итоговая сумма = сумма цен позиций
            """)
    void cartTotalCountsCorrectly() {

        MainPage shop = new MainPage().openMainPage();

        Allure.parameter("Товар №1", "индекс " + FIRST_INDEX);
        Allure.parameter("Товар №2", "индекс " + SECOND_INDEX);

        Allure.step("Подготовка: очистить корзину и добавить два разных товара", () -> {
            shop.clearCart()
                    .addProductToCart(FIRST_INDEX)
                    .addProductToCart(SECOND_INDEX);
        });

        Allure.step("Проверка: в корзине 2 позиции, итог = сумма позиций", () -> {
            shop.openCart()
                    .check()
                    .cartModalIsVisible()
                    .cartItemsCountIs(2)
                    .cartTotalEqualsSumOfItems();
        });
    }
}