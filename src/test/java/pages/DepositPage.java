package pages;

import api.models.Account;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

import java.math.BigDecimal;

import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;
import static io.qameta.allure.Allure.step;

public class DepositPage extends BasePage {
    private static final By ACCOUNT_ID = input("Account ID");
    private static final By ACCOUNT_NUMBER = input("Account Number");
    private static final By AMOUNT = input("Amount");
    private static final By DEPOSIT = AppiumBy.accessibilityId("DEPOSIT");

    public DepositPage enterAccount(Account account) {
        return enterAccountId(account.id()).enterAccountNumber(account.accountNumber());
    }

    public DepositPage enterAccountId(int id) {
        step("Enter account ID " + id, () -> enterText(ACCOUNT_ID, String.valueOf(id)));
        return this;
    }

    public DepositPage enterAccountNumber(String number) {
        step("Enter account number " + number, () -> enterText(ACCOUNT_NUMBER, number));
        return this;
    }

    public DepositPage enterAmount(BigDecimal amount) {
        step("Enter deposit amount " + amount, () -> enterText(AMOUNT, amount.toPlainString()));
        return this;
    }

    public DashboardPage submit() {
        tapDeposit();
        return new DashboardPage();
    }

    public void submitExpectingError(BankNotification error) {
        tapDeposit();
        error.checkVisible();
        $(DEPOSIT).shouldBe(visible);
    }

    private void tapDeposit() {
        step("Submit deposit", () -> tap(DEPOSIT));
    }
}
