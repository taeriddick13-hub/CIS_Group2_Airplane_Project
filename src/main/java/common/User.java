package common;

public abstract class User {
    private int user_Id;
    private String first_name;
    private String last_name;
    private String address;
    private String zip;
    private String state;
    private String username;
    private String password;
    private String email;
    private String ssn;
    private String securityQuestion;
    private String securityAnswer;

    public User() {}

    public User(int user_Id, String first_name, String last_name, String address,
                String zip, String state, String username, String password,
                String email, String ssn, String securityQuestion, String securityAnswer) {
        this.user_Id = user_Id;
        this.first_name = first_name;
        this.last_name = last_name;
        this.address = address;
        this.zip = zip;
        this.state = state;
        this.username = username;
        this.password = password;
        this.email = email;
        this.ssn = ssn;
        this.securityQuestion = securityQuestion;
        this.securityAnswer = securityAnswer;

    }

    public abstract String getRole();

    public abstract boolean canManageFlights();

    public int getUser_Id() { return user_Id; }
    public void setUser_Id(int user_Id) { this.user_Id = user_Id; }

    public String getFirstName() { return first_name; }
    public void setFirstName(String firstName) { this.first_name = firstName; }

    public String getLastName() { return last_name; }
    public void setLastName(String lastName) { this.last_name = lastName; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getZipCode() { return zip; }
    public void setZipCode(String zipCode) { this.zip = zipCode; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getSsn() { return ssn; }
    public void setSsn(String ssn) { this.ssn = ssn; }

    public String getSecurityQuestion() { return securityQuestion; }
    public void setSecurityQuestion(String securityQuestion) { this.securityQuestion = securityQuestion; }

    public String getSecurityAnswer() { return securityAnswer; }
    public void setSecurityAnswer(String securityAnswer) { this.securityAnswer = securityAnswer; }
}
