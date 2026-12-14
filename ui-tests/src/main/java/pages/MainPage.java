package pages;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.codeborne.selenide.Condition.attribute;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;
import static com.codeborne.selenide.Selenide.open;

public class MainPage {

    private static final Pattern PRICE_WITH_CURRENCY = Pattern.compile(
            "(\\d+)\\s*(?:₽|руб|р)", Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);

    private static final Pattern STANDALONE_NUMBER = Pattern.compile("(?<!\\w)(\\d+)(?!\\w)");

    // ---------- Витрина ----------
    SelenideElement mainTitle = $("#main-title").as("Заголовок страницы");
    SelenideElement adminButton = $("#admin").as("Кнопка 'Администрирование'");
    SelenideElement cartButton = $("#open-cart-btn").as("Кнопка 'Корзина'");
    SelenideElement cartCounter = $("#cart-count").as("Счётчик корзины");
    SelenideElement qtyInput = $("input.qty-input").as("Поле количества");

    ElementsCollection productCards = $$(".product-card").as("Карточки товаров");
    ElementsCollection addToCartButtons =
            $$("button[data-action='add-to-cart']").as("Кнопки 'В корзину'");

    // ---------- Корзина ----------
    SelenideElement cartModal = $("#cartModal").as("Модальное окно корзины");
    SelenideElement cartTotal =
            $("#cartModal div[style*='margin-top:20px']").as("Сумма заказа");
    SelenideElement makeOrderButton = $("#makeOrder").as("Кнопка 'Оформить заказ'");
    SelenideElement closeModal = $("#close-modal").as("Кнопка закрытия корзины");
    SelenideElement orderToast = $(".toast").as("Уведомление о заказе");

    ElementsCollection cartItems = $$("#cartModal .cart-item").as("Товары в корзине");

    // ---------- Навигация ----------

    public MainPage openMainPage() {
        open("/");
        return this;
    }

    public AdminPage clickAdmin() {
        adminButton.click();
        return new AdminPage();
    }

    // ---------- Витрина ----------

    public MainPage addProductToCart(int index) {
        int before = currentCartCount();
        addToCartButtons.get(index).click();
        cartCounter.shouldHave(Condition.exactText(String.valueOf(before + 1)));
        return this;
    }

    /** Клик "В корзину" у товара по имени */
    public MainPage addProductToCart(String name) {
        addToCartButtons.find(attribute("data-name", name)).click();
        return this;
    }

    /** Ввести количество в поле ввода у первого товара */
    public MainPage setQtyOnFirstCard(String value) {
        qtyInput.setValue(value);
        return this;
    }

    /** Ввести количество в поле у товара */
    public MainPage setQtyOnCard(int index, String value) {
        productCards.get(index).$("input.qty-input").setValue(value);
        return this;
    }

    // ---------- Корзина ----------

    public MainPage openCart() {
        cartButton.click();
        return this;
    }

    /** Увеличить количество первого товара в корзине */
    public MainPage increaseCartItemQty(int times) {
        for (int i = 0; i < times; i++) {
            cartModal.$("button[data-action='cart-qty'][data-step='1']").click();
        }
        return this;
    }

    /** Удалить первый товар из корзины */
    public MainPage removeFirstCartItem() {
        cartModal.$("button[data-action='remove']").click();
        return this;
    }

    /** Полная очистка корзины */
    public MainPage clearCart() {
        cartButton.click();
        int safety = 20;
        while (cartModal.$$("button[data-action='remove']").size() > 0 && safety-- > 0) {
            cartModal.$("button[data-action='remove']").click();
        }
        closeModal.click();
        return this;
    }

    public MainPage makeOrder() {
        makeOrderButton.click();
        return this;
    }

    public MainPage closeCart() {
        closeModal.click();
        return this;
    }

    // ---------- Читающие методы (используются ассертами) ----------

    public int productsCount() {
        return productCards.size();
    }

    public String cartCountText() {
        return cartCounter.getText().trim();
    }

    /** Текст заголовка витрины */
    public String mainTitleText() {
        return mainTitle.getText().trim();
    }

    /** Цена первого товара в корзине (сумма его строки) */
    public int firstCartItemPrice() {
        return parsePrice(cartItems.first().$("div[style*='width:70px']").getText());
    }

    /** Сумма цен всех товаров в корзине */
    public int cartItemsSum() {
        int sum = 0;
        for (SelenideElement item : cartItems) {
            sum += parsePrice(item.$("div[style*='width:70px']").getText());
        }
        return sum;
    }

    /** Итоговая сумма из корзины */
    public int cartTotalSum() {
        return parsePrice(cartTotal.getText());
    }

    /** Текст карточки товара на витрине */
    public String productCardText(int index) {
        return productCards.get(index).getText();
    }

    /** Цена товара на витрине */
    public int productPrice(int index) {
        return parsePrice(productCards.get(index).getText());
    }

    /** Индекс самого дешёвого товара на витрине */
    public int cheapestProductIndex() {
        int best = -1;
        int bestPrice = Integer.MAX_VALUE;
        for (int i = 0; i < productCards.size(); i++) {
            String text = productCards.get(i).getText();
            if (!hasPrice(text)) {
                continue; // карточка без распознаваемой цены — пропускаем
            }
            int price = parsePrice(text);
            if (price < bestPrice) {
                bestPrice = price;
                best = i;
            }
        }
        if (best == -1) {
            String sample = productCards.isEmpty() ? "карточек нет вообще"
                    : productCards.first().getText();
            throw new AssertionError(
                    "На витрине не найдено ни одной карточки с ценой. Текст первой карточки: "
                            + sample);
        }
        return best;
    }

    /** Текущее значение счётчика корзины */
    private int currentCartCount() {
        String text = cartCounter.getText().trim();
        if (text.isEmpty()) {
            return 0;
        }
        return Integer.parseInt(text.replaceAll("\\D", ""));
    }

    private static boolean hasPrice(String text) {
        return PRICE_WITH_CURRENCY.matcher(text).find() || STANDALONE_NUMBER.matcher(text).find();
    }

    /**
     * Извлечь цену */
    private static int parsePrice(String text) {
        Matcher currency = PRICE_WITH_CURRENCY.matcher(text);
        if (currency.find()) {
            return Integer.parseInt(currency.group(1));
        }
        Matcher plain = STANDALONE_NUMBER.matcher(text);
        if (plain.find()) {
            return Integer.parseInt(plain.group(1));
        }
        throw new AssertionError("Не удалось извлечь цену из текста: " + text);
    }

    // ---------- Точка входа в проверки ----------

    public MainPageAssert check() {
        return new MainPageAssert(this);
    }
}
