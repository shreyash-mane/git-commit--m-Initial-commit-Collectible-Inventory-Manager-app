package GUI;

import model.*;

import javax.swing.*;
import javax.swing.event.ListSelectionListener;
import java.awt.*;
import java.io.File;
import java.io.FileWriter;
import java.util.Collections;
import java.util.Comparator;

public class MainFrame extends JFrame {

    private final InventoryList inventory;

    private final DefaultListModel<Collectible> listModel = new DefaultListModel<>();
    private final JList<Collectible> itemList = new JList<>(listModel);

    private final JLabel idValueLabel   = new JLabel();
    private final JTextField ownerField = new JTextField();
    private final JComboBox<Condition> conditionBox = new JComboBox<>();
    private final JTextField priceField = new JTextField();
    private final JLabel yearLabel      = new JLabel();

    private final JButton saveButton   = new JButton("Save Changes");
    private final JButton deleteButton = new JButton("Delete Item");


    public MainFrame() {
        super("Collectible Inventory Manager");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        inventory = new InventoryList();

        File saved = new File("output_inventory.csv");
        if (saved.exists()) {
            System.out.println("Loading saved inventory from output_inventory.csv");
            inventory.loadFromCSV("output_inventory.csv");
        } else {
            System.out.println("Loading default inventory from src/test.csv");
            inventory.loadFromCSV("src/test.csv");
        }

        buildToolbar();
        buildListPanel();
        buildDetailPanel();

        for (Condition c : Condition.values()) {
            conditionBox.addItem(c);
        }

        itemList.addListSelectionListener(onSelectionChanged());
        saveButton.addActionListener(e -> saveChanges());
        deleteButton.addActionListener(e -> deleteSelectedItem());

        refreshList();
    }

    //                        TOOLBAR
    private void buildToolbar() {
        JToolBar toolbar = new JToolBar();
        toolbar.setFloatable(false);

        JButton addButton        = new JButton("Add New Item");
        JButton sortIdButton     = new JButton("Sort by ID");
        JButton sortPriceButton  = new JButton("Sort by Price");
        JButton moreInfoButton   = new JButton("More Info");
        JButton saveFileButton   = new JButton("Save to File");
        JButton statsFileButton  = new JButton("Write Stats File");

        toolbar.add(addButton);
        toolbar.add(sortIdButton);
        toolbar.add(sortPriceButton);
        toolbar.add(moreInfoButton);
        toolbar.add(saveFileButton);
        toolbar.add(statsFileButton);

        add(toolbar, BorderLayout.NORTH);

        addButton.addActionListener(e -> {
            AddItemDialog dialog = new AddItemDialog(this, inventory);
            dialog.setVisible(true);
            refreshList();
        });

        sortIdButton.addActionListener(e -> {
            Collections.sort(inventory.getItems(),
                    Comparator.comparing(Collectible::getId));
            refreshList();
        });

        sortPriceButton.addActionListener(e -> {
            Collections.sort(inventory.getItems(),
                    Comparator.comparingDouble(Collectible::getStartingPrice));
            refreshList();
        });

        moreInfoButton.addActionListener(e -> showMoreInfo());
        saveFileButton.addActionListener(e -> saveToFile());
        statsFileButton.addActionListener(e -> writeStatisticsFile());
    }

    private void buildListPanel() {
        itemList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scroll = new JScrollPane(itemList);
        scroll.setPreferredSize(new Dimension(350, 0));

        add(scroll, BorderLayout.WEST);
    }

    private void buildDetailPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8,8,8,8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;

        gbc.gridx = 0; gbc.gridy = row; panel.add(new JLabel("ID:"), gbc);
        gbc.gridx = 1; gbc.gridy = row; panel.add(idValueLabel, gbc);
        row++;

        gbc.gridx = 0; gbc.gridy = row; panel.add(new JLabel("Owner:"), gbc);
        gbc.gridx = 1; gbc.gridy = row; panel.add(ownerField, gbc);
        row++;

        gbc.gridx = 0; gbc.gridy = row; panel.add(new JLabel("Condition:"), gbc);
        gbc.gridx = 1; gbc.gridy = row; panel.add(conditionBox, gbc);
        row++;

        gbc.gridx = 0; gbc.gridy = row; panel.add(new JLabel("Starting Price:"), gbc);
        gbc.gridx = 1; gbc.gridy = row; panel.add(priceField, gbc);
        row++;

        gbc.gridx = 0; gbc.gridy = row; panel.add(new JLabel("Year Estimate:"), gbc);
        gbc.gridx = 1; gbc.gridy = row; panel.add(yearLabel, gbc);
        row++;

        JPanel buttonsPanel = new JPanel();
        buttonsPanel.add(saveButton);
        buttonsPanel.add(deleteButton);

        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2;
        panel.add(buttonsPanel, gbc);

