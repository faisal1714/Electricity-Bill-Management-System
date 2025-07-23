package ui;

import javax.swing.*;
import java.awt.*;

public class ExportPDFUI extends JFrame {

    public ExportPDFUI() {
        setTitle("Export Bill to PDF");
        setSize(400, 200);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JLabel label = new JLabel("PDF Export feature coming soon!", SwingConstants.CENTER);
        label.setFont(new Font("Arial", Font.PLAIN, 16));

        add(label);
        setVisible(true);
    }
}
