package tests.iteration2;

import api.models.Account;
import api.steps.UserSteps;
import generators.RandomData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import pages.BankNotification;
import pages.DepositPage;
import pages.LoginPage;
import tests.BaseUiTest;

import java.math.BigDecimal;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertAll;
import static pages.BankNotification.BAD_REQUEST;
import static pages.BankNotification.DEPOSIT_SUCCESSFUL;
import static pages.BankNotification.FORBIDDEN;
import static pages.BankNotification.INVALID_INPUT;
import static tests.AccountLimits.MAX_DEPOSIT;
import static tests.AccountLimits.MIN_AMOUNT;

public class DepositTest extends BaseUiTest {
    private UserSteps customer;
    private Account account;
    private DepositPage deposit;

    @BeforeEach
    void prepareAccount() {
        customer = createCustomer();
        account = customer.createAccount();
        deposit = new LoginPage().loginAsCustomer(customer.user()).openDeposit();
    }

    static Stream<BigDecimal> validAmounts() {
        return Stream.of(MIN_AMOUNT, RandomData.amount(MIN_AMOUNT, MAX_DEPOSIT),
                MAX_DEPOSIT.subtract(MIN_AMOUNT), MAX_DEPOSIT);
    }

    @ParameterizedTest(name = "Пополнение на {0}")
    @MethodSource("validAmounts")
    void userCanDepositMoney(BigDecimal amount) {
        deposit.enterAccount(account)
                .enterAmount(amount)
                .submit()
                .checkNotification(DEPOSIT_SUCCESSFUL)
                .checkLoaded();

        customer.checkBalance(account, amount);
    }

    @Test
    @DisplayName("Депозит выше лимита на одну копейку отклоняется")
    @EnabledIfEnvironmentVariable(named = "RUN_KNOWN_BUGS", matches = "true",
            disabledReason = "NBank принимает депозит 5000.01 при лимите 5000.00")
    void userCannotExceedDepositLimit() {
        deposit.enterAccount(account).enterAmount(MAX_DEPOSIT.add(MIN_AMOUNT));
        checkRejected(BAD_REQUEST);
    }

    @Test
    @DisplayName("Отрицательная сумма депозита отклоняется")
    void userCannotDepositNegativeAmount() {
        deposit.enterAccount(account).enterAmount(MIN_AMOUNT.negate());
        checkRejected(BAD_REQUEST);
    }

    @Test
    @DisplayName("Нулевая сумма депозита отклоняется")
    void userCannotDepositZero() {
        deposit.enterAccount(account).enterAmount(BigDecimal.ZERO);
        checkRejected(INVALID_INPUT);
    }

    @Test
    @DisplayName("Нельзя пополнить счёт без суммы")
    void userCannotDepositWithoutAmount() {
        deposit.enterAccount(account);
        checkRejected(INVALID_INPUT);
    }

    @Test
    @DisplayName("Нельзя пополнить счёт без ID")
    void userCannotDepositWithoutAccountId() {
        deposit.enterAccountNumber(account.accountNumber()).enterAmount(MIN_AMOUNT);
        checkRejected(INVALID_INPUT);
    }

    @Test
    @DisplayName("Нельзя пополнить счёт без номера")
    void userCannotDepositWithoutAccountNumber() {
        deposit.enterAccountId(account.id()).enterAmount(MIN_AMOUNT);
        checkRejected(INVALID_INPUT);
    }

    @Test
    @DisplayName("Нельзя пополнить несуществующий счёт")
    void userCannotDepositToNonexistentAccount() {
        deposit.enterAccount(new Account(999_999_999, "ACC999999999")).enterAmount(MIN_AMOUNT);
        checkRejected(FORBIDDEN);
    }

    @Test
    @DisplayName("Нельзя пополнить чужой счёт")
    void userCannotDepositToAnotherUsersAccount() {
        UserSteps owner = createCustomer();
        Account other = owner.createAccount();
        deposit.enterAccount(other).enterAmount(MIN_AMOUNT);
        assertAll(
                () -> checkRejected(FORBIDDEN),
                () -> owner.checkBalance(other, BigDecimal.ZERO)
        );
    }

    private void checkRejected(BankNotification error) {
        assertAll(
                () -> deposit.submitExpectingError(error),
                () -> customer.checkBalance(account, BigDecimal.ZERO)
        );
    }
}
