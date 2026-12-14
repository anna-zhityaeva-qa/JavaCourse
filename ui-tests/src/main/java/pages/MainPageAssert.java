package pages;

import org.assertj.core.api.AbstractAssert;
import org.assertj.core.api.Assertions;

import static com.codeborne.selenide.CollectionCondition.size;
import static com.codeborne.selenide.CollectionCondition.sizeGreaterThan;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;

public class MainPageAssert extends AbstractAssert<MainPageAssert, MainPage> {

    public MainPageAssert(MainPage actual) {
        super(actual, MainPageAssert.class);
    }

    // ---------- Витрина ----------

    public MainPageAssert mainTitleIsVisible() {
        actual.mainTitle.shouldBe(visible);
        return this;
    }

    public MainPageAssert adminButtonIsVisible() {
        actual.adminButton.shouldBe(visible);
        return this;
    }

    public MainPageAssert cartButtonIsVisible() {
        actual.cartButton.shouldBe(visible);
        return this;
    }

    public MainPageAssert cartCounterIsVisible() {
        actual.cartCounter.shouldBe(visible);
        return this;
    }

    public MainPageAssert cartCounterHasText(String expected) {
        actual.cartCounter.shouldHave(text(expected));
        return this;
    }

    public MainPageAssert qtyInputIsVisible() {
        actual.qtyInput.shouldBe(visible);
        return this;
    }

    public MainPageAssert addToCartButtonsAreVisible() {
        actual.addToCartButtons.first().shouldBe(visible);
        return this;
    }

    public MainPageAssert productsAreVisible() {
        actual.productCards.first().shouldBe(visible);
        return this;
    }

    public MainPageAssert productsCountMoreThan(int min) {
        actual.productCards.shouldHave(sizeGreaterThan(min));
        return this;
    }

    public MainPageAssert productCardVisible(String name) {
        actual.productCards.findBy(text(name)).shouldBe(visible);
        return this;
    }

    // ---------- Корзина ----------

    public MainPageAssert cartModalIsVisible() {
        actual.cartModal.shouldBe(visible);
        return this;
    }

    public MainPageAssert cartItemsCountIs(int expected) {
        actual.cartItems.shouldHave(size(expected));
        return this;
    }

    public MainPageAssert cartTotalIsVisible() {
        actual.cartTotal.shouldBe(visible);
        return this;
    }

    public MainPageAssert makeOrderButtonIsVisible() {
        actual.makeOrderButton.shouldBe(visible);
        return this;
    }

    public MainPageAssert closeModalIsVisible() {
        actual.closeModal.shouldBe(visible);
        return this;
    }

    public MainPageAssert cartTotalNotExceeds(int max) {
        Assertions.assertThat(actual.cartTotalSum())
                .as("Сумма в корзине").isLessThanOrEqualTo(max);
        return this;
    }

    public MainPageAssert cartTotalEquals(int expected) {
        Assertions.assertThat(actual.cartTotalSum())
                .as("Сумма в корзине").isEqualTo(expected);
        return this;
    }

    /** Сумма в корзине равна сумме цен добавленных товаров */
    public MainPageAssert cartTotalEqualsSumOfItems() {
        Assertions.assertThat(actual.cartTotalSum())
                .as("Сумма в корзине").isEqualTo(actual.cartItemsSum());
        return this;
    }

    public MainPageAssert orderNotificationHasText(String expected) {
        actual.orderToast.shouldBe(visible).shouldHave(text(expected));
        return this;
    }

    // ---------- Возврат в цепочку ----------

    public MainPage page() {
        return actual;
    }
}
