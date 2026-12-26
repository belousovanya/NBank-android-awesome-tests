package tests.iteration2;

import api.models.Account;
import api.steps.UserSteps;
import generators.RandomData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pages.LoginPage;
import tests.BaseUiTest;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertAll;
import static pages.BankNotification.TRANSFER_SUCCESSFUL;
import static tests.AccountLimits.MAX_DEPOSIT;
import static tests.AccountLimits.MIN_AMOUNT;

public class TransferMoneyTest extends BaseUiTest {
    private UserSteps sender;
    private UserSteps recipient;
    private Account source;
    private Account destination;
    private String recipientName;
    private BigDecimal initialBalance;

    @BeforeEach
    void prepareAccounts() {
        sender = createCustomer();
        source = sender.createAccount();
        initialBalance = RandomData.amount(MIN_AMOUNT, MAX_DEPOSIT);
        sender.deposit(source, initialBalance);
        sender.checkBalance(source, initialBalance);

        recipient = createCustomer();
        destination = recipient.createAccount();
        recipientName = RandomData.name();
        recipient.changeName(recipientName);
        recipient.checkProfileName(recipientName);
    }

    @Test
    @DisplayName("Пользователь переводит деньги на счёт другого пользователя")
    void userCanTransferMoney() {
        BigDecimal amount = RandomData.amount(MIN_AMOUNT, initialBalance);

        new LoginPage().loginAsCustomer(sender.user())
                .openTransfer()
                .selectSender(source)
                .enterRecipient(recipientName, destination)
                .enterAmount(amount)
                .confirmDetails()
                .submit()
                .checkNotification(TRANSFER_SUCCESSFUL)
                .checkLoaded();

        assertAll(
                () -> sender.checkBalance(source, initialBalance.subtract(amount)),
                () -> recipient.checkBalance(destination, amount)
        );
    }
}
