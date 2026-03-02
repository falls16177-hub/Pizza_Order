import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class PizzaGUIFrame extends JFrame {
    private static final double TAX_RATE = 0.07;

    private JRadioButton thinCrustRadio;
    private JRadioButton regularCrustRadio;
    private JRadioButton deepDishCrustRadio;
    private ButtonGroup crustGroup;

    private JComboBox<String> sizeCombo;

    private final List<JCheckBox> toppingChecks = new ArrayList<>();

    private JTextArea receiptArea;

    private JButton orderButton;
    private JButton clearButton;
    private JButton quitButton;

    private final Map<String, Double> sizePrices = new LinkedHashMap<String, Double>() {{
        put("Small", 8.00);
        put("Medium", 12.00);
        put("Large", 16.00);
        put("Super", 20.00);
    }};

    public PizzaGUIFrame() {
        super("Pizza Order - Lab 6");
        initUI();
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setMinimumSize(new Dimension(800, 600));
        setLocationRelativeTo(null);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                onQuit();
            }
        });
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));

        JPanel buttonsPanel = buildButtonsPanel();
        add(buttonsPanel, BorderLayout.SOUTH);

        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        add(centerPanel, BorderLayout.CENTER);

        JPanel receiptPanel = buildReceiptPanel();
        centerPanel.add(receiptPanel, BorderLayout.SOUTH);

        JPanel optionsPanel = new JPanel(new GridLayout(1, 2, 10, 10));
        centerPanel.add(optionsPanel, BorderLayout.CENTER);

        JPanel leftColumn = new JPanel(new GridLayout(2, 1, 10, 10));
        optionsPanel.add(leftColumn);

        JPanel crustPanel = buildCrustPanel();
        leftColumn.add(crustPanel);

        JPanel sizePanel = buildSizePanel();
        leftColumn.add(sizePanel);

        JPanel toppingsPanel = buildToppingsPanel();
        optionsPanel.add(toppingsPanel);
    }

    private JPanel buildCrustPanel() {
        JPanel panel = new JPanel(new GridLayout(3, 1));
        panel.setBorder(new TitledBorder("Crust"));

        thinCrustRadio = new JRadioButton("Thin");
        regularCrustRadio = new JRadioButton("Regular");
        deepDishCrustRadio = new JRadioButton("Deep-dish");

        crustGroup = new ButtonGroup();
        crustGroup.add(thinCrustRadio);
        crustGroup.add(regularCrustRadio);
        crustGroup.add(deepDishCrustRadio);

        panel.add(thinCrustRadio);
        panel.add(regularCrustRadio);
        panel.add(deepDishCrustRadio);

        return panel;
    }

    private JPanel buildSizePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new TitledBorder("Size"));

        sizeCombo = new JComboBox<>(sizePrices.keySet().toArray(new String[0]));
        sizeCombo.setSelectedIndex(-1);
        panel.add(sizeCombo, BorderLayout.NORTH);

        JTextArea legend = new JTextArea();
        legend.setEditable(false);
        legend.setOpaque(false);
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Double> e : sizePrices.entrySet()) {
            sb.append(String.format("%s: $%.2f%n", e.getKey(), e.getValue()));
        }
        legend.setText(sb.toString());
        panel.add(legend, BorderLayout.CENTER);

        return panel;
    }

    private JPanel buildToppingsPanel() {
        JPanel panel = new JPanel(new GridLayout(0, 2));
        panel.setBorder(new TitledBorder("Toppings ($1.00 each)"));

        String[] toppings = new String[] {
                "Extra Cheese",
                "Pepperoni",
                "Mushrooms",
                "Onions",
                "Green Peppers",
                "Black Olives",
                "Chicken",
                "Bacon",
                "Beef",
                "Pineapple"
        };
        for (String t : toppings) {
            JCheckBox cb = new JCheckBox(t);
            toppingChecks.add(cb);
            panel.add(cb);
        }
        return panel;
    }

    private JPanel buildReceiptPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new TitledBorder("Order Receipt"));

        receiptArea = new JTextArea(10, 40);
        receiptArea.setEditable(false);
        receiptArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));

        JScrollPane scrollPane = new JScrollPane(receiptArea);
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildButtonsPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panel.setBorder(new TitledBorder("Actions"));
        orderButton = new JButton("Order");
        clearButton = new JButton("Clear");
        quitButton = new JButton("Quit");

        orderButton.addActionListener(this::onOrder);
        clearButton.addActionListener(this::onClear);
        quitButton.addActionListener(e -> onQuit());

        panel.add(orderButton);
        panel.add(clearButton);
        panel.add(quitButton);
        return panel;
    }

    private void onOrder(ActionEvent e) {
        String crust = null;
        if (thinCrustRadio.isSelected()) crust = "Thin";
        else if (regularCrustRadio.isSelected()) crust = "Regular";
        else if (deepDishCrustRadio.isSelected()) crust = "Deep-dish";

        if (crust == null) {
            JOptionPane.showMessageDialog(this, "Please select a crust type.", "Missing Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String size = (String) sizeCombo.getSelectedItem();
        if (size == null || !sizePrices.containsKey(size)) {
            JOptionPane.showMessageDialog(this, "Please choose a pizza size.", "Missing Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        List<String> chosenToppings = new ArrayList<>();
        for (JCheckBox cb : toppingChecks) {
            if (cb.isSelected()) chosenToppings.add(cb.getText());
        }
        if (chosenToppings.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select at least one topping.", "Missing Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double base = sizePrices.get(size);
        double toppingsCost = chosenToppings.size() * 1.00;
        double subTotal = base + toppingsCost;
        double tax = roundMoney(subTotal * TAX_RATE);
        double total = roundMoney(subTotal + tax);

        String divider = repeat('=', 41);
        String dashLine = repeat('-', 69);

        StringBuilder receipt = new StringBuilder();
        receipt.append(divider).append('\n');
        receipt.append(String.format("%-26s %12s%n", "Type of Crust & Size", "Price"));
        receipt.append(String.format("  %-23s%-3s%-10s %10s%n", crust, " ", size, String.format("$%.2f", base)));
        receipt.append('\n');
        receipt.append(String.format("%-26s %12s%n", "Ingredient", "Price"));
        for (String t : chosenToppings) {
            receipt.append(String.format("  %-28s %10s%n", t, String.format("$%.2f", 1.00)));
        }
        receipt.append('\n');
        receipt.append(String.format("%-26s %12s%n", "Sub-total:", String.format("$%.2f", subTotal)));
        receipt.append(String.format("%-26s %12s%n", "Tax:", String.format("$%.2f", tax)));
        receipt.append(dashLine).append('\n');
        receipt.append(String.format("%-26s %12s%n", "Total:", String.format("$%.2f", total)));
        receipt.append(divider).append('\n');

        receiptArea.setText(receipt.toString());
        receiptArea.setCaretPosition(0);
    }

    private void onClear(ActionEvent e) {
        crustGroup.clearSelection();
        sizeCombo.setSelectedIndex(-1);
        for (JCheckBox cb : toppingChecks) {
            cb.setSelected(false);
        }
        receiptArea.setText("");
    }

    private void onQuit() {
        int result = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to quit?",
                "Confirm Exit",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
        if (result == JOptionPane.YES_OPTION) {
            dispose();
            System.exit(0);
        }
    }

    private static double roundMoney(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    private static String repeat(char c, int count) {
        StringBuilder sb = new StringBuilder(count);
        for (int i = 0; i < count; i++) sb.append(c);
        return sb.toString();
    }
}
