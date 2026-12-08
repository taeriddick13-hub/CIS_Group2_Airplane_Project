package VO;

import java.time.LocalDateTime;


public class Booking {
    private int bookingId;
    private int userId;
    private Flight flight;
    private LocalDateTime bookedAt;

    public Booking() {
    }

    public Booking(int bookingId, int userId, Flight flight, LocalDateTime bookedAt) {
        this.bookingId = bookingId;
        this.userId = userId;
        this.flight = flight;
        this.bookedAt = bookedAt;
    }

    public int getBookingId() {
        return bookingId;
    }

    public void setBookingId(int bookingId) {
        this.bookingId = bookingId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public Flight getFlight() {
        return flight;
    }

    public void setFlight(Flight flight) {
        this.flight = flight;
    }

    public LocalDateTime getBookedAt() {
        return bookedAt;
    }

    public void setBookedAt(LocalDateTime bookedAt) {
        this.bookedAt = bookedAt;
    }
}