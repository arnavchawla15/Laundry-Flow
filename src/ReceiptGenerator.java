import javax.swing.*;
import java.awt.*;

public class ReceiptGenerator {

    // A Constructor that takes the 'record' directly
    public ReceiptGenerator(LaundryRecord record) {
        
        String receiptText = 
            "========================================\n" +
            "            LAUNDRY RECEIPT             \n" +
            "========================================\n\n" +
            "Enrollment No:   " + record.getEnrollmentNumber() + "\n" +
            "Bag Number:      " + record.getBagNumber() + "\n" +
            "Date Dropped:    " + record.getDropDate() + "\n" +
            "Pick-Up Date:    " + record.getPickupDate() + "\n\n" +
            "----------------------------------------\n" +
            "Total Clothes:   " + record.getTotalItems() + "\n" +
            "Status:          " + record.getStatus() + "\n" +
            "----------------------------------------\n\n" +
            "Please show this digital receipt when\n" +
            "picking up your clothes.\n\n" +
            "========================================";

        JTextArea textArea = new JTextArea(receiptText);
        textArea.setFont(new Font("Iosevka Charon Mono", Font.PLAIN, 14));
        textArea.setEditable(false); // Make it read-only
        textArea.setBackground(Color.WHITE);
        textArea.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));

        JOptionPane.showMessageDialog(null, textArea, "Digital Receipt", JOptionPane.INFORMATION_MESSAGE);
    }
}
