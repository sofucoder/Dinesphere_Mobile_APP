package com.example.dinesphere;

public class Reservation {
    public String reservationId;
    public String name;
    public String email;
    public String phone;
    public String date;
    public String time;
    public int people;
    public int tableNumber;
    public String message;
    public String status; // "Booked" or "Cancelled"

    public Reservation() {}

    public Reservation(String reservationId, String name, String email, String phone, 
                       String date, String time, int people, int tableNumber, 
                       String message, String status) {
        this.reservationId = reservationId;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.date = date;
        this.time = time;
        this.people = people;
        this.tableNumber = tableNumber;
        this.message = message;
        this.status = status;
    }
}
