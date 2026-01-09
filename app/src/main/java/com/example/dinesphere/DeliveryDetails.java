package com.example.dinesphere;

public class DeliveryDetails {
    private static DeliveryDetails instance;
    private String name;
    private String phone;
    private String address;
    private String city;
    private String postalCode;

    private DeliveryDetails() {}

    public static DeliveryDetails getInstance() {
        if (instance == null) {
            instance = new DeliveryDetails();
        }
        return instance;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getPostalCode() { return postalCode; }
    public void setPostalCode(String postalCode) { this.postalCode = postalCode; }

    public String getFullAddress() {
        return address + ", " + city + " - " + postalCode;
    }
}
