import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Keeps the list of employees and provides search and sort. */
public class EmployeeManager {
    private final List<Employee> employees = new ArrayList<>();

    /** Adds the employee. Returns false if the ID is already used. */
    public boolean add(Employee employee) {
        if (findById(employee.getId()) != null) {
            return false;
        }
        employees.add(employee);
        return true;
    }

    /** Returns the employee with this ID, or null if none. */
    public Employee findById(String id) {
        for (Employee employee : employees) {
            if (employee.getId().equalsIgnoreCase(id)) {
                return employee;
            }
        }
        return null;
    }

    public List<Employee> searchByName(String keyword) {
        List<Employee> matches = new ArrayList<>();
        for (Employee employee : employees) {
            if (employee.getName().toLowerCase().contains(keyword.toLowerCase())) {
                matches.add(employee);
            }
        }
        return matches;
    }

    public boolean remove(String id) {
        Employee employee = findById(id);
        return employee != null && employees.remove(employee);
    }

    public List<Employee> getAll() {
        return new ArrayList<>(employees);
    }

    public List<Employee> sortedByName() {
        List<Employee> sorted = getAll();
        sorted.sort(Comparator.comparing(Employee::getName, String.CASE_INSENSITIVE_ORDER));
        return sorted;
    }

    /** Highest gross pay first. */
    public List<Employee> sortedByGrossPay() {
        List<Employee> sorted = getAll();
        sorted.sort(Comparator.comparingDouble(Employee::calculateGrossPay).reversed());
        return sorted;
    }
}
