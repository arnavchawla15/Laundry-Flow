import javax.swing.*;
import java.awt.*;

/**
 * STEP 6: RECEIPT GENERATOR
 * 
 * This isn't a full window, it just takes a verified LaundryRecord
 * and pops up a nice readable "Digital Receipt" message box.
 */
public class ReceiptGenerator {

    // A Constructor that takes the 'record' directly
    public ReceiptGenerator(LaundryRecord record) {
        
        // Build the physical text string of the receipt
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

        // Create a custom text area so we can use our Iosevka font on the receipt!
        JTextArea textArea = new JTextArea(receiptText);
        textArea.setFont(new Font("Iosevka Charon Mono", Font.PLAIN, 14));
        textArea.setEditable(false); // Make it read-only
        textArea.setBackground(Color.WHITE);
        textArea.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));

        // Use a standard JOptionPane, but feed it our custom text box instead of plain text
        JOptionPane.showMessageDialog(null, textArea, "Digital Receipt", JOptionPane.INFORMATION_MESSAGE);
    }
}
