package model;

public class Vehicle {
    private int id, customerId;
    private String make, model, plateNumber;
    private int year;

    public Vehicle() {}
    public Vehicle(int id, int customerId, String make, String model, int year, String plateNumber) {
        this.id = id; this.customerId = customerId; this.make = make;
        this.model = model; this.year = year; this.plateNumber = plateNumber;
    }

    public int getId() { return id; }
    public int getCustomerId() { return customerId; }
    public String getMake() { return make; }
    public String getModel() { return model; }
    public int getYear() { return year; }
    public String getPlateNumber() { return plateNumber; }

    public void setId(int id) { this.id = id; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }
    public void setMake(String make) { this.make = make; }
    public void setModel(String model) { this.model = model; }
    public void setYear(int year) { this.year = year; }
    public void setPlateNumber(String plateNumber) { this.plateNumber = plateNumber; }

    @Override
    public String toString() { return year + " " + make + " " + model + " (" + plateNumber + ")"; }
}