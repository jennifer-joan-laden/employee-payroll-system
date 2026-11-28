/**
 * Base class for all employees.
 * Abstract: only its subclasses can be created.
 */
public abstract class Employee {
    private String id;
    private String name;

    public Employee(String id, String name) {
        setId(id);
        setName(name);
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = requireText(id, "Employee ID");
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = requireText(name, "Name");
    }

    /** Pay before deductions. Each employee type computes it differently. */
    public abstract double calculateGrossPay();

    /** Employee type, e.g. "Full-Time". */
    public abstract String getType();

    /** Rejects empty text and returns it without extra spaces. */
    private static String requireText(String value, String field) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(field + " cannot be empty.");
        }
        return value.trim();
    }

    /** Rejects negative or invalid numbers. Shared by the subclasses. */
    protected static double requireNonNegative(double value, String field) {
        if (!Double.isFinite(value) || value < 0) {
            throw new IllegalArgumentException(field + " must be zero or higher.");
        }
        return value;
    }

    @Override
    public String toString() {
        return String.format("%s | %s | %s | Gross Pay: %.2f",
                getId(), getName(), getType(), calculateGrossPay());
    }
}
