package model;

public class Book extends Collectible {

    private String title;
    private String author;
    private String edition;
    private String genre;

   public Book(String id, String owner, Condition condition, double startingPrice,
            YearEstimate estimate, String title, String author,
            String edition, String genre) {

    super(id, owner, condition, startingPrice, estimate);

    this.title = title;
    this.author = author;
    this.edition = edition;
    this.genre = genre;
}


    // Getters
    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public String getEdition() {
        return edition;
    }

    public String getGenre() {
        return genre;
    }

    @Override
    public String getShortDescription() {
        return "Book: " + title + " by " + author + " (" + getId() + ")";
    }

    @Override
    public String toString() {
        return super.toString() +
                ", Title: " + title +
                ", Author: " + author +
                ", Edition: " + edition +
                ", Genre: " + genre;
    }
}
