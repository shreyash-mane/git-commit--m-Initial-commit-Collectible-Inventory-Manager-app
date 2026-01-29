package model;

public class Jewellery extends Collectible {

    private String type;
    private String material;
    private String gem;  

    public Jewellery(String id, String owner, Condition condition, double startingPrice,
                     YearEstimate estimate, String type, String material, String gem) {

        super(id, owner, condition, startingPrice, estimate);

        this.type = type;
        this.material = material;
        this.gem = gem;
    }

    public String getType() {
        return type;
    }

    public String getMaterial() {
        return material;
    }

    public String getGem() {
        return gem;
    }

    @Override
    public String getShortDescription() {
        return "Jewellery: " + type + " (" + getId() + ")";
    }

    @Override
    public String toString() {
        return super.toString() +
                ", Type: " + type +
                ", Material: " + material +
                ", Gem: " + gem;
    }
}
