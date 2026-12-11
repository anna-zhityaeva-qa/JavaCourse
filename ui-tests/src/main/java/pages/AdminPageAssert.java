package pages;

import org.assertj.core.api.AbstractAssert;

import static com.codeborne.selenide.CollectionCondition.sizeGreaterThanOrEqual;
import static com.codeborne.selenide.Condition.exist;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.value;
import static com.codeborne.selenide.Condition.visible;

public class AdminPageAssert extends AbstractAssert<AdminPageAssert, AdminPage> {

    public AdminPageAssert(AdminPage actual) {
        super(actual, AdminPageAssert.class);
    }

    public AdminPageAssert addButtonIsVisible() {
        actual.addButton.shouldBe(visible);
        return this;
    }

    public AdminPageAssert nameInputIsVisible() {
        actual.nameInput.shouldBe(visible);
        return this;
    }

    public AdminPageAssert priceInputIsVisible() {
        actual.priceInput.shouldBe(visible);
        return this;
    }

    public AdminPageAssert productTableIsVisible() {
        actual.productRows.first().shouldBe(visible);
        return this;
    }

    public AdminPageAssert productsCountIncreasedTo(int expected) {
        actual.productRows.shouldHave(sizeGreaterThanOrEqual(expected));
        return this;
    }

    public AdminPageAssert productPresentInTable(String name) {
        actual.nameInputs.findBy(value(name)).should(exist);
        return this;
    }

    public AdminPageAssert addedToastHasText(String expected) {
        actual.toast.shouldBe(visible).shouldHave(text(expected));
        return this;
    }

    public AdminPage page() {
        return actual;
    }
}
