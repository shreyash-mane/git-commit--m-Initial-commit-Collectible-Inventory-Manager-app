package model;

import java.util.ArrayList;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.IOException;

public class InventoryList {

    private ArrayList<Collectible> items;

    public InventoryList() {
        items = new ArrayList<>();
    }

    public ArrayList<Collectible> getItems() {
        return items;
    }

    public void addItem(Collectible item) {
        items.add(item);
    }

    public void loadFromCSV(String filename) {
    items.clear(); // reset list

    try (java.io.BufferedReader reader =
                 new java.io.BufferedReader(new java.io.FileReader(filename))) {

        String line;
        while ((line = reader.readLine()) != null) {

            if (line.trim().isEmpty()) continue;

            String[] data = line.split(",");

            // Skip header
            if (data[0].trim().equalsIgnoreCase("type")) {
                continue;
            }

            if (data.length < 7) {
                System.out.println("ERROR: Not enough basic fields → " + line);
                continue;
            }

            String type = data[0].trim().toLowerCase();
            String id = data[1].trim();
            String owner = data[2].trim();
            String conditionStr = data[3].trim().toLowerCase();
            String priceStr = data[4].trim();
            String lowYearStr = data[5].trim();
            String highYearStr = data[6].trim();

            Condition condition;
            switch (conditionStr) {
                case "mint": condition = Condition.MINT; break;
                case "restored": condition = Condition.RESTORED; break;
                case "needs_restoration": condition = Condition.NEEDS_RESTORATION; break;
                default:
                    System.out.println("ERROR: Unknown condition → " + conditionStr);
                    continue;
            }

            double startingPrice;
            int lowYear;
            int highYear;

            try {
                startingPrice = Double.parseDouble(priceStr);
                lowYear = Integer.parseInt(lowYearStr);
                highYear = Integer.parseInt(highYearStr);
            } catch (Exception e) {
                System.out.println("ERROR: Invalid number → " + line);
                continue;
            }

            YearEstimate estimate = new YearEstimate(lowYear, highYear);

            String extra1 = (data.length > 7) ? data[7].trim() : "";
            String extra2 = (data.length > 8) ? data[8].trim() : "";
            String extra3 = (data.length > 9) ? data[9].trim() : "";
            String extra4 = (data.length > 10) ? data[10].trim() : "";
            String extra5 = (data.length > 11) ? data[11].trim() : "";

            try {
                switch (type) {

                    case "book": {
                        
                        String title = extra1;
                        String author = extra2;
                        String edition = extra3;
                        String genre = (extra4.isEmpty() ? "Unknown" : extra4);

                        items.add(new Book(
                                id, owner, condition, startingPrice, estimate,
                                title, author, edition, genre
                        ));
                        break;
                    }

                    case "painting": {

                        String title = extra1;
                        String artist = extra2;
                        String style = extra3;

                        double width = 40.0, height = 30.0;
                        try {
                            if (!extra4.isEmpty()) width = Double.parseDouble(extra4);
                            if (!extra5.isEmpty()) height = Double.parseDouble(extra5);
                        } catch (Exception ignored) {}

                        items.add(new Painting(
                                id, owner, condition, startingPrice, estimate,
                                title, artist, style, width, height
                        ));
                        break;
                    }

                    case "car": {
                        String make = extra1;
                        String model = extra2;
                        boolean serviced = Boolean.parseBoolean(extra3);

                        items.add(new Car(
                                id, owner, condition, startingPrice, estimate,
                                make, model, serviced
                        ));
                        break;
                    }

                    case "jewellery": {
                        String jType = extra1;
                        String material = extra2;
                        String gem = extra3;

                        items.add(new Jewellery(
                                id, owner, condition, startingPrice, estimate,
                                jType, material, gem
                        ));
                        break;
                    }

                    default:
                        System.out.println("ERROR: Unknown type → " + type);
                }

            } catch (Exception e) {
                System.out.println("ERROR: Could not create object → " + line);
                e.printStackTrace();
            }
        }

    } catch (Exception e) {
        System.out.println("Error reading file: " + e.getMessage());
    }
}

   
    public int getTotalItems() { return items.size(); }

    public Collectible getOldestItem() {
        if (items.isEmpty()) return null;

        Collectible oldest = items.get(0);
        int oldestYear = oldest.getEstimate().getLowYear();

        for (Collectible c : items) {
            if (c.getEstimate().getLowYear() < oldestYear) {
                oldest = c;
                oldestYear = c.getEstimate().getLowYear();
            }
        }
        return oldest;
    }

    public Collectible getNewestItem() {
        if (items.isEmpty()) return null;

        Collectible newest = items.get(0);
        int newestYear = newest.getEstimate().getHighYear();

        for (Collectible c : items) {
            if (c.getEstimate().getHighYear() > newestYear) {
                newest = c;
                newestYear = c.getEstimate().getHighYear();
            }
        }
        return newest;
    }

    public Collectible getMostExpensiveItem() {
        if (items.isEmpty()) return null;
        Collectible max = items.get(0);
        for (Collectible c : items)
            if (c.getStartingPrice() > max.getStartingPrice()) max = c;
        return max;
    }

    public Collectible getLeastExpensiveItem() {
        if (items.isEmpty()) return null;
        Collectible min = items.get(0);
        for (Collectible c : items)
            if (c.getStartingPrice() < min.getStartingPrice()) min = c;
        return min;
    }

    public double getAverageStartingPrice() {
        if (items.isEmpty()) return 0;
        double total = 0;
        for (Collectible c : items) total += c.getStartingPrice();
        return total / items.size();
    }

    public double getStandardDeviationStartingPrice() {
        if (items.isEmpty()) return 0;

        double mean = getAverageStartingPrice();
        double sum = 0;

        for (Collectible c : items) {
            double diff = c.getStartingPrice() - mean;
            sum += diff * diff;
        }

        return Math.sqrt(sum / items.size());
    }

    public String getConditionBreakdown() {
        int mint = 0, restored = 0, needs = 0;

        for (Collectible c : items) {
            switch (c.getCondition()) {
                case MINT -> mint++;
                case RESTORED -> restored++;
                case NEEDS_RESTORATION -> needs++;
            }
        }

        return "Mint: " + mint + ", Restored: " + restored + ", Needs Restoration: " + needs;
    }

    public ArrayList<Collectible> getTop3YearDifferences() {
        ArrayList<Collectible> sorted = new ArrayList<>(items);

        sorted.sort((a, b) ->
                Integer.compare(
                        b.getEstimate().getDifference(),
                        a.getEstimate().getDifference()
                )
        );

        ArrayList<Collectible> out = new ArrayList<>();
        for (int i = 0; i < sorted.size() && i < 3; i++)
            out.add(sorted.get(i));

        return out;
    }
}
