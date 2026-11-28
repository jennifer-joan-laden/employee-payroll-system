import java.util.ArrayList;
import java.util.List;

/** Pay summary of one employee. */
public class Payslip {
    private final Employee employee;
    private final double grossPay;
    private final List<Deduction> deductions;

    public Payslip(Employee employee, List<Deduction> deductions) {
        this.employee = employee;
        this.grossPay = employee.calculateGrossPay();
        this.deductions = new ArrayList<>(deductions);
    }

    public Employee getEmployee() {
        return employee;
    }

    public double getGrossPay() {
        return grossPay;
    }

    public double getTotalDeductions() {
        double total = 0;
        for (Deduction deduction : deductions) {
            total += deduction.compute(grossPay);
        }
        return total;
    }

    public double getNetPay() {
        return grossPay - getTotalDeductions();
    }

    @Override
    public String toString() {
        StringBuilder text = new StringBuilder();
        text.append("============= PAYSLIP =============\n");
        text.append("ID   : ").append(employee.getId()).append('\n');
        text.append("Name : ").append(employee.getName()).append('\n');
        text.append("Type : ").append(employee.getType()).append('\n');
        text.append("-----------------------------------\n");
        text.append(line("Gross Pay", grossPay));
        for (Deduction deduction : deductions) {
            text.append(line("Less: " + deduction.getName(), deduction.compute(grossPay)));
        }
        text.append("-----------------------------------\n");
        text.append(line("Total Deductions", getTotalDeductions()));
        text.append(line("NET PAY", getNetPay()));
        text.append("===================================");
        return text.toString();
    }

    private static String line(String label, double amount) {
        return String.format("%-22s %12.2f%n", label, amount);
    }
}