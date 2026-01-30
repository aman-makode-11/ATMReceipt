import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.io.File;
import javax.imageio.ImageIO;
import java.io.IOException;
import java.util.Properties;
import javax.mail.*;
import javax.mail.internet.*;

public class BankReceiptGenerator extends JFrame {
    // UI Components
    private JTextField accountNumberField;
    private JPasswordField pinField;
    private JTextField balanceField;
    private JTextField withdrawAmountField;
    private JTextField emailField;
    private JTextArea receiptArea;
    private JButton generateButton;
    private JButton clearButton;
    private JButton printButton;
    private JButton emailButton;

    // Bank Details
    private static final String BANK_NAME = "Lena Dena Bank";
    private static final String BRANCH_NAME = "Dholakpur Branch";
    private static final String PINCODE = "442301";
    private static final int RECEIPT_WIDTH = 50;

    // Email Configuration (CONFIGURE THESE BEFORE USING EMAIL FEATURE)
    private static final String SENDER_EMAIL = "amanmakode11@gmail.com";
    private static final String SENDER_PASSWORD = "cyneiswzpmbpttwn"; // App Password without spaces
    private static final String SMTP_HOST = "smtp.gmail.com";
    private static final String SMTP_PORT = "587";

    // Color Scheme
    private static final Color PRIMARY_COLOR = new Color(0, 102, 204);
    private static final Color SECONDARY_COLOR = new Color(51, 153, 255);
    private static final Color SUCCESS_COLOR = new Color(46, 125, 50);
    private static final Color DANGER_COLOR = new Color(211, 47, 47);

    public BankReceiptGenerator() {
        setupGUI();
    }

    private void setupGUI() {
        setTitle("Bank Receipt Generator - " + BANK_NAME);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 800);
        setLocationRelativeTo(null);
        setResizable(false);

        // Main panel with border layout
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Header
        JPanel headerPanel = createHeaderPanel();

        // Input Panel
        JPanel inputPanel = createInputPanel();

        // Receipt Panel
        JPanel receiptPanel = createReceiptPanel();

        // Button Panel
        JPanel buttonPanel = createButtonPanel();

        // Combine input and button panels
        JPanel leftPanel = new JPanel(new BorderLayout(10, 10));
        leftPanel.setBackground(Color.WHITE);
        leftPanel.add(inputPanel, BorderLayout.CENTER);
        leftPanel.add(buttonPanel, BorderLayout.SOUTH);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(leftPanel, BorderLayout.WEST);
        mainPanel.add(receiptPanel, BorderLayout.CENTER);

