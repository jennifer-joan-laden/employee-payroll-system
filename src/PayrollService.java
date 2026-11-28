import java.util.ArrayList;
import java.util.List;

/** Applies deductions and creates payslips. Rates are samples for this project only. */
public class PayrollService {

    /** Returns the deductions that apply to the employee's type. */
    private List<Deduction> getDeductionsFor(Employee employee) {
        List<Deduction> deductions = new ArrayList<>();
        deductions.add(new PercentageDeduction("Tax", 0.10));
        // Contract employees pay tax only.
        if (!(employee instanceof ContractEmployee)) {
            deductions.add(new PercentageDeduction("SSS", 0.05));
            deductions.add(new PercentageDeduction("PhilHealth", 0.025));
            deductions.add(new FixedDeduction("Pag-IBIG", 200));
        }
        return deductions;
    }

    public Payslip generatePayslip(Employee employee) throws PayrollException {
        if (employee == null) {
            throw new PayrollException("Employee not found.");
        }
        if (employee.calculateGrossPay() <= 0) {
            throw new PayrollException("No payslip: " + employee.getName() + " has no gross pay.");
        }
        Payslip payslip = new Payslip(employee, getDeductionsFor(employee));
        if (payslip.getNetPay() < 0) {
            throw new PayrollException("Deductions are higher than the gross pay of "
                    + employee.getName() + ".");
        }
        return payslip;
    }
}