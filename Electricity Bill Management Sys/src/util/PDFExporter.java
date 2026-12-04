package util;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;

import javax.swing.*;
import java.io.FileOutputStream;

public class PDFExporter {
    public static void exportBill(String billId, String customerId, double amount, int units, int month, String paidStatus) {
        try {
            Document document = new Document();
            String fileName = "Bill_" + billId + ".pdf";
            PdfWriter.getInstance(document, new FileOutputStream(fileName));
            document.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20, BaseColor.BLACK);
            Font bodyFont = FontFactory.getFont(FontFactory.HELVETICA, 14, BaseColor.DARK_GRAY);

            Paragraph title = new Paragraph("Electricity Bill", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(20);
            document.add(title);

            document.add(new Paragraph("Bill ID: " + billId, bodyFont));
            document.add(new Paragraph("Customer ID: " + customerId, bodyFont));
            document.add(new Paragraph("Units Used: " + units, bodyFont));
            document.add(new Paragraph("Month: " + month, bodyFont));
            document.add(new Paragraph("Amount: " + amount + " BDT", bodyFont));
            document.add(new Paragraph("Payment Status: " + paidStatus, bodyFont));

            document.close();

            JOptionPane.showMessageDialog(null, "PDF exported as " + fileName);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error exporting PDF: " + e.getMessage());
        }
    }
}
