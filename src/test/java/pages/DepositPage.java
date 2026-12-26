package pages;

import io.appium.java_client.AppiumBy;
import api.models.Account;
import org.openqa.selenium.By;

import java.math.BigDecimal;

import static io.qameta.allure.Allure.step;

public class DepositPage extends BasePage {
    private static final By ACCOUNT_ID = input("Account ID");
    private static final By ACCOUNT_NUMBER = input("Account Number");
    private static final By AMOUNT = input("Amount");
    private static final By DEPOSIT = AppiumBy.accessibilityId("DEPOSIT");

    public DepositPage enterAccount(Account account) {
        step("Enter account " + account.accountNumber(), () -> {
            enterText(ACCOUNT_ID, String.valueOf(account.id()));
            enterText(ACCOUNT_NUMBER, account.accountNumber());
        });
        return this;
    }

    public DepositPage enterAmount(BigDecimal amount) {
        step("Enter deposit amount " + amount, () -> enterText(AMOUNT, amount.toPlainString()));
        return this;
    }

    public DashboardPage submit() {
        step("Submit deposit", () -> tap(DEPOSIT));
        return new DashboardPage();
    }
}
