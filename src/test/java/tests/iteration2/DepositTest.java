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

import static pages.BankNotification.DEPOSIT_SUCCESSFUL;
import static tests.AccountLimits.MAX_DEPOSIT;
import static tests.AccountLimits.MIN_AMOUNT;

public class DepositTest extends BaseUiTest {
    private UserSteps customer;
    private Account account;

    @BeforeEach
    void prepareAccount() {
        customer = createCustomer();
        account = customer.createAccount();
    }

    @Test
    @DisplayName("Пользователь пополняет свой счёт")
    void userCanDepositMoney() {
        BigDecimal amount = RandomData.amount(MIN_AMOUNT, MAX_DEPOSIT);

        new LoginPage().loginAsCustomer(customer.user())
                .openDeposit()
                .enterAccount(account)
                .enterAmount(amount)
                .submit()
                .checkNotification(DEPOSIT_SUCCESSFUL)
                .checkLoaded();

        customer.checkBalance(account, amount);
    }
}
