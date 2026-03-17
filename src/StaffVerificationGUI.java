import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * STEP 5: STAFF VERIFICATION FORM
 * 
 * This screen allows the laundry staff to type in a student's bag number,
 * retrieve their digital list of clothes, and assign a pickup date.
 */
public class StaffVerificationGUI extends JFrame {

    private JTextField txtSearchBag;
    private JTextField txtPickupDate;
    
    // We use a JTextArea to display the list of clothes because it's multiple lines of text
    private JTextArea txtResults; 
    
    // We keep track of the record we found so we can verify it later
    private LaundryRecord currentRecord;

    public StaffVerificationGUI() {
        setTitle("Staff Verification - LaundryFlow");
        setSize(450, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // Close only this window
        setLocationRelativeTo(null);
        getContentPane().setBackground(Color.WHITE);
        setLayout(new BorderLayout(10, 10));

        Font titleFont = new Font("Iosevka Charon Mono", Font.BOLD, 20);
        Font customFont = new Font("Iosevka Charon Mono", Font.PLAIN, 14);

        // --- TITLE ---
        JLabel titleText = new JLabel("Staff Verification Panel", SwingConstants.CENTER);
        titleText.setFont(titleFont);
        titleText.setForeground(Color.BLACK);
        titleText.setBorder(BorderFactory.createEmptyBorder(20, 10, 10, 10));
        add(titleText, BorderLayout.NORTH);

        // --- TOP: SEARCH AREA ---
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        searchPanel.setBackground(Color.WHITE);
        
        searchPanel.add(createStyledLabel("Search Bag No: ", customFont));
        
        txtSearchBag = createStyledTextField(customFont);
        txtSearchBag.setPreferredSize(new Dimension(150, 30));
        searchPanel.add(txtSearchBag);

        JButton btnSearch = createStyledButton("Search", customFont);
        searchPanel.add(btnSearch);

        // --- CENTER: RESULTS DISPLAY ---
        txtResults = new JTextArea("Enter a bag number and click Search...");
        txtResults.setFont(customFont);
        txtResults.setEditable(false); // Make it read-only so staff can't delete the text
        txtResults.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Put the text area inside a scroll pane (just in case the text gets too long)
        JScrollPane scrollPane = new JScrollPane(txtResults);
        scrollPane.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));
        
        // Combine Search and Results into one block
        JPanel centerPanel = new JPanel(new BorderLayout(5, 5));
        centerPanel.setBackground(Color.WHITE);
        centerPanel.setBorder(BorderFactory.createEmptyBorder(10, 30, 10, 30));
        centerPanel.add(searchPanel, BorderLayout.NORTH);
        centerPanel.add(scrollPane, BorderLayout.CENTER);
        
        add(centerPanel, BorderLayout.CENTER);

