package pages;

import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;
import static io.qameta.allure.Allure.step;

public enum BankNotification {
    DEPOSIT_SUCCESSFUL("Успешно, Баланс пополнен"),
    TRANSFER_SUCCESSFUL("Успешно, Перевод выполнен"),
    INVALID_INPUT("Ошибка, Проверьте введённые данные"),
    BAD_REQUEST(400),
    FORBIDDEN(403);

    private final By locator;

    BankNotification(String text) {
        locator = AppiumBy.accessibilityId(text);
    }

    BankNotification(int status) {
        // The APK displays a serialized Axios error with variable request details.
        locator = By.xpath("//*[starts-with(@content-desc,'Ошибка, ') and "
                + "contains(@content-desc,'status code " + status + "')]");
    }

    public void checkVisible() {
        step("Check notification: " + name(), () -> {
            $(locator).shouldBe(visible);
        });
    }
}
