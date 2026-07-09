package model;

public class Service {
    private int id, vehicleId;
    private String serviceType, description, status, serviceDate;
    private double cost;

    public Service() {}
    public Service(int id, int vehicleId, String serviceType, String description,
                   double cost, String serviceDate, String status) {
        this.id = id; this.vehicleId = vehicleId; this.serviceType = serviceType;
        this.description = description; this.cost = cost;
        this.serviceDate = serviceDate; this.status = status;
    }

    public int getId() { return id; }
    public int getVehicleId() { return vehicleId; }
    public String getServiceType() { return serviceType; }
    public String getDescription() { return description; }
    public double getCost() { return cost; }
    public String getServiceDate() { return serviceDate; }
    public String getStatus() { return status; }

    public void setId(int id) { this.id = id; }
    public void setVehicleId(int vehicleId) { this.vehicleId = vehicleId; }
    public void setServiceType(String serviceType) { this.serviceType = serviceType; }
    public void setDescription(String description) { this.description = description; }
    public void setCost(double cost) { this.cost = cost; }
    public void setServiceDate(String serviceDate) { this.serviceDate = serviceDate; }
    public void setStatus(String status) { this.status = status; }
}