        // --- BOTTOM: VERIFY ACTIONS ---
        JPanel bottomPanel = new JPanel(new BorderLayout(5, 5));
        bottomPanel.setBackground(Color.WHITE);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 30, 20, 30));

        // Let staff enter a pickup date
        JPanel datePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        datePanel.setBackground(Color.WHITE);
        datePanel.add(createStyledLabel("Pickup Date (YYYY-MM-DD): ", customFont));
        
        txtPickupDate = createStyledTextField(customFont);
        txtPickupDate.setPreferredSize(new Dimension(120, 30));
        
        // Calculate the date 2 days from now
        String twoDaysLater = java.time.LocalDate.now().plusDays(2).toString();
        txtPickupDate.setText(twoDaysLater); // Pre-fill but leave it editable
        
        datePanel.add(txtPickupDate);
        
        bottomPanel.add(datePanel, BorderLayout.NORTH);

        // Verify and Receipt button
        JButton btnVerify = createStyledButton("Verify & Generate Receipt", new Font("Iosevka Charon Mono", Font.BOLD, 14));
        bottomPanel.add(btnVerify, BorderLayout.SOUTH);

        add(bottomPanel, BorderLayout.SOUTH);


        // --- BUTTON ACTIONS ---

        // 1. When they click 'Search'
        btnSearch.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String bag = txtSearchBag.getText();
                // Ask our invisible Filing Cabinet to find this bag
                currentRecord = LaundryStorage.findByBagNumber(bag);

                if (currentRecord == null) { // Bag not found
                    txtResults.setText("ERROR: Bag number '" + bag + "' not found in system.");
                } else { // Bag found! Display the clothes
                    String details = "=== BAG DETAILS ===\n" +
                                     "Status: " + currentRecord.getStatus() + "\n" +
                                     "Enrollment: " + currentRecord.getEnrollmentNumber() + "\n" +
                                     "Drop Date: " + currentRecord.getDropDate() + "\n\n" +
                                     "=== CLOTHES COUNT ===\n" +
                                     "Shirts: " + currentRecord.getShirt() + "\n" +
                                     "Pants: " + currentRecord.getPant() + "\n" +
                                     "T-Shirts: " + currentRecord.getTshirt() + "\n" +
                                     "Towels: " + currentRecord.getTowel() + "\n" +
                                     "Socks: " + currentRecord.getSocks() + "\n" +
                                     "Undergarments: " + currentRecord.getUndergarments() + "\n\n" +
                                     "Total Items: " + currentRecord.getTotalItems();
                    
                    txtResults.setText(details);
                }
            }
        });

        // 2. When they click 'Verify & Generate Receipt'
        btnVerify.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (currentRecord == null) {
                    showCustomMessage("Please search for a valid bag first!");
                    return;
                }

                String pkDate = txtPickupDate.getText();
                if (pkDate.isEmpty()) {
                    showCustomMessage("Please enter a pickup date!");
                    return;
                }

                // Update the hidden record variables
                currentRecord.setStatus("Verified & Ready");
                currentRecord.setPickupDate(pkDate);
                
                showCustomMessage("Bag " + currentRecord.getBagNumber() + " is now " + currentRecord.getStatus() + "!");
                
                // Show the digital receipt!
                new ReceiptGenerator(currentRecord);
                
                dispose(); // Close verification window
            }
        });
    }

    // --- Minimalist UI Helpers ---
    
    // A clean popup message to replace JOptionPane
    private void showCustomMessage(String message) {
        JDialog dialog = new JDialog(this, "Notification", true);
        dialog.getContentPane().setBackground(Color.WHITE);
        dialog.setLayout(new BorderLayout());
        
        JLabel lbl = createStyledLabel(message, new Font("Iosevka Charon Mono", Font.PLAIN, 14));
        lbl.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        lbl.setHorizontalAlignment(SwingConstants.CENTER);
        dialog.add(lbl, BorderLayout.CENTER);
        
        JButton btnOk = createStyledButton("OK", new Font("Iosevka Charon Mono", Font.BOLD, 14));
        btnOk.addActionListener(e -> dialog.dispose());
        
        JPanel btnPanel = new JPanel();
        btnPanel.setBackground(Color.WHITE);
        btnPanel.add(btnOk);
        dialog.add(btnPanel, BorderLayout.SOUTH);
        
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }
    private JLabel createStyledLabel(String text, Font font) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(font);
        lbl.setForeground(Color.BLACK);
        return lbl;
    }

    private JTextField createStyledTextField(Font font) {
        JTextField tf = new JTextField();
        tf.setFont(font);
        tf.setBackground(Color.WHITE);
        tf.setForeground(Color.BLACK);
        tf.setCaretColor(Color.BLACK);
        Border line = BorderFactory.createLineBorder(Color.BLACK, 1);
        tf.setBorder(BorderFactory.createCompoundBorder(line, BorderFactory.createEmptyBorder(5, 5, 5, 5)));
        return tf;
    }

    private JButton createStyledButton(String text, Font font) {
        JButton btn = new JButton(text);
        btn.setFont(font);
        btn.setFocusPainted(false);
        btn.setBackground(Color.WHITE);
        btn.setForeground(Color.BLACK);
        
        Border line = BorderFactory.createLineBorder(Color.BLACK, 1);
        btn.setBorder(BorderFactory.createCompoundBorder(line, BorderFactory.createEmptyBorder(8, 15, 8, 15)));
        
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent evt) {
                btn.setBackground(Color.BLACK);
                btn.setForeground(Color.WHITE);
                btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            }
            public void mouseExited(MouseEvent evt) {
                btn.setBackground(Color.WHITE);
                btn.setForeground(Color.BLACK);
                btn.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
            }
        });
        return btn;
    }
}
