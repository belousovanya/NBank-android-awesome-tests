package tests;

import helpers.TestCustomer;
import models.Account;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pages.LoginPage;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class BankTests extends BaseTest {
    @Test
    public void loginFormIsDisplayedWithMaskedPasswordField() {
        new LoginPage().checkLoginForm();
    }

    @Test
    public void userCanLogin() {
        new LoginPage()
                .enterUsername(ADMIN.username())
                .enterPassword(ADMIN.password())
                .clickLoginButton()
                .checkAdminPanelLoaded();
    }

    @Test
    @DisplayName("Пользователь пополняет свой счёт")
    public void userCanDepositMoney() {
        try (TestCustomer customer = TestCustomer.create()) {
            Account account = customer.createAccount();
            BigDecimal amount = new BigDecimal("125.50");

            new LoginPage().loginAsCustomer(customer.user())
                    .openDeposit()
                    .enterAccount(account)
                    .enterAmount(amount)
                    .submit()
                    .checkLoaded();

            assertBalance(customer, account, amount);
        }
    }

    @Test
    @DisplayName("Пользователь переводит деньги на счёт другого пользователя")
    public void userCanTransferMoney() {
        try (TestCustomer sender = TestCustomer.create();
             TestCustomer recipient = TestCustomer.create()) {
            Account source = sender.createAccount();
            Account destination = recipient.createAccount();
            BigDecimal initialBalance = new BigDecimal("150.00");
            BigDecimal amount = new BigDecimal("35.25");
            String recipientName = "Jane Smith";
            recipient.changeName(recipientName);
            sender.fundAccount(source, initialBalance);
            assertBalance(sender, source, initialBalance);

            new LoginPage().loginAsCustomer(sender.user())
                    .openTransfer()
                    .selectSender(source)
                    .enterRecipient(recipientName, destination)
                    .enterAmount(amount)
                    .confirmDetails()
                    .submit()
                    .checkLoaded();

            assertAll(
                    () -> assertBalance(sender, source, initialBalance.subtract(amount)),
                    () -> assertBalance(recipient, destination, amount)
            );
        }
    }

    private void assertBalance(TestCustomer customer, Account account, BigDecimal expected) {
        assertEquals(expected, customer.balance(account).setScale(2), "Balance of " + account.accountNumber());
    }
}
