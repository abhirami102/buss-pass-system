package helloname;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.border.AbstractBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.io.*;
import java.util.ArrayList;
import java.util.Date;
import java.text.SimpleDateFormat;
import java.util.Scanner;


class RoundedBorder extends AbstractBorder {
    private static final long serialVersionUID = 1L;

    private int radius = 10;
    private Color color;

    RoundedBorder(Color color) {
        this.color = color;
    }

    @Override
    public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
        super.paintBorder(c, g, x, y, width, height);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(color);
        g2.drawRoundRect(x, y, width - 1, height - 1, radius, radius);
    }

    @Override
    public Insets getBorderInsets(Component c) {
        return getBorderInsets(c, new Insets(4, 8, 4, 8));
    }

    @Override
    public Insets getBorderInsets(Component c, Insets insets) {
        insets.left = insets.right = insets.top = insets.bottom = 5;
        return insets;
    }
}

class StudentPass {
    String adm, name, course, year, className, destination, issueDate, returnDate;
    double fare;

    StudentPass(String adm, String name, String course, String year, String className, String destination, double fare, String issueDate, String returnDate) {
        this.adm = adm;
        this.name = name;
        this.course = course;
        this.year = year;
        this.className = className;
        this.destination = destination;
        this.fare = fare;
        this.issueDate = issueDate;
        this.returnDate = returnDate;
    }

    public String getPassDetails() {
        return "===================================\n" +
               "      COLLEGE HOSTEL BUS PASS\n" +
               "===================================\n" +
               "  Admission No: " + adm + "\n" +
               "  Name: " + name + "\n" +
               "  Course/Class: " + course + " (" + year + "/" + className + ")\n" +
               "-----------------------------------\n" +
               "  Destination: " + destination + "\n" +
               "  Valid From: " + issueDate + "\n" +
               "  Valid Until: " + returnDate + "\n" +
               "  Fare Paid: ₹" + String.format("%.2f", fare) + "\n" +
               "-----------------------------------\n" +
               "  STATUS: PAID & VALID\n" +
               "===================================\n";
    }
    
    public String toCsvString() {
        return String.join(",", adm, name, course, year, className, destination, String.valueOf(fare), issueDate, returnDate);
    }
}

class BusPassService {
    private final double DEFAULT_FARE = 100.00;
    private final String DATA_FILE = "pass_registry.csv";
    private ArrayList<StudentPass> passes = new ArrayList<>();

    BusPassService() {
        loadPassesFromFile();
    }

    public ArrayList<StudentPass> getPasses() {
        return passes;
    }

    public boolean isNameValid(String s) {
        return s.matches("^[a-zA-Z\\s]+$");
    }

    public boolean isYearValid(String s) {
        return s.matches("^\\d+$");
    }

    public boolean isAdmNoValid(String s) {
        return s.matches("^[a-zA-Z0-9]+$");
    }

    private void loadPassesFromFile() {
        File file = new File(DATA_FILE);
        if (!file.exists()) return;

        try (Scanner scanner = new Scanner(file)) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                String[] data = line.split(",");
                if (data.length == 9) {
                    passes.add(new StudentPass(data[0], data[1], data[2], data[3], data[4], data[5], Double.parseDouble(data[6]), data[7], data[8]));
                }
            }
        } catch (FileNotFoundException e) {
            System.err.println("Data file not found on load: " + e.getMessage());
        }
    }
    
    public void savePassToFile(StudentPass sp) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(DATA_FILE, true))) {
            bw.write(sp.toCsvString());
            bw.newLine();
        }
    }

    public StudentPass generatePass(String adm, String name, String course, String year, String className, String destination, String issueDate, String returnDate) {
        double fare = DEFAULT_FARE; 
        
        StudentPass sp = new StudentPass(adm, name, course, year, className, destination, fare, issueDate, returnDate);
        passes.add(sp);
        
        try {
            savePassToFile(sp);
        } catch (IOException e) {
            e.printStackTrace();
        }
        
        return sp;
    }
    
    public double getDefaultFare() {
        return DEFAULT_FARE;
    }
}


public class BusPass extends JFrame {
    private static final long serialVersionUID = 1L;

    private final Color PRIMARY_DARK_BLUE = new Color(30, 60, 110);
    private final Color ACCENT_BUTTON_BLUE = new Color(50, 150, 250);
    private final Color BACKGROUND_SKY_BLUE = new Color(240, 248, 255);
    private final Color BORDER_LINE_BLUE = new Color(150, 180, 220);
    private final Color FIELD_BORDER_COLOR = new Color(180, 210, 255);
    private final Color DISABLED_BG_COLOR = new Color(200, 200, 200);

