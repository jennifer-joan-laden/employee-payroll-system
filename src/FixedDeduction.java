/** Deduction with the same amount regardless of gross pay. */
public class FixedDeduction implements Deduction {
    private final String name;
    private final double amount;

    public FixedDeduction(String name, double amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Amount must be zero or higher.");
        }
        this.name = name;
        this.amount = amount;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public double compute(double grossPay) {
        return amount;
    }
}