package model;

public class Painting extends Collectible {

    private String title;
    private String artist;
    private String style;
    private double width;
    private double height;

    public Painting(String id, String owner, Condition condition, double startingPrice,
                    YearEstimate estimate, String title, String artist, String style,
                    double width, double height) {

        super(id, owner, condition, startingPrice, estimate);

        this.title = title;
        this.artist = artist;
        this.style = style;
        this.width = width;
        this.height = height;
    }

    // Getters
    public String getTitle() {
        return title;
    }

    public String getArtist() {
        return artist;
    }

    public String getStyle() {
        return style;
    }

    public double getWidth() {
        return width;
    }

    public double getHeight() {
        return height;
    }

    @Override
    public String getShortDescription() {
        return "Painting: " + title + " by " + artist + " (" + getId() + ")";
    }

    @Override
    public String toString() {
        return super.toString() +
                ", Title: " + title +
                ", Artist: " + artist +
                ", Style: " + style +
                ", Width: " + width +
                ", Height: " + height;
    }
}
