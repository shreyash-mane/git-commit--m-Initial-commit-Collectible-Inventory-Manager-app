package model;

public abstract class Collectible {

    private String id;            
    private String owner;
    private Condition condition;
    private double startingPrice;
    private YearEstimate estimate;


   public Collectible(String id, String owner, Condition condition, double startingPrice,
                   YearEstimate estimate) {

    this.id = id;
    this.owner = owner;
    this.condition = condition;
    this.startingPrice = startingPrice;
    this.estimate = estimate;
                   
    }

    public String getId() {
        return id;
    }

    public String getOwner() {
        return owner;
    }

    public Condition getCondition() {
        return condition;
    }

    public double getStartingPrice() {
        return startingPrice;
    }

    public YearEstimate getEstimate() {
    return estimate;
    }


    public void setOwner(String owner) {
        this.owner = owner;
    }

    public void setCondition(Condition condition) {
        this.condition = condition;
    }

    public void setStartingPrice(double startingPrice) {
        this.startingPrice = startingPrice;
    }

    public abstract String getShortDescription();

    @Override
    public String toString() {
        return "ID: " + id +
                ", Owner: " + owner +
                ", Condition: " + condition +
                ", Starting price: " + startingPrice;
    }
}
