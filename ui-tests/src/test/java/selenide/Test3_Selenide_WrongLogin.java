package selenide;

import base.SelenideBaseTest;
import org.junit.jupiter.api.Test;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.*;

public class Test3_Selenide_WrongLogin extends SelenideBaseTest {

    @Test
    public void testWrongLogin() {
        // 1. Открываем страницу логина
        System.out.println("Открываем страницу логина...");
        open("/admin/login");
        sleep(1000); // Пауза 1 секунда после открытия

        // 2. Вводим неверные данные
        System.out.println("Вводим неверные данные...");
        $("#username").setValue("wrong_user");
        sleep(500); // Пауза 0.5 секунды после ввода логина
        $("#password").setValue("wrong_password");
        sleep(500); // Пауза 0.5 секунды после ввода пароля

        // 3. Кликаем по кнопке "Sign in"
        System.out.println("Кликаем по кнопке 'Sign in'...");
        $("button[type='submit']").click();
        sleep(1500); // Пауза 1.5 секунды, чтобы увидеть, как обрабатывается запрос

        // 4. Ждем, пока появится красная плашка с ошибкой
        System.out.println("Ждём появления ошибки...");
        $(".alert-danger").shouldBe(visible);
        sleep(1000); // Пауза 1 секунда, чтобы увидеть ошибку

        // 5. Проверяем текст ошибки
        System.out.println("Проверяем текст ошибки...");
        $(".alert-danger").shouldHave(text("Неверные учетные данные"));
        sleep(1000); // Пауза 1 секунда, чтобы увидеть результат проверки

        // 6. Проверяем, что мы НЕ вошли (форма логина всё ещё на месте)
        System.out.println("Проверяем, что мы остались на странице входа...");
        $("#username").shouldBe(visible);
        sleep(1000); // Пауза 1 секунда, чтобы увидеть, что форма всё ещё видна

        System.out.println("Тест пройден: Ошибка отображена, пользователь остался на странице входа.");

        // Финальная пауза 2 секунды, чтобы увидеть результат перед закрытием
        sleep(2000);
    }
}