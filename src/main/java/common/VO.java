package common;

// CONTAINS VO (VALUE OBJECT) FOR USER, CUSTOMER, ADMIN AND FLIGHT

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class VO {
    private String username;
    private String password;
    private String email;
    private String first_name;
    private String last_name;
    private String address;
    private String zip;
    private String state;
    private String securityQuestion;
    private String securityAnswer;
    private String action;
    private boolean operationResult;

    public VO() {
    }

    public VO(String username, String password, String email, String first_name, String last_name,
              String address, String zip, String state, String action, boolean operationResult) {
        this(username, password, email, first_name, last_name, address, zip, state,
                null, action, operationResult);
    }

    public VO(String username, String password, String email, String first_name, String last_name,
              String address, String zip, String state, String securityQuestion,
              String action, boolean operationResult) {
        this.username = username;
        this.password = password;
        this.email = email;
        this.first_name = first_name;
        this.last_name = last_name;
        this.address = address;
        this.zip = zip;
        this.state = state;
        this.securityQuestion = securityQuestion;
        this.action = action;
        this.operationResult = operationResult;
    }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getFirst_name() { return first_name; }
    public void setFirst_name(String first_name) { this.first_name = first_name; }

    public String getLast_name() { return last_name; }
    public void setLast_name(String last_name) { this.last_name = last_name; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getZip() { return zip; }
    public void setZip(String zip) { this.zip = zip; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }

    public String getSecurityQuestion() { return securityQuestion; }
    public void setSecurityQuestion(String securityQuestion) { this.securityQuestion = securityQuestion; }

    public String getSecurityAnswer() { return securityAnswer; }
    public void setSecurityAnswer(String securityAnswer) { this.securityAnswer = securityAnswer; }

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    public boolean getOperationResult() { return operationResult; }
    public void setOperationResult(boolean operationResult) { this.operationResult = operationResult; }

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
        private final List<Flight> bookedFlights = new ArrayList<>();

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

        public List<Flight> getBookedFlights() { return bookedFlights; }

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

    public class Customer extends User {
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
    public class Admin extends User {
        public Admin() {
            super();
        }

        public Admin(int user_Id, String first_name, String last_name, String address,
                     String zip, String state, String username, String password,
                     String email, String ssn, String securityQuestion, String securityAnswer) {
            super(user_Id, first_name, last_name, address, zip, state,
                    username, password, email, ssn, securityQuestion, securityAnswer);
        }

        @Override
        public String getRole() {
            return "ADMIN";
        }

        @Override
        public boolean canManageFlights() {
            return true;
        }
    }

    // Dylan's code; moved to VO by Grace
    // fields
    public static class Flight {
        private int FlightId;
        private String FlightNumber;
        private String OriginalCity;
        private String DestinationCity;
        private Timestamp DepartTime;
        private Timestamp ArriveTime;
        private int MaxCapacity;
        private int CurrentPassengers;
        private double Price;

        public Flight() {
        }

        public Flight(int FlightId, String FlightNumber, String OriginalCity, String DestinationCity, Timestamp DepartTime,
                      Timestamp ArriveTime, int MaxCapacity, int CurrentPassengers, double Price) {
            this.FlightId = FlightId;
            this.FlightNumber = FlightNumber;
            this.OriginalCity = OriginalCity;
            this.DestinationCity = DestinationCity;
            this.DepartTime = DepartTime;
            this.ArriveTime = ArriveTime;
            this.MaxCapacity = MaxCapacity;
            this.CurrentPassengers = CurrentPassengers;
            this.Price = Price;

        }

        // Getters
        public int getFlightID() {
            return FlightId;
        }

        public String getFlightNumber() {
            return FlightNumber;
        }

        public String getOriginalCity() {
            return OriginalCity;
        }

        public String getDestinationCity() {
            return DestinationCity;
        }

        public Timestamp getDepartTime() {
            return DepartTime;
        }

        public Timestamp getArriveTime() {
            return ArriveTime;
        }

        public int getMaxCapacity() {
            return MaxCapacity;
        }

        public int getCurrentPassengers() {
            return CurrentPassengers;
        }

        public double getPrice() {
            return Price;
        }

        public String getSeatsSummary() {
            return CurrentPassengers + " / " + MaxCapacity;
        }

        //Setters

        public void setFlightId(int FlightId) {
            this.FlightId = FlightId;
        }

        public void setFlightNumber(String FlightNumber) {
            this.FlightNumber = FlightNumber;
        }

        public void setOriginalCity(String OriginalCity) {
            this.OriginalCity = OriginalCity;
        }

        public void setDestinationCity(String DestinationCity) {
            this.DestinationCity = DestinationCity;
        }

        public void setDepartTime(Timestamp DepartTime) {
            this.DepartTime = DepartTime;
        }

        public void setArriveTime(Timestamp ArriveTime) {
            this.ArriveTime = ArriveTime;
        }

        public void setMaxCapacity(int MaxCapacity) {
            this.MaxCapacity = MaxCapacity;
        }

        public void setCurrentPassengers(int CurrentPassengers) {
            this.CurrentPassengers = CurrentPassengers;
        }

        public void setPrice(double Price) {
            this.Price = Price;
        }

        // Booleans for max capacity and available seats
        public boolean isFull() {
            return CurrentPassengers >= MaxCapacity;
        }

        public int getSeatsAvailable() {
            return MaxCapacity - CurrentPassengers;
        }

        public boolean overlapsWith(Flight other) {
            if (other == null) return false;
            return this.DepartTime.before(other.ArriveTime)
                    && other.DepartTime.before(this.ArriveTime);
        }

        @Override
        public String toString() {
            return "Flight{" +
                    "id=" + FlightId +
                    ", num='" + FlightNumber + '\'' +
                    ", route='" + OriginalCity + " -> " + DestinationCity + '\'' +
                    '}';

        }
    }
}