        add(mainPanel);
    }

    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(PRIMARY_COLOR);
        panel.setPreferredSize(new Dimension(1100, 80));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel("Bank Receipt Generator");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        titleLabel.setForeground(Color.WHITE);

        JLabel subtitleLabel = new JLabel(BANK_NAME);
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        subtitleLabel.setForeground(Color.WHITE);

        JPanel textPanel = new JPanel(new GridLayout(2, 1));
        textPanel.setBackground(PRIMARY_COLOR);
        textPanel.add(titleLabel);
        textPanel.add(subtitleLabel);

        panel.add(textPanel);

        return panel;
    }

    private JPanel createInputPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(PRIMARY_COLOR, 2),
                "Transaction Details",
                0,
                0,
                new Font("Arial", Font.BOLD, 16),
                PRIMARY_COLOR));
        panel.setPreferredSize(new Dimension(350, 400));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Account Number
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(createLabel("Account Number:"), gbc);
        gbc.gridx = 1;
        accountNumberField = createTextField();
        panel.add(accountNumberField, gbc);

        // PIN
        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(createLabel("PIN:"), gbc);
        gbc.gridx = 1;
        pinField = new JPasswordField(15);
        pinField.setFont(new Font("Arial", Font.PLAIN, 14));
        panel.add(pinField, gbc);

        // Current Balance
        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(createLabel("Current Balance:"), gbc);
        gbc.gridx = 1;
        balanceField = createTextField();
        panel.add(balanceField, gbc);

        // Withdrawal Amount
        gbc.gridx = 0;
        gbc.gridy = 3;
        panel.add(createLabel("Withdraw Amount:"), gbc);
        gbc.gridx = 1;
        withdrawAmountField = createTextField();
        panel.add(withdrawAmountField, gbc);

        // Email Address
        gbc.gridx = 0;
        gbc.gridy = 4;
        panel.add(createLabel("Email Address:"), gbc);
        gbc.gridx = 1;
        emailField = createTextField();
        panel.add(emailField, gbc);

        return panel;
    }

    private JPanel createReceiptPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(PRIMARY_COLOR, 2),
                "Generated Receipt",
                0,
                0,
                new Font("Arial", Font.BOLD, 16),
                PRIMARY_COLOR));

        receiptArea = new JTextArea();
        receiptArea.setFont(new Font("Courier New", Font.PLAIN, 13));
        receiptArea.setEditable(false);
        receiptArea.setBackground(new Color(250, 250, 250));
        receiptArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JScrollPane scrollPane = new JScrollPane(receiptArea);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);

        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        panel.setBackground(Color.WHITE);

        generateButton = createStyledButton("Generate Receipt", SUCCESS_COLOR);
        clearButton = createStyledButton("Clear", DANGER_COLOR);
        printButton = createStyledButton("Save Receipt", SECONDARY_COLOR);
        emailButton = createStyledButton("Send Email", PRIMARY_COLOR);
        printButton.setEnabled(false);
        emailButton.setEnabled(false);

        generateButton.addActionListener(e -> generateReceipt());
        clearButton.addActionListener(e -> clearFields());
        printButton.addActionListener(e -> saveReceipt());
        emailButton.addActionListener(e -> sendReceiptByEmail());

        panel.add(generateButton);
        panel.add(clearButton);
        panel.add(printButton);
        panel.add(emailButton);

        return panel;
    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.BOLD, 14));
        label.setForeground(PRIMARY_COLOR);
        return label;
    }

    private JTextField createTextField() {
        JTextField field = new JTextField(15);
        field.setFont(new Font("Arial", Font.PLAIN, 14));
        return field;
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(140, 40));

        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                button.setBackground(bgColor.brighter());
            }

            public void mouseExited(MouseEvent e) {
                button.setBackground(bgColor);
            }
        });

        return button;
    }

    private void generateReceipt() {
        try {
            // Validate inputs
            String accountNumber = accountNumberField.getText().trim();
            String pin = new String(pinField.getPassword());
            String balanceStr = balanceField.getText().trim();
            String withdrawStr = withdrawAmountField.getText().trim();

            if (accountNumber.isEmpty() || pin.isEmpty() || balanceStr.isEmpty() || withdrawStr.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Please fill all fields!",
                        "Validation Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            double balance = Double.parseDouble(balanceStr);
            double withdrawAmount = Double.parseDouble(withdrawStr);

            if (withdrawAmount <= 0) {
                JOptionPane.showMessageDialog(this,
                        "Withdrawal amount must be positive!",
                        "Validation Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (withdrawAmount > balance) {
                JOptionPane.showMessageDialog(this,
                        "Insufficient balance!",
                        "Transaction Failed",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            double finalBalance = balance - withdrawAmount;

            // Generate receipt
            String receipt = buildReceipt(accountNumber, balance, withdrawAmount, finalBalance);
            receiptArea.setText(receipt);
            printButton.setEnabled(true);
            emailButton.setEnabled(true);

            JOptionPane.showMessageDialog(this,
                    "Receipt generated successfully!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Please enter valid numeric values for balance and amount!",
                    "Input Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private String buildReceipt(String accountNumber, double balance, double withdrawAmount, double finalBalance) {
        StringBuilder receipt = new StringBuilder();
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy");
        SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm:ss");
        Date now = new Date();

        receipt.append("\n");
        receipt.append(repeatChar('=', RECEIPT_WIDTH)).append("\n");
        receipt.append(centerText(BANK_NAME)).append("\n");
        receipt.append(centerText(BRANCH_NAME)).append("\n");
        receipt.append(centerText("Pincode: " + PINCODE)).append("\n");
        receipt.append(repeatChar('=', RECEIPT_WIDTH)).append("\n");
        receipt.append("\n");

        // Date and Time Section
        receipt.append(leftRightText("Date:", dateFormat.format(now))).append("\n");
        receipt.append(leftRightText("Time:", timeFormat.format(now))).append("\n");
        receipt.append("\n");
        receipt.append(repeatChar('-', RECEIPT_WIDTH)).append("\n");
        receipt.append("\n");

        // Transaction Details
        receipt.append(leftRightText("Account Number:", maskAccountNumber(accountNumber))).append("\n");
        receipt.append(leftRightText("Transaction Type:", "Cash Withdrawal")).append("\n");
        receipt.append("\n");
        receipt.append(repeatChar('-', RECEIPT_WIDTH)).append("\n");
        receipt.append("\n");

        // Amount Details
        receipt.append(leftRightText("Total Balance:", formatAmount(balance))).append("\n");
        receipt.append(leftRightText("Amount Withdrawn:", formatAmount(withdrawAmount))).append("\n");
        receipt.append(leftRightText("Final Balance:", formatAmount(finalBalance))).append("\n");
        receipt.append("\n");
        receipt.append(repeatChar('=', RECEIPT_WIDTH)).append("\n");
        receipt.append("\n");
        receipt.append(centerText("Thank You!")).append("\n");
        receipt.append(centerText("Visit Again")).append("\n");
        receipt.append("\n");
        receipt.append(repeatChar('=', RECEIPT_WIDTH)).append("\n");

        return receipt.toString();
    }

    private String maskAccountNumber(String accountNumber) {
        if (accountNumber == null || accountNumber.length() <= 4) {
            return "XXXX";
        }
        int visibleDigits = Math.min(4, accountNumber.length());
        String masked = "X".repeat(Math.max(0, accountNumber.length() - visibleDigits));
        String visible = accountNumber.substring(accountNumber.length() - visibleDigits);
        return masked + visible;
    }

    private String formatAmount(double amount) {
        return String.format("Rs. %.2f", amount);
    }

    private String centerText(String text) {
        int padding = (RECEIPT_WIDTH - text.length()) / 2;
        return " ".repeat(Math.max(0, padding)) + text;
    }

    private String leftRightText(String left, String right) {
        int spacesNeeded = RECEIPT_WIDTH - left.length() - right.length();
        return left + " ".repeat(Math.max(1, spacesNeeded)) + right;
    }

    private String repeatChar(char c, int times) {
        return String.valueOf(c).repeat(times);
    }

    private void clearFields() {
        accountNumberField.setText("");
        pinField.setText("");
        balanceField.setText("");
        withdrawAmountField.setText("");
        emailField.setText("");
        receiptArea.setText("");
        printButton.setEnabled(false);
        emailButton.setEnabled(false);
    }

    // Method to save receipt as PNG image
    private void saveReceipt() {
        try {
            // Step 1: Create filename with current date and time
            SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd_HHmmss");
            String filename = "Receipt_" + sdf.format(new Date()) + ".png";

            // Step 2: Get the receipt text and split into lines
            String receiptText = receiptArea.getText();
            String[] lines = receiptText.split("\n");

            // Step 3: Set up font and calculate image dimensions
            Font font = new Font("Courier New", Font.PLAIN, 14);
            FontMetrics metrics = receiptArea.getFontMetrics(font);
            int lineHeight = metrics.getHeight();
            int maxWidth = 0;

            // Find the widest line to determine image width
            for (String line : lines) {
                int lineWidth = metrics.stringWidth(line);
                if (lineWidth > maxWidth) {
                    maxWidth = lineWidth;
                }
            }

            // Add padding
            int padding = 40;
            int imageWidth = maxWidth + (padding * 2);
            int imageHeight = (lines.length * lineHeight) + (padding * 2);

            // Step 4: Create a blank image with white background
            BufferedImage image = new BufferedImage(imageWidth, imageHeight, BufferedImage.TYPE_INT_RGB);
            Graphics2D g2d = image.createGraphics();

            // Step 5: Set rendering quality
            g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

            // Step 6: Fill background with white
            g2d.setColor(Color.WHITE);
            g2d.fillRect(0, 0, imageWidth, imageHeight);

            // Step 7: Set text color and font
            g2d.setColor(Color.BLACK);
            g2d.setFont(font);

            // Step 8: Draw each line of text
            int y = padding + metrics.getAscent();
            for (String line : lines) {
                g2d.drawString(line, padding, y);
                y += lineHeight;
            }

            // Step 9: Dispose graphics object
            g2d.dispose();

            // Step 10: Save the image as PNG
            File outputFile = new File(filename);
            ImageIO.write(image, "png", outputFile);

            // Step 11: Show success message to user
            JOptionPane.showMessageDialog(this,
                    "Receipt saved as PNG image: " + filename,
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (IOException ex) {
            // If any error occurs, show error message
            JOptionPane.showMessageDialog(this,
                    "Error saving receipt: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // Method to send receipt via email
    private void sendReceiptByEmail() {
        String recipientEmail = emailField.getText().trim();

        // Validate email
        if (recipientEmail.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter an email address!",
                    "Validation Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Basic email validation
        if (!recipientEmail.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a valid email address!",
                    "Validation Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Check if email is configured
        if (SENDER_EMAIL.equals("your@gmail.com") || SENDER_PASSWORD.equals("your-app-password")) {
            JOptionPane.showMessageDialog(this,
                    "Email is not configured!\n\nPlease update SENDER_EMAIL and SENDER_PASSWORD in the code.\n" +
                            "See EMAIL_SETUP_INSTRUCTIONS.txt for details.",
                    "Configuration Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Show progress dialog
        JDialog progressDialog = new JDialog(this, "Sending Email", true);
        JLabel progressLabel = new JLabel("Sending email, please wait...");
        progressLabel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        progressDialog.add(progressLabel);
        progressDialog.pack();
        progressDialog.setLocationRelativeTo(this);

        // Send email in a separate thread to avoid freezing UI
        new Thread(() -> {
            try {
                // Set up mail server properties
                Properties props = new Properties();
                props.put("mail.smtp.auth", "true");
                props.put("mail.smtp.starttls.enable", "true");
                props.put("mail.smtp.host", SMTP_HOST);
                props.put("mail.smtp.port", SMTP_PORT);

                // Create session with authentication
                Session session = Session.getInstance(props, new Authenticator() {
                    @Override
                    protected PasswordAuthentication getPasswordAuthentication() {
                        return new PasswordAuthentication(SENDER_EMAIL, SENDER_PASSWORD);
                    }
                });

                // Create email message
                Message message = new MimeMessage(session);
                message.setFrom(new InternetAddress(SENDER_EMAIL));
                message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipientEmail));
                message.setSubject("Bank Receipt - " + BANK_NAME);

                // Set email body (receipt text)
                String receiptText = receiptArea.getText();
                message.setText(receiptText);

                // Send the email
                Transport.send(message);

                // Close progress dialog and show success message
                SwingUtilities.invokeLater(() -> {
                    progressDialog.dispose();
                    JOptionPane.showMessageDialog(BankReceiptGenerator.this,
                            "Receipt sent successfully to " + recipientEmail,
                            "Email Sent",
                            JOptionPane.INFORMATION_MESSAGE);
                });

            } catch (MessagingException ex) {
                // Close progress dialog and show error message
                SwingUtilities.invokeLater(() -> {
                    progressDialog.dispose();
                    JOptionPane.showMessageDialog(BankReceiptGenerator.this,
                            "Failed to send email: " + ex.getMessage() + "\n\n" +
                                    "Please check your email configuration and internet connection.",
                            "Email Error",
                            JOptionPane.ERROR_MESSAGE);
                });
            }
        }).start();

        // Show progress dialog (will be closed by the email thread)
        progressDialog.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            BankReceiptGenerator generator = new BankReceiptGenerator();
            generator.setVisible(true);
        });
    }
}