        add(panel, BorderLayout.CENTER);
    }

    private ListSelectionListener onSelectionChanged() {
        return e -> {
            if (!e.getValueIsAdjusting()) {
                Collectible selected = itemList.getSelectedValue();
                showDetails(selected);
            }
        };
    }

    private void refreshList() {
        listModel.clear();
        for (Collectible c : inventory.getItems()) {
            listModel.addElement(c);
        }
    }

    private void clearDetails() {
        idValueLabel.setText("");
        ownerField.setText("");
        conditionBox.setSelectedItem(null);
        priceField.setText("");
        yearLabel.setText("");
    }

    private void showDetails(Collectible item) {
        if (item == null) {
            clearDetails();
            return;
        }

        idValueLabel.setText(item.getId());
        ownerField.setText(item.getOwner());
        conditionBox.setSelectedItem(item.getCondition());
        priceField.setText(String.valueOf(item.getStartingPrice()));

        YearEstimate est = item.getEstimate();
        yearLabel.setText(est.getLowYear() + " - " + est.getHighYear());
    }

    private void saveChanges() {
        Collectible selected = itemList.getSelectedValue();
        if (selected == null) {
            JOptionPane.showMessageDialog(this,
                    "No item selected.", "Warning",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        selected.setOwner(ownerField.getText());
        selected.setCondition((Condition) conditionBox.getSelectedItem());

        try {
            double price = Double.parseDouble(priceField.getText());
            selected.setStartingPrice(price);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Invalid price number.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        itemList.repaint();
        JOptionPane.showMessageDialog(this,
                "Changes saved for " + selected.getId(),
                "Saved", JOptionPane.INFORMATION_MESSAGE);
    }

    private void deleteSelectedItem() {
        Collectible selected = itemList.getSelectedValue();
        if (selected == null) return;

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete item " + selected.getId() + "?",
                "Confirm delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            inventory.getItems().remove(selected);
            listModel.removeElement(selected);
            clearDetails();
        }
    }

    // ---------- MORE INFO POPUP ----------
    private void showMoreInfo() {
        Collectible selected = itemList.getSelectedValue();
        if (selected == null) {
            JOptionPane.showMessageDialog(this,
                    "No item selected.",
                    "More Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        YearEstimate est = selected.getEstimate();
        int mid = est.getMiddleYear();

        String msg = selected.toString()
                + "\n\nLow year: " + est.getLowYear()
                + "\nHigh year: " + est.getHighYear()
                + "\nMiddle estimate: " + mid;

        JOptionPane.showMessageDialog(this,
                msg, "More Info", JOptionPane.INFORMATION_MESSAGE);
    }

    // ---------- SAVE INVENTORY TO CSV ----------
    private void saveToFile() {
    File file = new File("output_inventory.csv");
    String path = file.getAbsolutePath();
    System.out.println("Saving to: " + path);

    try (FileWriter fw = new FileWriter(file, false)) {
        fw.write("type,id,owner,condition,price,lowYear,highYear,extra1,extra2,extra3,extra4,extra5\n");

        for (Collectible c : inventory.getItems()) {

            String type = c.getClass().getSimpleName();
            String id   = c.getId();
            String owner = c.getOwner();
            String condition = c.getCondition().toString();
            double price = c.getStartingPrice();
            int low  = c.getEstimate().getLowYear();
            int high = c.getEstimate().getHighYear();

            String extra1 = "";
            String extra2 = "";
            String extra3 = "";
            String extra4 = "";
            String extra5 = "";

            if (c instanceof Book book) {
                // Book: title, author, edition, genre
                extra1 = book.getTitle();
                extra2 = book.getAuthor();
                extra3 = book.getEdition();
                extra4 = book.getGenre();
            } else if (c instanceof Car car) {
                // Car: make, model, serviced
                extra1 = car.getMake();
                extra2 = car.getModel();
                extra3 = String.valueOf(car.isServiced());
            } else if (c instanceof Painting p) {
                // Painting: title, artist, style, height, width
                extra1 = p.getTitle();
                extra2 = p.getArtist();
                extra3 = p.getStyle();
                extra4 = String.valueOf(p.getHeight());
                extra5 = String.valueOf(p.getWidth());
            } else if (c instanceof Jewellery j) {
                // Jewellery: type, material, gem
                extra1 = j.getType();
                extra2 = j.getMaterial();
                extra3 = j.getGem();
            }

            fw.write(
                type + "," + id + "," + owner + "," + condition + "," + price + "," +
                low + "," + high + "," +
                extra1 + "," + extra2 + "," + extra3 + "," +
                extra4 + "," + extra5 + "\n"
            );
        }

        JOptionPane.showMessageDialog(this,
                "Inventory saved to:\n" + path,
                "Saved", JOptionPane.INFORMATION_MESSAGE);

    } catch (Exception e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this,
                "Error saving file:\n" + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
    }
}

    // ---------- STATISTICS REPORT ----------
    private void writeStatisticsFile() {
        try (FileWriter fw = new FileWriter("statistics_report.txt", false)) {

            fw.write("--- Statistics Report ---\n\n");

            fw.write("Total items: " + inventory.getTotalItems() + "\n\n");

            Collectible oldest = inventory.getOldestItem();
            if (oldest != null) {
                int mid = oldest.getEstimate().getMiddleYear();
                fw.write("Oldest item (LOW YEAR): " + oldest + "\n");
                fw.write("  Middle estimate year: " + mid + "\n\n");
            }

            Collectible newest = inventory.getNewestItem();
            if (newest != null) {
                int mid = newest.getEstimate().getMiddleYear();
                fw.write("Newest item (HIGH YEAR): " + newest + "\n");
                fw.write("  Middle estimate year: " + mid + "\n\n");
            }

            fw.write("Top 3 items by year estimate difference:\n");
            for (Collectible c : inventory.getTop3YearDifferences()) {
                YearEstimate est = c.getEstimate();
                int diff = est.getDifference();
                fw.write("  " + c + "  (diff = " + diff + " years)\n");
            }
            fw.write("\n");

            fw.write("Average starting price: " + inventory.getAverageStartingPrice() + "\n");
            fw.write("Std deviation price: " + inventory.getStandardDeviationStartingPrice() + "\n\n");

            fw.write("Condition breakdown: " + inventory.getConditionBreakdown() + "\n");

            JOptionPane.showMessageDialog(this,
                    "Statistics written to statistics_report.txt",
                    "Stats", JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Error writing statistics file:\n" + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
