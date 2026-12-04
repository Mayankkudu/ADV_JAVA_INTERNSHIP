import java.math.BigDecimal;
import java.math.RoundingMode;

public final class Money {
    public static final BigDecimal ZERO = new BigDecimal("0.00");
    public static final BigDecimal MAX = new BigDecimal("9999999999.99");
    private Money() { }
    public static BigDecimal validate(BigDecimal value, boolean allowZero) {
        if (value == null || value.signum() < 0 || (!allowZero && value.signum() == 0)
                || value.compareTo(MAX) > 0 || value.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException("Enter a " + (allowZero ? "non-negative" : "positive")
                + " amount up to 9999999999.99 with at most two decimal places.");
        }
        return value.setScale(2, RoundingMode.UNNECESSARY);
    }
    public static BigDecimal parse(String text, boolean allowZero) {
        if (!text.matches("[0-9]{1,10}(\\.[0-9]{1,2})?"))
            throw new IllegalArgumentException("Enter a decimal amount, e.g. 500.00.");
        return validate(new BigDecimal(text), allowZero);
    }
}
