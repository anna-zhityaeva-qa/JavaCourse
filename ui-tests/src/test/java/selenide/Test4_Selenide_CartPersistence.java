package selenide;

import base.SelenideBaseTest;
import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import com.codeborne.selenide.WebDriverRunner;
import org.junit.jupiter.api.Test;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.*;

import base.Config;

public class Test4_Selenide_CartPersistence extends SelenideBaseTest {

    @Test
    void testCartPersistsAfterReload() {
        System.out.println("Старт теста: Проверка сохранения корзины");

        // ============================================
        // ШАГ 0: АВТОРИЗАЦИЯ
        // ============================================
        System.out.println("Авторизуемся как admin...");
        open("/login");
        sleep(1000);

        // $("#username").setValue("admin");
        // $("#password").setValue("secret123");
        $("#username").setValue(Config.ADMIN_LOGIN);
        $("#password").setValue(Config.ADMIN_PASSWORD);
        $("button[type='submit']").click();
        sleep(2000);

        String currentUrl = WebDriverRunner.getWebDriver().getCurrentUrl();
        if (currentUrl.contains("login") || currentUrl.contains("signin")) {
            throw new AssertionError("Не удалось авторизоваться. URL: " + currentUrl);
        }
        System.out.println("Авторизация успешна. URL: " + currentUrl);

        // ============================================
        // ШАГ 1: Открываем главную и добавляем товар
        // ============================================
        open("/");
        sleep(2000);

        SelenideElement firstProduct = $$(".product-card").first();
        firstProduct.$("button[data-action='add-to-cart']").click();
        sleep(1500);
        System.out.println("Товар добавлен в корзину");

        SelenideElement cartCount = $("#cart-count");
        cartCount.shouldHave(text("1"));
        System.out.println("Счетчик корзины: " + cartCount.getText());

        // ============================================
        // ШАГ 2: ДИАГНОСТИКА - Хранилище ДО refresh
        // ============================================
        String storageBefore = executeJavaScript(
                "return JSON.stringify({localStorage: localStorage, sessionStorage: sessionStorage, cookies: document.cookie});"
        );
        System.out.println("Хранилище ДО refresh: " + storageBefore);

        // ============================================
        // ШАГ 3: Открываем корзину
        // ============================================
        $("#open-cart-btn").click();
        sleep(1000);

        SelenideElement cartModal = $("#cartModal");
        cartModal.shouldBe(visible);
        System.out.println("Модалка корзины открыта");

        ElementsCollection cartItems = $$(".cart-item");
        if (cartItems.isEmpty()) {
            throw new AssertionError("Товар не отображается в корзине.");
        }
        cartItems.first().shouldBe(visible);
        System.out.println("Товар виден в корзине ДО refresh");

        // ============================================
        // ШАГ 4: ДИАГНОСТИКА - HTML модалки
        // ============================================
        System.out.println("--- HTML #cartModal (outerHTML) ---");
        String modalHtml = executeJavaScript(
                "return arguments[0].outerHTML;", $("#cartModal")
        );
        System.out.println(modalHtml);
        System.out.println("--- Конец HTML ---");

        // Выводим все кнопки/элементы с "close" в названии
        ElementsCollection closeElements = $$("#cartModal [class*='close'], #cartModal [id*='close']");
        System.out.println("Элементов с 'close' в class/id: " + closeElements.size());
        for (int i = 0; i < closeElements.size(); i++) {
            SelenideElement el = closeElements.get(i);
            System.out.println("  [" + i + "] tag=" + el.getTagName() +
                    " id='" + el.getAttribute("id") + "'" +
                    " class='" + el.getAttribute("class") + "'" +
                    " text='" + el.getText() + "'");
        }

        // ============================================
        // ШАГ 5: ЗАКРЫВАЕМ МОДАЛКУ
        // ============================================
        closeCartModalSafely();
        sleep(500);

        // ============================================
        // ШАГ 6: Обновляем страницу
        // ============================================
        System.out.println("Обновляем страницу...");
        refresh();
        sleep(3000);

        String afterRefreshUrl = WebDriverRunner.getWebDriver().getCurrentUrl();
        System.out.println("URL после refresh: " + afterRefreshUrl);

        if (afterRefreshUrl.contains("login") || afterRefreshUrl.contains("signin")) {
            throw new AssertionError("После refresh() перенаправлен на логин. URL: " + afterRefreshUrl);
        }

        // ============================================
        // ШАГ 7: ДИАГНОСТИКА - Хранилище ПОСЛЕ refresh
        // ============================================
        String storageAfter = executeJavaScript(
                "return JSON.stringify({localStorage: localStorage, sessionStorage: sessionStorage, cookies: document.cookie});"
        );
        System.out.println("Хранилище ПОСЛЕ refresh: " + storageAfter);

        // ============================================
        // ШАГ 8: ПРОВЕРКА - Счетчик корзины после refresh
        // ============================================
        String countAfter = $("#cart-count").getText();
        System.out.println("Счетчик корзины после refresh: " + countAfter);

        if ("0".equals(countAfter)) {
            System.out.println("Приложение НЕ сохраняет корзину после refresh.");
            System.out.println("Хранилище до: " + storageBefore);
            System.out.println("Хранилище после: " + storageAfter);
            throw new AssertionError(
                    "[БАГ ПРИЛОЖЕНИЯ] Товар НЕ сохранился после обновления. " +
                            "Ожидалось: 1, Получено: 0"
            );
        } else {
            // Открываем корзину для проверки содержимого
            $("#open-cart-btn").click();
            sleep(1500);
            $("#cartModal").shouldBe(visible);

            ElementsCollection cartItemsAfter = $$(".cart-item");
            int itemCountAfter = cartItemsAfter.size();
            System.out.println("Товаров в корзине после refresh: " + itemCountAfter);

            if (itemCountAfter > 0) {
                cartItemsAfter.first().shouldBe(visible);
                System.out.println("УСПЕХ! Товар сохранился после обновления страницы.");
            } else {
                throw new AssertionError(
                        "[БАГ ПРИЛОЖЕНИЯ] Счетчик показывает " + countAfter +
                                ", но в корзине нет элементов .cart-item"
                );
            }
        }

        sleep(3000);
    }

