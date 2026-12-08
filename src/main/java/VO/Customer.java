package VO;

import java.util.ArrayList;
import java.util.List;

public class Customer extends User {
    // Active reservations loaded for this customer session
    private List<Booking> bookings;

    public Customer() {
        super();
        this.bookings = new ArrayList<>();
    }

    public Customer(int userId, String firstName, String lastName, String address,
                    String zip, String state, String username, String password,
                    String email, String ssn, String securityQuestion, String securityAnswer) {
        super(userId, firstName, lastName, address, zip, state, username,
                password, email, ssn, securityQuestion, securityAnswer);
        this.bookings = new ArrayList<>();
    }

    @Override
    public String getRole() {
        return "CUSTOMER";
    }

    public List<Booking> getBookings() {
        return bookings;
    }

    public void setBookings(List<Booking> bookings) {
        // Guard against null lists so callers can safely iterate or add bookings
        this.bookings = (bookings != null) ? bookings : new ArrayList<>();
    }

    public void addBooking(Booking booking) {
        if (booking != null) {
            this.bookings.add(booking);
        }
    }
}