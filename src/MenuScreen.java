import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class MenuScreen extends JFrame {

    public MenuScreen() {
        // --- 1. SET UP THE WINDOW ---
        setTitle("Home - Laundry Management System");
        setSize(450, 350);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(Color.WHITE); // Set background to pure white
        setLayout(new BorderLayout());

        // We use the custom font the user requested!
        Font titleFont = new Font("Iosevka Charon Mono", Font.BOLD, 24);
        Font customFont = new Font("Iosevka Charon Mono", Font.PLAIN, 16);

        // --- 2. ADD A TITLE ---
        JLabel titleText = new JLabel("LaundryFlow", SwingConstants.CENTER);
        titleText.setFont(titleFont);
        titleText.setForeground(Color.BLACK); // Pure black text
        titleText.setBorder(BorderFactory.createEmptyBorder(30, 10, 20, 10));
        add(titleText, BorderLayout.NORTH);

        // --- 3. CREATE BUTTONS ---
        JPanel buttonBox = new JPanel(new GridLayout(3, 1, 15, 15));
        buttonBox.setBackground(Color.WHITE); // Match window background
        buttonBox.setBorder(BorderFactory.createEmptyBorder(10, 50, 40, 50));

        JButton btnStudentEntry = createStyledButton("1. Student Laundry Entry", customFont);
        JButton btnStaffVerify = createStyledButton("2. Staff Verification", customFont);
        JButton btnExit = createStyledButton("3. Exit System", customFont);

        buttonBox.add(btnStudentEntry);
        buttonBox.add(btnStaffVerify);
        buttonBox.add(btnExit);

        add(buttonBox, BorderLayout.CENTER);

        // --- 4. TELL THE BUTTONS WHAT TO DO ---
        btnExit.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });

        btnStudentEntry.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new StudentEntryGUI().setVisible(true);
            }
        });

        btnStaffVerify.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Open the Staff Verification Window
                new StaffVerificationGUI().setVisible(true);
            }
        });
    }

    // A helper function to create minimalist Black & White buttons
    private JButton createStyledButton(String text, Font font) {
        JButton btn = new JButton(text);
        btn.setFont(font);
        btn.setFocusPainted(false); // Removes the ugly dotted line when clicked
        btn.setBackground(Color.WHITE);
        btn.setForeground(Color.BLACK);
        
        // Simple 1-pixel black border
        Border line = BorderFactory.createLineBorder(Color.BLACK, 1);
        btn.setBorder(BorderFactory.createCompoundBorder(line, BorderFactory.createEmptyBorder(10, 15, 10, 15)));
        
        // Add a clean hover effect (invert colors)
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