    /**
     * Безопасно закрывает модалку корзины.
     * По скриншоту DevTools: <span id="close-modal">X</span>
     */
    private void closeCartModalSafely() {
        try {
            // Вариант 1: #close-modal
            SelenideElement closeBtn = $("#close-modal");
            if (closeBtn.exists()) {
                closeBtn.click();
                System.out.println("Модалка закрыта через #close-modal");
                return;
            }

            // Вариант 2: span.close-model
            closeBtn = $("span.close-model");
            if (closeBtn.exists()) {
                closeBtn.click();
                System.out.println("Модалка закрыта через span.close-model");
                return;
            }

            // Вариант 3: .close-model
            closeBtn = $(".close-model");
            if (closeBtn.exists()) {
                closeBtn.click();
                System.out.println("Модалка закрыта через .close-model");
                return;
            }

            // Вариант 4: [data-action='close-cart']
            closeBtn = $("[data-action='close-cart']");
            if (closeBtn.exists()) {
                closeBtn.click();
                System.out.println("Модалка закрыта через [data-action='close-cart']");
                return;
            }

            // Вариант 5: Клик по фону модалки (backdrop)
            executeJavaScript(
                    "var modal = document.getElementById('cartModal');" +
                            "if (modal && modal.onclick) { modal.onclick(); }"
            );

            // Финальный fallback: прячем через JS
            executeJavaScript(
                    "var modal = document.getElementById('cartModal');" +
                            "if (modal) { modal.style.display = 'none'; }"
            );
            System.out.println("Кнопка закрытия не найдена. Скрыл модалку через JS.");

        } catch (Exception e) {
            executeJavaScript(
                    "var modal = document.getElementById('cartModal');" +
                            "if (modal) { modal.style.display = 'none'; }"
            );
            System.out.println("Ошибка при закрытии модалки: " + e.getMessage() +
                    ". Скрыл модалку через JS.");
        }
    }
}