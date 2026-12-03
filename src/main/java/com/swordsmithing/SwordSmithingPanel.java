package com.swordsmithing;

import net.runelite.client.config.ConfigManager;
import net.runelite.client.ui.PluginPanel;

import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.GridLayout;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

public class SwordSmithingPanel extends PluginPanel
{
    private static final String GROUP = "swordsmithing";

    private final SwordSmithingState state;
    private final SwordSmithingConfig config;
    private final ConfigManager configManager;

    private final JTextField swordPriceField = new JTextField();
    private final JTextField barPriceField = new JTextField();
    private final JComboBox<SwordSmithingConfig.ThresholdType> thresholdType =
            new JComboBox<>(SwordSmithingConfig.ThresholdType.values());
    private final JTextField thresholdAbsField = new JTextField();
    private final JTextField thresholdPctField = new JTextField();
    private final JTextField accountsField = new JTextField();
    private final JCheckBox mainSmithing = new JCheckBox();
    private final JCheckBox includeUnnoted = new JCheckBox();
    private final JCheckBox tradeOverrideBox = new JCheckBox();
    private final JTextField coinsField = new JTextField();
    private final JTextField tradedField = new JTextField();
    private final JCheckBox overrideBox = new JCheckBox();
    private final JTextField barsField = new JTextField();

    private final JCheckBox showSwordStack = new JCheckBox();
    private final JCheckBox showTrade = new JCheckBox();
    private final JCheckBox showGrandExchange = new JCheckBox();
    private final JCheckBox showSplitter = new JCheckBox();
    private final JCheckBox swordStackOnlyWithSwords = new JCheckBox();
    private final JCheckBox tradeOnlyWithSwords = new JCheckBox();

    public SwordSmithingPanel(SwordSmithingState state, SwordSmithingConfig config, ConfigManager configManager)
    {
        this.state = state;
        this.config = config;
        this.configManager = configManager;

        // Load saved values into the fields before listeners are attached
        swordPriceField.setText(String.valueOf(config.swordPrice()));
        barPriceField.setText(String.valueOf(config.barPrice()));
        thresholdType.setSelectedItem(config.thresholdType());
        thresholdAbsField.setText(String.valueOf(config.thresholdAbsolute()));
        thresholdPctField.setText(String.valueOf(config.thresholdPercent()));
        accountsField.setText(String.valueOf(config.accounts()));
        mainSmithing.setSelected(config.mainSmithing());
        includeUnnoted.setSelected(config.includeUnnoted());
        showSwordStack.setSelected(config.showSwordStack());
        showTrade.setSelected(config.showTrade());
        showGrandExchange.setSelected(config.showGrandExchange());
        showSplitter.setSelected(config.showSplitter());
        swordStackOnlyWithSwords.setSelected(config.showSwordStackOnlyWithSwords());
        tradeOnlyWithSwords.setSelected(config.showTradeOnlyWithSwords());

        // Overrides start off each session, so their boxes start greyed and blank
        coinsField.setEnabled(false);
        tradedField.setEnabled(false);
        barsField.setEnabled(false);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        content.add(section("Sword Stack", form(
                new JLabel("Price"), swordPriceField,
                new JLabel("Hide if empty"), swordStackOnlyWithSwords), false));

        content.add(section("Trade", form(
                new JLabel("Override"), tradeOverrideBox,
                new JLabel("Buyer's Coins"), coinsField,
                new JLabel("Traded Swords"), tradedField,
                new JLabel("Hide if empty"), tradeOnlyWithSwords), false));

        content.add(section("Grand Exchange", form(
                new JLabel("Bar Price"), barPriceField,
                new JLabel("Threshold type"), thresholdType,
                new JLabel("Threshold (gp)"), thresholdAbsField,
                new JLabel("Threshold (%)"), thresholdPctField), false));

        content.add(section("Bar Splitter", form(
                new JLabel("Smithing accounts"), accountsField,
                new JLabel("Main smithing"), mainSmithing,
                new JLabel("<html>Include unnoted<br>bars?</html>"), includeUnnoted,                new JLabel("Override"), overrideBox,
                new JLabel("Bars"), barsField), false));

        content.add(section("Overlay", form(
                new JLabel("Sword Stack"), showSwordStack,
                new JLabel("Trade"), showTrade,
                new JLabel("Grand Exchange"), showGrandExchange,
                new JLabel("Bar Splitter"), showSplitter), false));

        JButton reset = new JButton("Reset");
        reset.addActionListener(e ->
        {
            state.resetAll();
            coinsField.setText("");
            tradedField.setText("");
            tradeOverrideBox.setSelected(false);
            coinsField.setEnabled(false);
            tradedField.setEnabled(false);
            overrideBox.setSelected(false);
            barsField.setText("");
            barsField.setEnabled(false);
        });
        // Wrap Reset in a full-width row so it stretches like the section headers
        JPanel resetRow = new JPanel(new BorderLayout());
        resetRow.add(reset, BorderLayout.CENTER);
        content.add(resetRow);

        // Trade override: typed values are used only while this is ticked
        tradeOverrideBox.addActionListener(e ->
        {
            boolean on = tradeOverrideBox.isSelected();
            // Boxes start blank when ticked
            coinsField.setText("");
            tradedField.setText("");
            state.setTypedBuyerCoins(0);
            state.setTypedTradedSwords(0);
            coinsField.setEnabled(on);
            tradedField.setEnabled(on);
            state.setTradeOverride(on);
        });

        onChange(coinsField, () -> state.setTypedBuyerCoins(parse(coinsField.getText())));
        onChange(tradedField, () -> state.setTypedTradedSwords(parse(tradedField.getText())));

        // Splitter override values live in memory only
        onChange(barsField, () -> state.setTypedBars(parse(barsField.getText())));

        overrideBox.addActionListener(e ->
        {
            boolean on = overrideBox.isSelected();
            if (on)
            {
                // Starts blank when ticked
                barsField.setText("");
            }
            barsField.setEnabled(on);
            state.setOverride(on);
        });

        // Saved settings write straight to RuneLite config
        onChange(swordPriceField, () -> save("swordPrice", (int) parse(swordPriceField.getText())));
        onChange(barPriceField, () -> save("barPrice", (int) parse(barPriceField.getText())));
        onChange(thresholdAbsField, () -> save("thresholdAbsolute", (int) parse(thresholdAbsField.getText())));
        onChange(thresholdPctField, () -> save("thresholdPercent", parseDouble(thresholdPctField.getText())));
        onChange(accountsField, () -> save("accounts", (int) parse(accountsField.getText())));

        thresholdType.addActionListener(e -> save("thresholdType", thresholdType.getSelectedItem()));
        mainSmithing.addActionListener(e -> save("mainSmithing", mainSmithing.isSelected()));

        includeUnnoted.addActionListener(e ->
        {
            boolean on = includeUnnoted.isSelected();
            save("includeUnnoted", on);
            state.setIncludeUnnoted(on);
        });


        // Overlay section toggles
        showSwordStack.addActionListener(e -> save("showSwordStack", showSwordStack.isSelected()));
        showTrade.addActionListener(e -> save("showTrade", showTrade.isSelected()));
        showGrandExchange.addActionListener(e -> save("showGrandExchange", showGrandExchange.isSelected()));
        showSplitter.addActionListener(e -> save("showSplitter", showSplitter.isSelected()));
        swordStackOnlyWithSwords.addActionListener(e ->
                save("showSwordStackOnlyWithSwords", swordStackOnlyWithSwords.isSelected()));
        tradeOnlyWithSwords.addActionListener(e ->
                save("showTradeOnlyWithSwords", tradeOnlyWithSwords.isSelected()));
        add(content, BorderLayout.NORTH);
    }

