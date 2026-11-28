import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

/** Saves and loads employees using a CSV file: type,id,name,value1,value2 */
public class FileHandler {
    private final Path file;

    public FileHandler(String fileName) {
        file = Paths.get(fileName);
    }

    public void save(List<Employee> employees) throws IOException {
        List<String> lines = new ArrayList<>();
        for (Employee employee : employees) {
            lines.add(toLine(employee));
        }
        Files.write(file, lines, StandardCharsets.UTF_8);
    }

    /** Loads saved employees into the manager. Returns the number of skipped lines. */
    public int load(EmployeeManager manager) throws IOException {
        if (!Files.exists(file)) {
            return 0;
        }
        int skipped = 0;
        for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
            try {
                if (!manager.add(fromLine(line))) {
                    skipped++;
                }
            } catch (IllegalArgumentException | ArrayIndexOutOfBoundsException e) {
                skipped++;
            }
        }
        if (skipped > 0) {
            // Keep a copy so that unreadable lines are not lost on the next save.
            Files.copy(file, Paths.get(file + ".bak"), StandardCopyOption.REPLACE_EXISTING);
        }
        return skipped;
    }

    private String toLine(Employee employee) {
        String start = employee.getType() + "," + employee.getId() + "," + employee.getName() + ",";
        if (employee instanceof FullTimeEmployee) {
            return start + ((FullTimeEmployee) employee).getMonthlySalary();
        }
        if (employee instanceof PartTimeEmployee) {
            PartTimeEmployee partTime = (PartTimeEmployee) employee;
            return start + partTime.getHourlyRate() + "," + partTime.getHoursWorked();
        }
        ContractEmployee contract = (ContractEmployee) employee;
        return start + contract.getRatePerProject() + "," + contract.getProjectsCompleted();
    }

    private Employee fromLine(String line) {
        String[] part = line.split(",");
        switch (part[0]) {
            case "Full-Time":
                return new FullTimeEmployee(part[1], part[2], Double.parseDouble(part[3]));
            case "Part-Time":
                return new PartTimeEmployee(part[1], part[2],
                        Double.parseDouble(part[3]), Double.parseDouble(part[4]));
            case "Contract":
                return new ContractEmployee(part[1], part[2],
                        Double.parseDouble(part[3]), Integer.parseInt(part[4]));
            default:
                throw new IllegalArgumentException("Unknown employee type.");
        }
    }
}
