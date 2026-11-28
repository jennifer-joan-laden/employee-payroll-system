/** Employee paid a fixed amount for each completed project. */
public class ContractEmployee extends Employee {
    private double ratePerProject;
    private int projectsCompleted;

    public ContractEmployee(String id, String name, double ratePerProject, int projectsCompleted) {
        super(id, name);
        setRatePerProject(ratePerProject);
        setProjectsCompleted(projectsCompleted);
    }

    public double getRatePerProject() {
        return ratePerProject;
    }

    public void setRatePerProject(double ratePerProject) {
        this.ratePerProject = requireNonNegative(ratePerProject, "Rate per project");
    }

    public int getProjectsCompleted() {
        return projectsCompleted;
    }

    public void setProjectsCompleted(int projectsCompleted) {
        requireNonNegative(projectsCompleted, "Projects completed");
        this.projectsCompleted = projectsCompleted;
    }

    @Override
    public double calculateGrossPay() {
        return ratePerProject * projectsCompleted;
    }

    @Override
    public String getType() {
        return "Contract";
    }
}
