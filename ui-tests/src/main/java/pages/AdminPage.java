package pages;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import org.openqa.selenium.StaleElementReferenceException;

import java.time.Duration;

import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;
import static com.codeborne.selenide.Selenide.open;
import static com.codeborne.selenide.Selenide.sleep;

public class AdminPage {

    SelenideElement addButton = $("#add-btn").as("Кнопка 'Создать'");
    SelenideElement nameInput = $("#n-name").as("Поле 'Название товара'");
    SelenideElement priceInput = $("#n-price").as("Поле 'Цена товара'");

    ElementsCollection productRows = $$("#tbody tr").as("Строки таблицы товаров");
    ElementsCollection nameInputs =
            $$("#tbody tr input[type='text']").as("Поля названий товаров");
    SelenideElement toast = $("#toast-container .toast").as("Уведомление");

    public AdminPage openAdminPage() {
        open("/admin");
        return this;
    }

    public AdminPage addProduct(String name, String price) {
        nameInput.setValue(name);
        priceInput.setValue(price);
        addButton.click();
        return this;
    }

    public AdminPage editProduct(String oldName, String newName) {
        SelenideElement row = findRowByName(oldName);
        row.$("input[type='text']").setValue(newName);
        row.$("button[data-action='update']").click();
        return this;
    }

    private SelenideElement findRowByName(String name) {
        return findRow(input -> input.getValue() != null && input.getValue().equals(name),
                "В таблице нет товара с именем: " + name);
    }

    private SelenideElement findRowByPrefix(String prefix) {
        return findRow(input -> input.getValue() != null && input.getValue().startsWith(prefix),
                null);
    }

    private SelenideElement findRow(java.util.function.Predicate<SelenideElement> matcher,
                                    String failMessage) {
        for (int attempt = 0; attempt < 10; attempt++) {
            try {
                for (SelenideElement row : productRows) {
                    SelenideElement input = row.$("input[type='text']");
                    if (matcher.test(input)) {
                        return row;
                    }
                }
            } catch (StaleElementReferenceException ignored) {

            }
            sleep(200);
        }
        if (failMessage != null) {
            throw new AssertionError(failMessage);
        }
        return null;
    }

    public int productsCount() {
        return productRows.size();
    }

    public void deleteProductsByPrefix(String prefix) {
        int safety = 20;
        while (safety-- > 0) {
            SelenideElement row = findRowByPrefix(prefix);
            if (row == null) {
                break;
            }
            row.$("button[data-action='delete']").click();
            confirmDeletionIfAppears();
        }
    }

    private void confirmDeletionIfAppears() {
        try {
            $("button.confirm").shouldBe(visible, Duration.ofSeconds(2)).click();
        } catch (Throwable ignored) {

        }
    }

    // ---------- Точка входа в проверки ----------

    public AdminPageAssert check() {
        return new AdminPageAssert(this);
    }

}
