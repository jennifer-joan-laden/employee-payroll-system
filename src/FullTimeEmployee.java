/** Employee with a fixed monthly salary. */
public class FullTimeEmployee extends Employee {
    private double monthlySalary;

    public FullTimeEmployee(String id, String name, double monthlySalary) {
        super(id, name);
        setMonthlySalary(monthlySalary);
    }

    public double getMonthlySalary() {
        return monthlySalary;
    }

    public void setMonthlySalary(double monthlySalary) {
        this.monthlySalary = requireNonNegative(monthlySalary, "Monthly salary");
    }

    @Override
    public double calculateGrossPay() {
        return monthlySalary;
    }

    @Override
    public String getType() {
        return "Full-Time";
    }
}
