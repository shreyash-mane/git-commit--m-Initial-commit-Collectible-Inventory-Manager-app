package model;

public class Car extends Collectible {

    private String make;
    private String model;
    private boolean serviced;

    public Car(String id, String owner, Condition condition, double startingPrice,
               YearEstimate estimate, String make, String model, boolean serviced) {

        super(id, owner, condition, startingPrice, estimate);

        this.make = make;
        this.model = model;
        this.serviced = serviced;
    }

    // Getters
    public String getMake() {
        return make;
    }

    public String getModel() {
        return model;
    }

    public boolean isServiced() {
        return serviced;
    }

    @Override
    public String getShortDescription() {
        return "Car: " + make + " " + model + " (" + getId() + ")";
    }

    @Override
    public String toString() {
        return super.toString() +
                ", Make: " + make +
                ", Model: " + model +
                ", Serviced: " + serviced;
    }
}
