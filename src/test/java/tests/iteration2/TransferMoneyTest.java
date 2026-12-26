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
import pages.LoginPage;
import pages.TransferPage;
import tests.BaseUiTest;

import java.math.BigDecimal;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertAll;
import static pages.BankNotification.BAD_REQUEST;
import static pages.BankNotification.INVALID_INPUT;
import static pages.BankNotification.TRANSFER_SUCCESSFUL;
import static tests.AccountLimits.MAX_DEPOSIT;
import static tests.AccountLimits.MAX_TRANSFER;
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

        recipient = createCustomer();
        destination = recipient.createAccount();
        recipientName = RandomData.name();
        recipient.changeName(recipientName);
        recipient.checkProfileName(recipientName);
    }

    @Test
    @DisplayName("Пользователь переводит деньги на счёт другого пользователя")
    void userCanTransferMoney() {
        transferAndCheck(RandomData.amount(MIN_AMOUNT, initialBalance));
    }

    static Stream<BigDecimal> boundaryAmounts() {
        return Stream.of(MIN_AMOUNT, MAX_TRANSFER.subtract(MIN_AMOUNT), MAX_TRANSFER);
    }

    @ParameterizedTest(name = "Перевод всего остатка на границе лимита — {0}")
    @MethodSource("boundaryAmounts")
    void userCanTransferEntireBalance(BigDecimal amount) {
        initialBalance = amount;
        transferAndCheck(amount);
    }

    @Test
    @DisplayName("Перевод выше лимита на одну копейку отклоняется при достаточном балансе")
    @EnabledIfEnvironmentVariable(named = "RUN_KNOWN_BUGS", matches = "true",
            disabledReason = "NBank принимает перевод 10000.01 при лимите 10000.00")
    void userCannotExceedTransferLimit() {
        initialBalance = MAX_TRANSFER.add(MIN_AMOUNT);
        checkRejected(filledTransfer(initialBalance).confirmDetails(), BAD_REQUEST);
    }

    @Test
    @DisplayName("Нельзя перевести на копейку больше доступного остатка")
    void userCannotTransferMoreThanBalance() {
        checkRejected(filledTransfer(initialBalance.add(MIN_AMOUNT)).confirmDetails(), BAD_REQUEST);
    }

    @Test
    @DisplayName("Отрицательная сумма перевода отклоняется")
    void userCannotTransferNegativeAmount() {
        checkRejected(filledTransfer(MIN_AMOUNT.negate()).confirmDetails(), BAD_REQUEST);
    }

    @Test
    @DisplayName("Нулевая сумма перевода отклоняется")
    void userCannotTransferZero() {
        checkRejected(filledTransfer(BigDecimal.ZERO).confirmDetails(), INVALID_INPUT);
    }

    @Test
    @DisplayName("Нельзя отправить перевод без подтверждения")
    void userCannotTransferWithoutConfirmation() {
        TransferPage transfer = filledTransfer(MIN_AMOUNT);
        assertAll(
                transfer::checkConfirmationRequired,
                this::checkBalancesUnchanged
        );
    }

    @Test
    @DisplayName("Нельзя перевести деньги на несуществующий счёт")
    void userCannotTransferToNonexistentAccount() {
        TransferPage transfer = openTransfer().selectSender(source)
                .enterRecipientName(recipientName)
                .enterReceiverId(999_999_999)
                .enterAmount(MIN_AMOUNT)
                .confirmDetails();
        checkRejected(transfer, BAD_REQUEST);
    }

    @Test
    @DisplayName("Нельзя перевести деньги при несовпадении имени получателя")
    @EnabledIfEnvironmentVariable(named = "RUN_KNOWN_BUGS", matches = "true",
            disabledReason = "APK проверяет только наличие имени и отправляет перевод без сверки с профилем")
    void userCannotTransferWithWrongRecipientName() {
        TransferPage transfer = openTransfer().selectSender(source)
                .enterRecipient(RandomData.nameDifferentFrom(recipientName), destination)
                .enterAmount(MIN_AMOUNT)
                .confirmDetails();
        checkRejected(transfer, INVALID_INPUT);
    }

    @Test
    @DisplayName("Нельзя перевести деньги без выбора счёта отправителя")
    void userCannotTransferWithoutSenderAccount() {
        TransferPage transfer = openTransfer()
                .enterRecipient(recipientName, destination)
                .enterAmount(MIN_AMOUNT)
                .confirmDetails();
        checkRejected(transfer, INVALID_INPUT);
    }

    @Test
    @DisplayName("Нельзя перевести деньги без ID счёта получателя")
    void userCannotTransferWithoutReceiverId() {
        TransferPage transfer = openTransfer().selectSender(source)
                .enterRecipientName(recipientName)
                .enterAmount(MIN_AMOUNT)
                .confirmDetails();
        checkRejected(transfer, INVALID_INPUT);
    }

    @Test
    @DisplayName("Нельзя перевести деньги без имени получателя")
    void userCannotTransferWithoutRecipientName() {
        TransferPage transfer = openTransfer().selectSender(source)
                .enterReceiverId(destination.id())
                .enterAmount(MIN_AMOUNT)
                .confirmDetails();
        checkRejected(transfer, INVALID_INPUT);
    }

    @Test
    @DisplayName("Нельзя перевести деньги без суммы")
    void userCannotTransferWithoutAmount() {
        TransferPage transfer = openTransfer().selectSender(source)
                .enterRecipient(recipientName, destination)
                .confirmDetails();
        checkRejected(transfer, INVALID_INPUT);
    }

    private TransferPage openTransfer() {
        // A transfer can exceed the limit of one deposit.
        BigDecimal remaining = initialBalance;
        while (remaining.signum() > 0) {
            BigDecimal chunk = remaining.min(MAX_DEPOSIT);
            sender.deposit(source, chunk);
            remaining = remaining.subtract(chunk);
        }
        sender.checkBalance(source, initialBalance);
        return new LoginPage().loginAsCustomer(sender.user()).openTransfer();
    }

    private TransferPage filledTransfer(BigDecimal amount) {
        return openTransfer().selectSender(source)
                .enterRecipient(recipientName, destination)
                .enterAmount(amount);
    }

    private void transferAndCheck(BigDecimal amount) {
        filledTransfer(amount).confirmDetails()
                .submit()
                .checkNotification(TRANSFER_SUCCESSFUL)
                .checkLoaded();
        assertAll(
                () -> sender.checkBalance(source, initialBalance.subtract(amount)),
                () -> recipient.checkBalance(destination, amount)
        );
    }

    private void checkRejected(TransferPage transfer, BankNotification error) {
        assertAll(
                () -> transfer.submitExpectingError(error),
                this::checkBalancesUnchanged
        );
    }

    private void checkBalancesUnchanged() {
        assertAll(
                () -> sender.checkBalance(source, initialBalance),
                () -> recipient.checkBalance(destination, BigDecimal.ZERO)
        );
    }
}
