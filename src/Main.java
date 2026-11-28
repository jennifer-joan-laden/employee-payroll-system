import java.io.IOException;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

/** Console menu of the Employee Payroll System. */
public class Main {
    private static final Scanner input = new Scanner(System.in);
    private static final EmployeeManager manager = new EmployeeManager();
    private static final PayrollService payroll = new PayrollService();
    private static final FileHandler files = new FileHandler("employees.csv");

    public static void main(String[] args) {
        try {
            loadData();
            runMenu();
        } catch (NoSuchElementException e) {
            System.out.println("\nInput closed. Exiting.");
        }
    }

    private static void runMenu() {
        while (true) {
            System.out.println("\n===== EMPLOYEE PAYROLL SYSTEM =====");
            System.out.println("1 - Add Employee");
            System.out.println("2 - View All Employees");
            System.out.println("3 - Search Employee");
            System.out.println("4 - Sort Employees");
            System.out.println("5 - Update Employee");
            System.out.println("6 - Delete Employee");
            System.out.println("7 - Generate Payslip");
            System.out.println("8 - Payroll Summary Report");
            System.out.println("0 - Exit");
            switch (readChoice(0, 8)) {
                case 1: addEmployee(); break;
                case 2: show(manager.getAll()); break;
                case 3: searchEmployee(); break;
                case 4: sortEmployees(); break;
                case 5: updateEmployee(); break;
                case 6: deleteEmployee(); break;
                case 7: generatePayslip(); break;
                case 8: showSummary(); break;
                default:
                    System.out.println("Goodbye!");
                    return;
            }
        }
    }

    private static void addEmployee() {
        String id = readText("Employee ID: ");
        if (manager.findById(id) != null) {
            System.out.println("That ID is already used.");
            return;
        }
        String name = readText("Name: ");
        System.out.println("Type: 1 - Full-Time, 2 - Part-Time, 3 - Contract");
        manager.add(createEmployee(readChoice(1, 3), id, name));
        System.out.println("Employee added.");
        saveData();
    }

    /** Asks for the pay details of the chosen type. */
    private static Employee createEmployee(int type, String id, String name) {
        if (type == 1) {
            return new FullTimeEmployee(id, name, readAmount("Monthly salary: "));
        }
        if (type == 2) {
            double rate = readAmount("Hourly rate: ");
            return new PartTimeEmployee(id, name, rate, readAmount("Hours worked: "));
        }
        double rate = readAmount("Rate per project: ");
        return new ContractEmployee(id, name, rate, readCount("Projects completed: "));
    }

    private static void searchEmployee() {
        System.out.println("Search by: 1 - ID, 2 - Name");
        if (readChoice(1, 2) == 1) {
            Employee found = manager.findById(readText("Employee ID: "));
            System.out.println(found == null ? "Employee not found." : found);
        } else {
            show(manager.searchByName(readText("Name or part of name: ")));
        }
    }

    private static void sortEmployees() {
        System.out.println("Sort by: 1 - Name (A-Z), 2 - Gross Pay (highest first)");
        show(readChoice(1, 2) == 1 ? manager.sortedByName() : manager.sortedByGrossPay());
    }

    private static void updateEmployee() {
        Employee old = manager.findById(readText("Employee ID: "));
        if (old == null) {
            System.out.println("Employee not found.");
            return;
        }
        System.out.println(old);
        String name = readText("New name: ");
        System.out.println("New type: 1 - Full-Time, 2 - Part-Time, 3 - Contract");
        Employee updated = createEmployee(readChoice(1, 3), old.getId(), name);
        manager.remove(old.getId());
        manager.add(updated);
        System.out.println("Employee updated.");
        saveData();
    }

    private static void deleteEmployee() {
        String id = readText("Employee ID: ");
        Employee employee = manager.findById(id);
        if (employee == null) {
            System.out.println("Employee not found.");
            return;
        }
        System.out.println(employee);
        if (readText("Delete this employee? (y/n): ").equalsIgnoreCase("y")) {
            manager.remove(id);
            System.out.println("Employee deleted.");
            saveData();
        } else {
            System.out.println("Cancelled.");
        }
    }

    private static void generatePayslip() {
        try {
            Employee employee = manager.findById(readText("Employee ID: "));
            System.out.println(payroll.generatePayslip(employee));
        } catch (PayrollException e) {
            System.out.println(e.getMessage());
        }
    }

    private static void showSummary() {
        double gross = 0;
        double deductions = 0;
        double net = 0;
        int count = 0;
        for (Employee employee : manager.getAll()) {
            try {
                Payslip payslip = payroll.generatePayslip(employee);
                gross += payslip.getGrossPay();
                deductions += payslip.getTotalDeductions();
                net += payslip.getNetPay();
                count++;
            } catch (PayrollException e) {
                System.out.println("Skipped: " + e.getMessage());
            }
        }
        System.out.println("\n===== PAYROLL SUMMARY =====");
        System.out.println("Employees paid   : " + count);
        System.out.printf("Total gross pay  : %.2f%n", gross);
        System.out.printf("Total deductions : %.2f%n", deductions);
        System.out.printf("Total net pay    : %.2f%n", net);
    }

    private static void show(List<Employee> employees) {
        if (employees.isEmpty()) {
            System.out.println("No employees found.");
        }
        for (Employee employee : employees) {
            System.out.println(employee);
        }
    }

    private static void loadData() {
        try {
            int skipped = files.load(manager);
            if (skipped > 0) {
                System.out.println(skipped + " invalid line(s) skipped. Backup: employees.csv.bak");
            }
        } catch (IOException e) {
            System.out.println("Could not load saved data. Fix employees.csv, then run again.");
            throw new IllegalStateException(e);
        }
    }

    private static void saveData() {
        try {
            files.save(manager.getAll());
        } catch (IOException e) {
            System.out.println("Warning: data was not saved. " + e.getMessage());
        }
    }

    /** Repeats until the user types text without commas. */
    private static String readText(String prompt) {
        while (true) {
            System.out.print(prompt);
            String text = input.nextLine().trim();
            if (!text.isEmpty() && !text.contains(",")) {
                return text;
            }
            System.out.println("Required. Commas are not allowed.");
        }
    }

    private static int readChoice(int min, int max) {
        while (true) {
            System.out.print("Choice: ");
            try {
                int choice = Integer.parseInt(input.nextLine().trim());
                if (choice >= min && choice <= max) {
                    return choice;
                }
            } catch (NumberFormatException e) {
                // Falls through to the message below.
            }
            System.out.println("Enter a number from " + min + " to " + max + ".");
        }
    }

    private static double readAmount(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                double value = Double.parseDouble(input.nextLine().trim());
                if (Double.isFinite(value) && value >= 0) {
                    return value;
                }
            } catch (NumberFormatException e) {
                // Falls through to the message below.
            }
            System.out.println("Enter a number, zero or higher (no commas).");
        }
    }

    private static int readCount(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                int value = Integer.parseInt(input.nextLine().trim());
                if (value >= 0) {
                    return value;
                }
            } catch (NumberFormatException e) {
                // Falls through to the message below.
            }
            System.out.println("Enter a whole number, zero or higher.");
        }
    }
}
