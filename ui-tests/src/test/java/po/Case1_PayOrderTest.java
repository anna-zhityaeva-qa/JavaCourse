package po;

import base.SelenideBaseTest;
import org.junit.jupiter.api.Test;
import pages.MainPage;

public class Case1_PayOrderTest extends SelenideBaseTest {

    @Test
    void payThreeUnitsUnder300() {
        MainPage shop = new MainPage().openMainPage();

        // Чистим корзину от возможных остатков прошлых прогонов
        shop.clearCart();

        int index = shop.cheapestProductIndex();
        int unitPrice = shop.productPrice(index);

        shop.addProductToCart(index)
                .addProductToCart(index)
                .addProductToCart(index)
                .openCart();

        shop.check()
                .cartModalIsVisible()
                .cartItemsCountIs(1)
                .cartTotalEquals(unitPrice * 3)
                .cartTotalNotExceeds(300)
                .page()
                .makeOrder()
                .check()
                .orderNotificationHasText("Заказ принят в обработку")
                .cartItemsCountIs(0);
    }
}