    private final Font LABEL_FONT = new Font("SansSerif", Font.BOLD, 14);
    private final Font PASS_FONT = new Font("Monospaced", Font.PLAIN, 12);
    private final Font BUTTON_FONT = new Font("SansSerif", Font.BOLD, 12);

    JTextField tfAdm, tfName, tfCourse, tfYear, tfClass, tfDestination; 
    JSpinner spIssueDate, spReturnDate;
    JTextArea taPass;
    JLabel lblFareDisplay;
    
    JButton btnPayAndGenerate = new JButton("💳 Pay & Generate Pass");
    JButton btnSave = new JButton("💾 Download Pass (PDF)");

    private BusPassService service = new BusPassService();
    
    private boolean isReadyForPayment = false;
    private boolean isPassGenerated = false;

    public BusPass() {
        setTitle("🚌 College Bus Pass Generator");
        setSize(1000, 650); 
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10)); 
        getContentPane().setBackground(BACKGROUND_SKY_BLUE);

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(PRIMARY_DARK_BLUE);
        JLabel titleLabel = new JLabel("COLLEGE BUS PASS SYSTEM", SwingConstants.CENTER);
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        headerPanel.add(titleLabel, BorderLayout.CENTER);
        add(headerPanel, BorderLayout.NORTH);

        JPanel inputContainerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER)); 
        inputContainerPanel.setBackground(BACKGROUND_SKY_BLUE);

        JPanel inputPanel = new JPanel();
        inputPanel.setLayout(new GridLayout(0, 2, 10, 10));
        inputPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(BORDER_LINE_BLUE), 
            "Student & Travel Details", 
            TitledBorder.LEFT, 
            TitledBorder.TOP, 
            new Font("SansSerif", Font.BOLD, 16), 
            PRIMARY_DARK_BLUE 
        ));
        inputPanel.setBackground(Color.WHITE);
        inputPanel.setPreferredSize(new Dimension(450, 350)); 

        tfAdm = new JTextField(15);
        tfName = new JTextField(15);
        tfCourse = new JTextField(15);
        tfYear = new JTextField(15);
        tfClass = new JTextField(15);
        tfDestination = new JTextField(15);
        
        spIssueDate = new JSpinner(new SpinnerDateModel(new Date(), null, null, java.util.Calendar.DAY_OF_MONTH));
        spIssueDate.setEditor(new JSpinner.DateEditor(spIssueDate, "yyyy-MM-dd"));
        
        spReturnDate = new JSpinner(new SpinnerDateModel(new Date(), null, null, java.util.Calendar.DAY_OF_MONTH));
        spReturnDate.setEditor(new JSpinner.DateEditor(spReturnDate, "yyyy-MM-dd"));
        
        applyFieldStylesAndTooltips();
        
        tfDestination.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                calculateFare(null);
            }
        });
        
        addInputLabel(inputPanel, "Admission No:", tfAdm);
        addInputLabel(inputPanel, "Name:", tfName);
        addInputLabel(inputPanel, "Course:", tfCourse);
        addInputLabel(inputPanel, "Year:", tfYear);
        addInputLabel(inputPanel, "Class:", tfClass);
        addInputLabel(inputPanel, "Destination:", tfDestination);
        addInputLabel(inputPanel, "Travel Date (Go):", spIssueDate);
        addInputLabel(inputPanel, "Return Date (Back):", spReturnDate);
        
        inputContainerPanel.add(inputPanel); 
        

        JPanel passDisplayContainer = new JPanel(new FlowLayout(FlowLayout.CENTER)); 
        passDisplayContainer.setBackground(BACKGROUND_SKY_BLUE);

        taPass = new JTextArea(20, 35); 
        taPass.setEditable(false);
        taPass.setFont(PASS_FONT);
        taPass.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(PRIMARY_DARK_BLUE),
            "Generated Bus Pass",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Monospaced", Font.BOLD, 16),
            PRIMARY_DARK_BLUE
        ));
        taPass.setBackground(Color.WHITE);
        taPass.setText("Fill the details and enter a destination to see the fare.");
        JScrollPane scrollPane = new JScrollPane(taPass);
        scrollPane.setPreferredSize(new Dimension(450, 350));
        
        passDisplayContainer.add(scrollPane);

        JPanel centerPanel = new JPanel(new GridLayout(1, 2, 10, 0)); 
        centerPanel.setBackground(BACKGROUND_SKY_BLUE);
        centerPanel.add(inputContainerPanel);
        centerPanel.add(passDisplayContainer);
        add(centerPanel, BorderLayout.CENTER);

        JPanel actionPanel = new JPanel(new BorderLayout()); 
        actionPanel.setBackground(PRIMARY_DARK_BLUE);
        actionPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10)); 

        JPanel farePanel = new JPanel(new FlowLayout(FlowLayout.LEFT)); 
        farePanel.setBackground(PRIMARY_DARK_BLUE);
        lblFareDisplay = new JLabel("Total Fare: ₹0.00");
        lblFareDisplay.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblFareDisplay.setForeground(Color.WHITE);
        farePanel.add(lblFareDisplay);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0)); 
        buttonPanel.setBackground(PRIMARY_DARK_BLUE);
        
        btnPayAndGenerate.setFont(BUTTON_FONT);
        updateButtonLook(); 

        btnSave.setFont(BUTTON_FONT);
        updateButtonLook();
        
        buttonPanel.add(btnPayAndGenerate);
        buttonPanel.add(btnSave);

        actionPanel.add(farePanel, BorderLayout.WEST);
        actionPanel.add(buttonPanel, BorderLayout.EAST);
        
        add(actionPanel, BorderLayout.SOUTH);
        
        btnPayAndGenerate.addActionListener(this::payAndGeneratePass);
        btnSave.addActionListener(this::savePass);
        
        pack(); 
        setMinimumSize(new Dimension(900, 600)); 
        setLocationRelativeTo(null); 
        setVisible(true);
    }
    
    // Helper method to set button look based on current state (always visible)
    private void updateButtonLook() {
        if (isReadyForPayment) {
            btnPayAndGenerate.setBackground(PRIMARY_DARK_BLUE);
            btnPayAndGenerate.setForeground(Color.WHITE);
            btnPayAndGenerate.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));
        } else {
            btnPayAndGenerate.setBackground(DISABLED_BG_COLOR);
            btnPayAndGenerate.setForeground(new Color(100, 100, 100));
            btnPayAndGenerate.setBorder(BorderFactory.createLineBorder(new Color(180, 180, 180), 2));
        }

        if (isPassGenerated) {
            btnSave.setBackground(ACCENT_BUTTON_BLUE);
            btnSave.setForeground(Color.WHITE);
        } else {
            btnSave.setBackground(DISABLED_BG_COLOR);
            btnSave.setForeground(new Color(100, 100, 100));
        }
    }
    
    private void applyFieldStylesAndTooltips() {
        setRoundedBorder(tfAdm);
        tfAdm.setToolTipText("Enter letters and numbers only (e.g., C2201).");
        
        setRoundedBorder(tfName);
        tfName.setToolTipText("Enter letters and spaces only.");
        
        setRoundedBorder(tfCourse);
        tfCourse.setToolTipText("e.g., B.Tech Civil.");
        
        setRoundedBorder(tfYear);
        tfYear.setToolTipText("Enter numbers only (e.g., 3).");
        
        setRoundedBorder(tfClass);
        tfClass.setToolTipText("e.g., C.");
        
        setRoundedBorder(tfDestination);
        tfDestination.setToolTipText("Enter destination stop name.");
        
        setRoundedBorder(spIssueDate);
        setRoundedBorder(spReturnDate);
    }
    
    private void setRoundedBorder(JComponent component) {
        component.setBorder(new RoundedBorder(FIELD_BORDER_COLOR));
        component.setBackground(Color.WHITE);
        if (component instanceof JSpinner) {
            JSpinner spinner = (JSpinner) component;
            if (spinner.getEditor() instanceof JSpinner.DefaultEditor) {
                JTextField textField = ((JSpinner.DefaultEditor) spinner.getEditor()).getTextField();
                textField.setBorder(new RoundedBorder(FIELD_BORDER_COLOR));
                textField.setBackground(Color.WHITE);
            }
        }
    }

    private void addInputLabel(JPanel panel, String text, JComponent component) {
        JLabel label = new JLabel(text);
        label.setFont(LABEL_FONT);
        panel.add(label);
        panel.add(component);
    }

    private void clearFields() {
        tfAdm.setText("");
        tfName.setText("");
        tfCourse.setText("");
        tfYear.setText("");
        tfClass.setText("");
        tfDestination.setText("");
        spIssueDate.setValue(new Date());
        spReturnDate.setValue(new Date());
        
        lblFareDisplay.setText("Total Fare: ₹0.00");
        taPass.setText("Form cleared. Enter new student details.");
        
        isReadyForPayment = false;
        isPassGenerated = false;
        updateButtonLook(); 
    }

    private boolean validateInputsAndShowError() {
        String name = tfName.getText().trim();
        String year = tfYear.getText().trim();
        String adm = tfAdm.getText().trim();
        String destination = tfDestination.getText().trim();
        Date issueDate = (Date) spIssueDate.getValue();
        Date returnDate = (Date) spReturnDate.getValue();

        if (destination.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Destination cannot be empty.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (name.isEmpty() || !service.isNameValid(name)) {
            JOptionPane.showMessageDialog(this, "Name must contain only letters and spaces.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (year.isEmpty() || !service.isYearValid(year)) {
            JOptionPane.showMessageDialog(this, "Year must contain only numbers (e.g., 3).", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (adm.isEmpty() || !service.isAdmNoValid(adm)) {
            JOptionPane.showMessageDialog(this, "Admission No. must contain only letters and numbers (alphanumeric).", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        if (returnDate.before(issueDate) || returnDate.equals(issueDate)) {
            JOptionPane.showMessageDialog(this, "Return Date must be strictly after the Travel Date.", "Date Error: Must Change", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        return true;
    }

    private void calculateFare(ActionEvent e) {
        String destination = tfDestination.getText().trim();
        
        if (destination.isEmpty()) {
            lblFareDisplay.setText("Total Fare: ₹0.00");
            isReadyForPayment = false;
            taPass.setText("Fill the details and enter a destination to see the fare.");
            updateButtonLook();
            return;
        }
        
        boolean coreFieldsValid = !tfAdm.getText().trim().isEmpty() && !tfName.getText().trim().isEmpty() && !destination.isEmpty();
        
        if (coreFieldsValid) {
            isReadyForPayment = true;
            taPass.setText("Fare calculated (₹" + String.format("%.2f", service.getDefaultFare()) + "). Click 'Pay & Generate Pass' to proceed.");
        } else {
            isReadyForPayment = false;
        }

        double fare = service.getDefaultFare();
        
        lblFareDisplay.setText("Total Fare: ₹" + String.format("%.2f", fare));
        isPassGenerated = false;
        updateButtonLook();
    }
    
    private void payAndGeneratePass(ActionEvent e) {
        if (!isReadyForPayment) {
            JOptionPane.showMessageDialog(this, "Please fill in Name, Admission No, and Destination before paying.", "Input Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!validateInputsAndShowError()) {
            return; 
        }
        
        String adm = tfAdm.getText().trim();
        String name = tfName.getText().trim();
        String course = tfCourse.getText().trim();
        String year = tfYear.getText().trim();
        String className = tfClass.getText().trim();
        String destination = tfDestination.getText().trim();
        
        double fare = service.getDefaultFare(); 

        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        String issueDate = dateFormat.format((Date) spIssueDate.getValue());
        String returnDate = dateFormat.format((Date) spReturnDate.getValue());

        JOptionPane.showMessageDialog(this, "Simulating successful UPI/Card payment of ₹" + String.format("%.2f", fare) + "!", "Payment Success", JOptionPane.INFORMATION_MESSAGE);
        
        StudentPass sp = service.generatePass(adm, name, course, year, className, destination, issueDate, returnDate);
        
        taPass.setText(sp.getPassDetails());
        
        isReadyForPayment = false;
        isPassGenerated = true;
        updateButtonLook(); 
    }

    private void savePass(ActionEvent e) {
        if (!isPassGenerated) {
            JOptionPane.showMessageDialog(this, "You must generate a pass (Pay & Generate) before downloading.", "Action Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        if (service.getPasses().isEmpty()) {
            JOptionPane.showMessageDialog(this, "No pass generated to save.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        StudentPass sp = service.getPasses().get(service.getPasses().size() - 1);
        
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setSelectedFile(new File(sp.adm + "_BusPass.pdf"));
        int userSelection = fileChooser.showSaveDialog(this);

        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            try (BufferedWriter bw = new BufferedWriter(new FileWriter(fileToSave))) {
                bw.write(sp.getPassDetails()); 
                JOptionPane.showMessageDialog(this, "Pass saved successfully as PDF to: " + fileToSave.getAbsolutePath(), "Download Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error saving file: " + ex.getMessage(), "Save Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
        }
        
        SwingUtilities.invokeLater(BusPass::new);
    }
}