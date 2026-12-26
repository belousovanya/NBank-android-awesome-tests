package pages;

import api.models.Account;
import org.openqa.selenium.By;

import java.math.BigDecimal;

import static com.codeborne.selenide.Condition.attribute;
import static com.codeborne.selenide.Selenide.$;
import static io.qameta.allure.Allure.step;

public class TransferPage extends BasePage {
    private static final By ACCOUNT_PICKER = By.className("android.widget.Spinner");
    private static final By RECIPIENT_NAME = input("Recipient Name");
    private static final By RECEIVER_ID = input("Receiver Account ID");
    private static final By AMOUNT = input("Amount");
    private static final By CONFIRM = By.className("android.widget.Switch");
    private static final By SEND = By.xpath("//android.widget.Button[contains(@content-desc,'SEND TRANSFER')]");

    public TransferPage selectSender(Account account) {
        step("Select sender account " + account.accountNumber(), () -> {
            tap(ACCOUNT_PICKER);
            String label = "%s (ID: %d)".formatted(account.accountNumber(), account.id());
            tap(By.xpath("//android.widget.CheckedTextView[@text='" + label + "']"));
        });
        return this;
    }

    public TransferPage enterRecipient(String name, Account account) {
        step("Enter recipient and account " + account.accountNumber(), () -> {
            enterText(RECIPIENT_NAME, name);
            enterText(RECEIVER_ID, String.valueOf(account.id()));
        });
        return this;
    }

    public TransferPage enterAmount(BigDecimal amount) {
        step("Enter transfer amount " + amount, () -> enterText(AMOUNT, amount.toPlainString()));
        return this;
    }

    public TransferPage confirmDetails() {
        step("Confirm transfer details", () -> {
            tap(CONFIRM);
            $(CONFIRM).shouldHave(attribute("checked", "true"));
        });
        return this;
    }

    public DashboardPage submit() {
        step("Send transfer", () -> tap(SEND));
        return new DashboardPage();
    }
}
