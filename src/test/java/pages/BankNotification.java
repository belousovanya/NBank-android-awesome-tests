package pages;

public enum BankNotification {
    DEPOSIT_SUCCESSFUL("Баланс пополнен"),
    TRANSFER_SUCCESSFUL("Перевод выполнен");

    private final String message;

    BankNotification(String message) {
        this.message = message;
    }

    public String message() {
        return message;
    }
}
