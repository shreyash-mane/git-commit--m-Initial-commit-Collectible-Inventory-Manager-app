package GUI;

import model.*;
import javax.swing.*;
import java.awt.*;

public class AddItemDialog extends JDialog {

    private final InventoryList inventory;

    private final JComboBox<String> typeBox = new JComboBox<>();
    private final JTextField idField       = new JTextField();
    private final JTextField ownerField    = new JTextField();
    private final JComboBox<Condition> conditionBox = new JComboBox<>();
    private final JTextField priceField    = new JTextField();
    private final JTextField lowYearField  = new JTextField();
    private final JTextField highYearField = new JTextField();

    private final HintTextField extra1Field = new HintTextField("Book: Title / Painting: Title / Car: Make / Jewellery: Type");
    private final HintTextField extra2Field = new HintTextField("Book: Author / Painting: Artist / Car: Model / Jewellery: Material");
    private final HintTextField extra3Field = new HintTextField("Book: Edition / Painting: Style / Car: Serviced(true/false) / Jewellery: Gem");


    public AddItemDialog(JFrame owner, InventoryList inventory) {
        super(owner, "Add New Item", true);
        this.inventory = inventory;

        setSize(400, 450);
        setLocationRelativeTo(owner);
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5,5,5,5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;

        // type
        add(new JLabel("Type:"), gbc);
        gbc.gridx = 1;
        add(typeBox, gbc);

        // id
        gbc.gridx = 0; gbc.gridy++;
        add(new JLabel("ID:"), gbc);
        gbc.gridx = 1;
        add(idField, gbc);

        // owner
        gbc.gridx = 0; gbc.gridy++;
        add(new JLabel("Owner:"), gbc);
        gbc.gridx = 1;
        add(ownerField, gbc);

        // condition
        gbc.gridx = 0; gbc.gridy++;
        add(new JLabel("Condition:"), gbc);
        gbc.gridx = 1;
        add(conditionBox, gbc);

        // starting price
        gbc.gridx = 0; gbc.gridy++;
        add(new JLabel("Starting Price:"), gbc);
        gbc.gridx = 1;
        add(priceField, gbc);

        // low year
        gbc.gridx = 0; gbc.gridy++;
        add(new JLabel("Low Year:"), gbc);
        gbc.gridx = 1;
        add(lowYearField, gbc);

        // high year
        gbc.gridx = 0; gbc.gridy++;
        add(new JLabel("High Year:"), gbc);
        gbc.gridx = 1;
        add(highYearField, gbc);

        // Extra fields
        gbc.gridx = 0; gbc.gridy++;
        add(new JLabel("Extra 1:"), gbc);
        gbc.gridx = 1;
        add(extra1Field, gbc);

        gbc.gridx = 0; gbc.gridy++;
        add(new JLabel("Extra 2:"), gbc);
        gbc.gridx = 1;
        add(extra2Field, gbc);

        gbc.gridx = 0; gbc.gridy++;
        add(new JLabel("Extra 3:"), gbc);
        gbc.gridx = 1;
        add(extra3Field, gbc);

        // Buttons
        JPanel buttons = new JPanel();
        JButton addButton = new JButton("Add Item");
        JButton cancelButton = new JButton("Cancel");
        buttons.add(addButton);
        buttons.add(cancelButton);

        gbc.gridx = 0; gbc.gridy++;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        add(buttons, gbc);

        // Dropdown values
        typeBox.addItem("Book");
        typeBox.addItem("Painting");
        typeBox.addItem("Car");
        typeBox.addItem("Jewellery");

        for (Condition c : Condition.values()) {
            conditionBox.addItem(c);
        }

        // BUTTONS
        cancelButton.addActionListener(e -> dispose());
        addButton.addActionListener(e -> {
            if (createItem()) {
                dispose();  
            }
        });
    }

    private boolean createItem() {
        try {
            String type = (String) typeBox.getSelectedItem();
            String id = idField.getText().trim();
            String owner = ownerField.getText().trim();
            Condition condition = (Condition) conditionBox.getSelectedItem();
            double price = Double.parseDouble(priceField.getText().trim());
            int lowYear = Integer.parseInt(lowYearField.getText().trim());
            int highYear = Integer.parseInt(highYearField.getText().trim());

            YearEstimate est = new YearEstimate(lowYear, highYear);

            Collectible item = null;

            switch (type) {

                case "Book":
                    item = new Book(
                            id, owner, condition, price, est,
                            extra1Field.getText().trim(), // title
                            extra2Field.getText().trim(), // author
                            extra3Field.getText().trim(), // edition
                            "Unknown"                    
                    );
                    break;

                case "Painting":
                    item = new Painting(
                            id, owner, condition, price, est,
                            extra1Field.getText().trim(), // title
                            extra2Field.getText().trim(), // artist
                            extra3Field.getText().trim(), // style
                            40.0, 30.0
                    );
                    break;

                case "Car":
                    boolean serviced = Boolean.parseBoolean(extra3Field.getText().trim());
                    item = new Car(
                            id, owner, condition, price, est,
                            extra1Field.getText().trim(), // make
                            extra2Field.getText().trim(), // model
                            serviced
                    );
                    break;

                case "Jewellery":
                    item = new Jewellery(
                            id, owner, condition, price, est,
                            extra1Field.getText().trim(), // type
                            extra2Field.getText().trim(), // material
                            extra3Field.getText().trim()  // gem
                    );
                    break;
            }

            inventory.addItem(item);
            return true;

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Error: " + e.getMessage(),
                    "Add Item Failed",
                    JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }
}
