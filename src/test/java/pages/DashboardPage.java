package pages;

import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;
import static io.qameta.allure.Allure.step;

public class DashboardPage extends BasePage {
    private static final By DEPOSIT = By.xpath("//android.widget.TextView[@text='Deposit Money']");
    private static final By TRANSFER = By.xpath("//android.widget.TextView[@text='Make a Transfer']");

    public DashboardPage checkNotification(BankNotification notification) {
        String text = "Успешно, " + notification.message();
        step("Check notification: " + text, () -> {
            $(AppiumBy.accessibilityId(text)).shouldBe(visible);
        });
        return this;
    }

    public DashboardPage checkLoaded() {
        step("Check the customer dashboard", () -> {
            $(DEPOSIT).shouldBe(visible);
            $(TRANSFER).shouldBe(visible);
        });
        return this;
    }

    public DepositPage openDeposit() {
        step("Open Deposit Money", () -> tap(DEPOSIT));
        return new DepositPage();
    }

    public TransferPage openTransfer() {
        step("Open Make a Transfer", () -> tap(TRANSFER));
        return new TransferPage();
    }
}
