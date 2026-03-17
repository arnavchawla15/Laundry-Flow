import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.SimpleDateFormat;
import java.util.Date;

public class StudentEntryGUI extends JFrame {
    
    private JTextField txtEnrollment, txtBagNumber;
    private JTextField txtShirt, txtPant, txtTshirt, txtTowel, txtSocks, txtUndergarments;
    
    public StudentEntryGUI() {
        setTitle("Student Entry - LaundryFlow");
        // Increased height so text boxes have more room and don't squish/hide text!
        setSize(450, 650); 
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(Color.WHITE); // Pure white background
        setLayout(new BorderLayout(10, 10));

        Font titleFont = new Font("Iosevka Charon Mono", Font.BOLD, 20);
        Font customFont = new Font("Iosevka Charon Mono", Font.PLAIN, 14);

        // --- TITLE ---
        JLabel titleText = new JLabel("New Laundry Submission", SwingConstants.CENTER);
        titleText.setFont(titleFont);
        titleText.setForeground(Color.BLACK);
        titleText.setBorder(BorderFactory.createEmptyBorder(20, 10, 10, 10));
        add(titleText, BorderLayout.NORTH);

        // --- THE INPUT BOXES ---
        // Reduced the vertical gap (was 15, now 10) so boxes can be slightly taller
        JPanel formPanel = new JPanel(new GridLayout(9, 2, 10, 10));
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 30, 10, 30));

        // Create the Labels and TextBoxes
        txtEnrollment = createStyledTextField(customFont);
        txtBagNumber = createStyledTextField(customFont);
        
        formPanel.add(createStyledLabel("Enrollment Number:", customFont));
        formPanel.add(txtEnrollment);
        formPanel.add(createStyledLabel("Bag Number:", customFont));
        formPanel.add(txtBagNumber);

        // Clothes quantities - Removed the "(Pairs)" brackets as requested
        String[] clothes = {"Shirts", "Pants", "T-Shirts", "Towels", "Socks", "Undergarments"};
        JTextField[] fields = new JTextField[6]; 

        for (int i = 0; i < 6; i++) {
            formPanel.add(createStyledLabel(clothes[i] + ":", customFont));
            fields[i] = createStyledTextField(customFont);
            fields[i].setText("0"); // Default
            formPanel.add(fields[i]);
        }

        txtShirt = fields[0];
        txtPant = fields[1];
        txtTshirt = fields[2];
        txtTowel = fields[3];
        txtSocks = fields[4];
        txtUndergarments = fields[5];

        add(formPanel, BorderLayout.CENTER);

        // --- BOTTOM PANEL (Calculate & Submit) ---
        JPanel bottomPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        bottomPanel.setBackground(Color.WHITE);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 20, 0));

        // 1. Calculate Row
        JPanel calcPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        calcPanel.setBackground(Color.WHITE);
        JButton btnCalc = createStyledButton("Calculate Total", customFont);
        JLabel lblTotalValue = createStyledLabel("Total: 0 items", new Font("Iosevka Charon Mono", Font.BOLD, 16));
        calcPanel.add(btnCalc);
        calcPanel.add(lblTotalValue);

        // 2. Submit Row
        JPanel submitPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        submitPanel.setBackground(Color.WHITE);
        JButton btnSubmit = createStyledButton("Submit Laundry", new Font("Iosevka Charon Mono", Font.BOLD, 16));
        submitPanel.add(btnSubmit);

        bottomPanel.add(calcPanel);
        bottomPanel.add(submitPanel);
        add(bottomPanel, BorderLayout.SOUTH);

        // --- BUTTON ACTIONS ---
        btnCalc.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    int t = Integer.parseInt(txtShirt.getText().trim()) +
                            Integer.parseInt(txtPant.getText().trim()) +
                            Integer.parseInt(txtTshirt.getText().trim()) +
                            Integer.parseInt(txtTowel.getText().trim()) +
                            Integer.parseInt(txtSocks.getText().trim()) +
                            Integer.parseInt(txtUndergarments.getText().trim());
                    lblTotalValue.setText("Total: " + t + " items");
                } catch (Exception error) {
                    showCustomMessage("Please enter valid numbers for all clothes!");
                }
            }
        });

        btnSubmit.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String enrollment = txtEnrollment.getText().trim();
                String bag = txtBagNumber.getText().trim();

                if (enrollment.isEmpty() || bag.isEmpty()) {
                    showCustomMessage("Please fill in Enrollment and Bag Number!");
                    return; 
                }

                LaundryRecord newRecord = new LaundryRecord();
                newRecord.setEnrollmentNumber(enrollment);
                newRecord.setBagNumber(bag);
                
                String today = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
                newRecord.setDropDate(today);
                newRecord.setPickupDate("Pending");
                newRecord.setStatus("Submitted");

                try {
                    newRecord.setShirt(Integer.parseInt(txtShirt.getText().trim()));
                    newRecord.setPant(Integer.parseInt(txtPant.getText().trim()));
                    newRecord.setTshirt(Integer.parseInt(txtTshirt.getText().trim()));
                    newRecord.setTowel(Integer.parseInt(txtTowel.getText().trim()));
                    newRecord.setSocks(Integer.parseInt(txtSocks.getText().trim()));
                    newRecord.setUndergarments(Integer.parseInt(txtUndergarments.getText().trim()));
                } catch (Exception error) {
                    showCustomMessage("Please enter valid numbers for clothes!");
                    return;
                }

                newRecord.calculateTotal(); 
                LaundryStorage.saveRecord(newRecord);

                showCustomMessage("Saved " + newRecord.getTotalItems() + " items for Bag " + bag);
                dispose(); 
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

    // Helpers for Minimalist Black & White Styling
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
        btn.setBorder(BorderFactory.createCompoundBorder(line, BorderFactory.createEmptyBorder(10, 20, 10, 20)));
        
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
