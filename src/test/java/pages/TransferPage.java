package pages;

import api.models.Account;
import org.openqa.selenium.By;

import java.math.BigDecimal;

import static com.codeborne.selenide.Condition.attribute;
import static com.codeborne.selenide.Condition.disabled;
import static com.codeborne.selenide.Condition.visible;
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
        return enterRecipientName(name).enterReceiverId(account.id());
    }

    public TransferPage enterRecipientName(String name) {
        step("Enter recipient name " + name, () -> enterText(RECIPIENT_NAME, name));
        return this;
    }

    public TransferPage enterReceiverId(int id) {
        step("Enter receiver account ID " + id, () -> enterText(RECEIVER_ID, String.valueOf(id)));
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

    public void checkConfirmationRequired() {
        step("Check that an unconfirmed transfer cannot be sent", () -> {
            $(CONFIRM).shouldBe(visible).shouldHave(attribute("checked", "false"));
            $(SEND).shouldBe(visible, disabled);
        });
    }

    public DashboardPage submit() {
        tapSend();
        return new DashboardPage();
    }

    public void submitExpectingError(BankNotification error) {
        tapSend();
        error.checkVisible();
        $(SEND).shouldBe(visible);
    }

    private void tapSend() {
        step("Send transfer", () -> tap(SEND));
    }
}
