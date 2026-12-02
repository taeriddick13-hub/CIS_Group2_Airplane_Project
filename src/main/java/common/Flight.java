package common;

import java.sql.Timestamp;
// fields
public class Flight {
    private int FlightId;
    private String FlightNumber;
    private String OriginalCity;
    private String DestinationCity;
    private Timestamp DepartTime;
    private Timestamp ArriveTime;
    private int MaxCapacity;
    private int CurrentPassengers;
    private double Price;

    public Flight(){}

    public Flight(int FlightId, String FlightNumber, String OriginalCity, String DestinationCity, Timestamp DepartTime,
                  Timestamp ArriveTime, int MaxCapacity, int CurrentPassengers, int Price) {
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
    public int getFlightID() {return FlightId;}

    public String getFlightNumber() {return FlightNumber;}

    public String getOriginalCity() {return OriginalCity;}

    public String getDestinationCity() {return DestinationCity;}

    public Timestamp getDepartTime() {return DepartTime;}

    public Timestamp getArriveTime() {return ArriveTime;}

    public int getMaxCapacity() {return MaxCapacity;}

    public int getCurrentPassengers() {return CurrentPassengers;}

    public double getPrice() {return Price;}

    //Setters

    public void setFlightId(int FlightId){ this.FlightId=FlightId; }
    public void setFlightNumber(String FlightNumber){ this.FlightNumber=FlightNumber; }
    public void setOriginalCity(String OriginalCity){ this.OriginalCity=OriginalCity; }
    public void setDestinationCity(String DestinationCity){ this.DestinationCity=DestinationCity; }
    public void setDepartTime(Timestamp DepartTime){ this.DepartTime=DepartTime; }
    public void setArriveTime(Timestamp ArriveTime){ this.ArriveTime=ArriveTime; }
    public void setMaxCapacity(int MaxCapacity){ this.MaxCapacity=MaxCapacity; }
    public void setCurrentPassengers(int CurrentPassengers){ this.CurrentPassengers=CurrentPassengers; }
    public void setPrice(double Price){ this.Price=Price; }

     // Booleans for max capacity and available seats
    public boolean isFull(){
        return CurrentPassengers >= MaxCapacity;
    }
    public int getSeatsAvailable(){
        return MaxCapacity - CurrentPassengers;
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