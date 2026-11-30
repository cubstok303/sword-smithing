package com.example;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import net.runelite.client.ui.PluginPanel;

public class SwordSmithingPanel extends PluginPanel
{
    private final SwordSmithingState state;
    private final JTextField coinsField = new JTextField();
    private final JTextField tradedField = new JTextField();

    public SwordSmithingPanel(SwordSmithingState state)
    {
        this.state = state;

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        JPanel trade = new JPanel(new GridLayout(0, 2, 4, 4));
        trade.add(new JLabel("Buyer's Coins"));
        trade.add(coinsField);
        trade.add(new JLabel("Traded Swords"));
        trade.add(tradedField);
        content.add(section("Trade", trade));

        JButton reset = new JButton("Reset");
        reset.addActionListener(e ->
        {
            state.resetTrade();
            coinsField.setText("");
            tradedField.setText("");
        });
        content.add(reset);

        onChange(coinsField, () -> state.setBuyerCoins(parse(coinsField.getText())));
        onChange(tradedField, () -> state.setTradedSwords(parse(tradedField.getText())));

        add(content, BorderLayout.NORTH);
    }

    private static JPanel section(String title, JPanel body)
    {
        JPanel wrapper = new JPanel(new BorderLayout());
        JButton header = new JButton("+ " + title);
        body.setVisible(false);
        header.addActionListener(e ->
        {
            boolean open = !body.isVisible();
            body.setVisible(open);
            header.setText((open ? "- " : "+ ") + title);
            wrapper.revalidate();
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

    private static long parse(String text)
    {
        try
        {
            return Long.parseLong(text.replace(",", "").trim());
        }
        catch (NumberFormatException e)
        {
            return 0;
        }
    }
}