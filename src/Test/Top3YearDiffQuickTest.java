package Test;

import model.*;
import java.util.*;

public class Top3YearDiffQuickTest {

    private static Collectible b(String id, int low, int high) {
        return new Book(id, "Owner", Condition.MINT, 100.0,
                new YearEstimate(low, high), "T", "A", "E", "G");
    }

    public static void main(String[] args) {
        InventoryList list = new InventoryList();

        // UT-01 data
        list.addItem(b("A", 1900, 1950)); 
        list.addItem(b("B", 2000, 2010)); 
        list.addItem(b("C", 1800, 1820)); 
        list.addItem(b("D", 1600, 1700)); 

        ArrayList<Collectible> top = list.getTop3YearDifferences();
        System.out.println("Top3 IDs:");
        for (Collectible c : top) {
            YearEstimate e = c.getEstimate();
            int diff = e.getHighYear() - e.getLowYear();
            System.out.println(c.getId() + " diff=" + diff);
        }
    }
}
