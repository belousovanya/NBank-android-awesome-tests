package tests;

import java.math.BigDecimal;

public final class AccountLimits {
    public static final BigDecimal MIN_AMOUNT = new BigDecimal("0.01");
    public static final BigDecimal MAX_DEPOSIT = new BigDecimal("5000.00");

    private AccountLimits() {
    }
}
