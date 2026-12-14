package po;

import base.SelenideBaseTest;
import org.junit.jupiter.api.Test;
import pages.MainPage;

public class Case2_CartTotalTest extends SelenideBaseTest {

    @Test
    void cartTotalCountsCorrectly() {
        MainPage shop = new MainPage().openMainPage();

        shop.clearCart()
                .addProductToCart(0)
                .addProductToCart(1)
                .openCart()
                .check()
                .cartModalIsVisible()
                .cartItemsCountIs(2)
                .cartTotalEqualsSumOfItems(); // сумма = сумма цен товаров в корзине
    }
}