    // Called on logout. Clears the trade boxes; the override tick stays as it is.
    public void clearTradeFields()
    {
        coinsField.setText("");
        tradedField.setText("");
    }

    private void save(String key, Object value)
    {
        configManager.setConfiguration(GROUP, key, value);
    }

    private static JPanel form(Component... items)
    {
        JPanel panel = new JPanel(new GridLayout(0, 2, 4, 4));
        for (Component item : items)
        {
            panel.add(item);
        }
        return panel;
    }

    private static JPanel section(String title, JPanel body, boolean startOpen)
    {
        JPanel wrapper = new JPanel(new BorderLayout());
        JButton header = new JButton((startOpen ? "- " : "+ ") + title);
        body.setVisible(startOpen);
        header.addActionListener(e ->
        {
            boolean open = !body.isVisible();
            body.setVisible(open);
            header.setText((open ? "- " : "+ ") + title);
            wrapper.revalidate();
            wrapper.repaint();
        });
        wrapper.add(header, BorderLayout.NORTH);
        wrapper.add(body, BorderLayout.CENTER);
        return wrapper;
    }

    private static void onChange(JTextField field, Runnable action)
    {
        field.getDocument().addDocumentListener(new DocumentListener()
        {
            @Override public void insertUpdate(DocumentEvent e) { action.run(); }
            @Override public void removeUpdate(DocumentEvent e) { action.run(); }
            @Override public void changedUpdate(DocumentEvent e) { action.run(); }
        });
    }

    // Blank or unreadable input becomes 0, which shows "Input Values"
    // Negative input is clamped to 0, which also shows "Input Values"
    private static long parse(String text)
    {
        try
        {
            return Math.max(0, Long.parseLong(text.replace(",", "").trim()));
        }
        catch (NumberFormatException e)
        {
            return 0;
        }
    }

    private static double parseDouble(String text)
    {
        try
        {
            return Math.max(0, Double.parseDouble(text.trim()));
        }
        catch (NumberFormatException e)
        {
            return 0;
        }
    }
}