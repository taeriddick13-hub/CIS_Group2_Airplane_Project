package common;

public class Customer extends User{
    public Customer() {
        super();
    }

    public Customer(int user_Id, String first_name, String last_name, String address,
                    String zip, String state, String username, String password,
                    String email, String ssn, String securityQuestion, String securityAnswer) {
        super(user_Id, first_name, last_name, address, zip, state,
                username, password, email, ssn, securityQuestion, securityAnswer);
    }

    @Override
    public String getRole() {
        return "CUSTOMER";
    }

    @Override
    public boolean canManageFlights() {
        return false;
    }
}
