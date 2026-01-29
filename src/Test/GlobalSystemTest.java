package Test;

import model.*;
import java.util.*;

public class GlobalSystemTest {

    public static void main(String[] args) {

        System.out.println("===== GLOBAL SYSTEM TEST START =====");

        InventoryList list = new InventoryList();

        // Load saved CSV or fallback
        System.out.println("Loading data...");
        list.loadFromCSV("output_inventory.csv");

        // --- TEST 1: Add new item ---
        System.out.println("\nTEST 1: Add new item");
        Book newBook = new Book(
                "T100", "TestUser", Condition.MINT, 500,
                new YearEstimate(1990, 2000),
                "TestBook", "AuthorX", "1st", "Novel"
        );

        list.addItem(newBook);

        if (list.getItems().contains(newBook))
            System.out.println("✓ Item added successfully");
        else
            System.out.println("✗ Add item FAILED");

        // --- TEST 2: Sorting by price ---
        System.out.println("\nTEST 2: Sort by price");
        list.getItems().sort(Comparator.comparingDouble(Collectible::getStartingPrice));

        boolean isSorted = true;
        for (int i = 0; i < list.getItems().size() - 1; i++) {
            if (list.getItems().get(i).getStartingPrice() >
                list.getItems().get(i + 1).getStartingPrice()) {
                isSorted = false;
                break;
            }
        }

        System.out.println(isSorted ? "✓ Sorting works" : "✗ Sorting FAILED");

        // --- TEST 3: Top 3 Year Difference ---
        System.out.println("\nTEST 3: Top 3 Year Difference");

        ArrayList<Collectible> top3 = list.getTop3YearDifferences();

        if (top3.isEmpty()) {
            System.out.println("✗ No items available to compute differences");
        } else {
            for (Collectible c : top3) {
                int diff = c.getEstimate().getHighYear() - c.getEstimate().getLowYear();
                System.out.println(" → " + c.getId() + " diff = " + diff);
            }
        }

        System.out.println("\n===== GLOBAL SYSTEM TEST END =====");
    }
}
