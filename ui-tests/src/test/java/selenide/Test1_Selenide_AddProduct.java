package selenide;

import base.SelenideBaseTest;
import com.codeborne.selenide.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static com.codeborne.selenide.CollectionCondition.sizeGreaterThanOrEqual;
import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.sleep; // Оставляем sleep для контролируемых пауз

import base.Config;

public class Test1_Selenide_AddProduct extends SelenideBaseTest {

    private static final String TEST_PREFIX = "АвтоТест ";

    /**
     * НАСТРОЙКИ ТИМОВ (можно вынести в конфиг, но для ДЗ так проще)
     */
    // private static final int STANDARD_TIMEOUT = 10000; // 10 сек на ожидание элементов
    private static final int STANDARD_TIMEOUT = Config.ELEMENT_TIMEOUT;
    private static final int SHORT_PAUSE = 500;       // 0.5 сек короткая пауза после действий
    private static final int LONG_PAUSE = 1000;       // 1 сек длинная пауза после важных действий

    @Test
    void testAddProductAndCheckOnShop() {
        String testProductName = TEST_PREFIX + System.currentTimeMillis();
        // String testProductPrice = "999";
        String testProductPrice = Config.START_PRODUCT_PRICE;

        // Устанавливаем таймаут для этого теста (на случай если глобальный меньше)
        Configuration.timeout = STANDARD_TIMEOUT;

        System.out.println("🚀 Старт теста: " + testProductName);

        // 1. Логин
        loginAsAdmin();
        // Короткая пауза, чтобы дать странице полностью загрузиться после логаина
        sleep(SHORT_PAUSE);

        // 2. Считаем строки ДО
        int rowsBefore = Selenide.$$("#tbody tr").size();
        System.out.println("📊 Строк в таблице ДО: " + rowsBefore);

        // 3. Заполняем форму
        Selenide.$("#n-name").setValue(testProductName);
        sleep(SHORT_PAUSE); // Пауза, чтобы UI обновился (если есть валидация)

        Selenide.$("#n-price").setValue(testProductPrice);
        sleep(SHORT_PAUSE);

        Selenide.$("#add-btn").click();
        System.out.println("🔘 Кнопка добавления нажата. Ждем обновления таблицы...");

        // Длинная пауза после клика
        sleep(LONG_PAUSE);

        // 4. Ждём появления новой строки
        Selenide.$$("#tbody tr").shouldHave(sizeGreaterThanOrEqual(rowsBefore + 1));
        System.out.println("📊 Строк в таблице ПОСЛЕ: " + Selenide.$$("#tbody tr").size());

        // 5. Проверяем товар в последней строке
        Selenide.$$("#tbody tr input[type='text']").last()
                .shouldHave(value(testProductName));
        System.out.println("Товар добавлен в админку: " + testProductName);

        // Небольшая пауза перед переходом
        sleep(SHORT_PAUSE);

        // 6. Проверяем на витрине
        Selenide.open("/");
        // Ждем появления текста
        Selenide.$("body").shouldHave(partialText(testProductName), Duration.ofSeconds(10));
        System.out.println("Товар виден на публичной витрине: " + testProductName);
    }

    // ================================================================
    // ОЧИСТКА: УДАЛЯЕМ ВСЕ ТЕСТОВЫЕ ТОВАРЫ ПОСЛЕ КАЖДОГО ТЕСТА
    // ================================================================
    @AfterEach
    void cleanupTestProducts() {
        System.out.println("Начинаем очистку тестовых товаров...");
        Configuration.timeout = STANDARD_TIMEOUT;

        try {
            Selenide.open("/admin");
            loginAsAdmin();
            sleep(SHORT_PAUSE);

            int maxIterations = 10;
            int deletedCount = 0;

            for (int i = 0; i < maxIterations; i++) {
                ElementsCollection allRows = Selenide.$$("#tbody tr");
                SelenideElement targetRow = null;

                // Ищем строку с нашим тестовым товаром
                for (SelenideElement row : allRows) {
                    try {
                        String name = row.$("input[type='text']").should(exist).getValue();
                        if (name != null && name.startsWith(TEST_PREFIX)) {
                            targetRow = row;
                            break;
                        }
                    } catch (Exception e) {
                        continue;
                    }
                }

                if (targetRow == null) {
                    break; // Товаров не найдено, выходим из цикла
                }

                try {
                    String productName = targetRow.$("input[type='text']").getValue();
                    System.out.println("🗑️ Удаляю: " + productName);

                    // Нажимаем кнопку удаления
                    targetRow.$("button", 1).click();
                    sleep(SHORT_PAUSE);

                   confirmDeleteIfAppears();

                    targetRow.shouldNot(exist, Duration.ofSeconds(5));

                    System.out.println("Удален: " + productName);
                    deletedCount++;
                    sleep(SHORT_PAUSE); // Пауза между удалением разных строк

                } catch (Exception e) {
                    System.out.println("Ошибка при удалении товара: " + e.getMessage());
                    break;
                }
            }

            if (deletedCount > 0) {
                System.out.println("Всего удалено тестовых товаров: " + deletedCount);
            } else {
                System.out.println("ℹТестовых товаров для удаления не найдено");
            }

        } catch (Exception e) {
            System.out.println("Критическая ошибка при очистке: " + e.getMessage());
            // Не бросаем исключение, чтобы не заваливать весь тест из-за проблемы с очисткой,
            // но логируем.
        }
    }

    /**
     * Подтверждает удаление, если появилось модальное окно или JS Alert.
     * Selenide умеет обрабатывать JS Alerts автоматически, но если это DOM-модалка — кликаем.
     */
    private void confirmDeleteIfAppears() {
        // Селектор для кнопки подтверждения в модалке
        String confirmSelectors = "button.confirm, #confirm-btn, .modal button.primary, " +
                "[role='dialog'] button:contains('Подтвердить'), " +
                "[role='dialog'] button:contains('Удалить'), " +
                "[role='dialog'] button:contains('OK'), " +
                "[role='dialog'] button:contains('Да'), " +
                "button:contains('Delete')";

        try {
            SelenideElement confirmBtn = Selenide.$(confirmSelectors);
            confirmBtn.should(appear, Duration.ofSeconds(2));
            System.out.println("Найдена модалка подтверждения, кликаем...");
            confirmBtn.click();
            sleep(SHORT_PAUSE); // Ждем закрытия модалки

        } catch (Exception e) {
            System.out.println("Модального окна подтверждения не появилось");

        }
    }
}