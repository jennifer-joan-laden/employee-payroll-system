/** A deduction taken from an employee's gross pay. */
public interface Deduction {
    String getName();

    double compute(double grossPay);
}