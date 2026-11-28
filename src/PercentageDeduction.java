/** Deduction that is a percentage of the gross pay, e.g. 0.05 for 5%. */
public class PercentageDeduction implements Deduction {
    private final String name;
    private final double rate;

    public PercentageDeduction(String name, double rate) {
        if (rate < 0 || rate > 1) {
            throw new IllegalArgumentException("Rate must be from 0 to 1.");
        }
        this.name = name;
        this.rate = rate;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public double compute(double grossPay) {
        return grossPay * rate;
    }
}