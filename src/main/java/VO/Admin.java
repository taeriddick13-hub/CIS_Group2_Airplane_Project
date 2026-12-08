package VO;

public class Admin extends User {
    private String employeeCode;

    public Admin() {
        super();
    }

    public Admin(int userId, String firstName, String lastName, String address,
                 String zip, String state, String username, String password,
                 String email, String ssn, String securityQuestion, String securityAnswer,
                 String employeeCode) {
        super(userId, firstName, lastName, address, zip, state, username,
                password, email, ssn, securityQuestion, securityAnswer);
        this.employeeCode = employeeCode;
    }

    @Override
    public String getRole() {
        return "ADMIN";
    }

    public String getEmployeeCode() {
        return employeeCode;
    }

    public void setEmployeeCode(String employeeCode) {
        this.employeeCode = employeeCode;
    }
}