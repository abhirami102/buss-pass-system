	

package helloname;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.border.AbstractBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;

/*
---------------------------------------------------
COLLEGE BUS PASS SYSTEM
Features:
✅ Student Pass Generator
✅ Admin Login + Dashboard
✅ Approve / Reject with Reason
---------------------------------------------------
*/

//---------------------------------------------------
// Reusable Rounded Border for modern UI look
//---------------------------------------------------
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
public Insets getBorderInsets(Component c, Insets insets) {
insets.left = insets.right = insets.top = insets.bottom = 5;
return insets;
}
}

//---------------------------------------------------
// Student Pass Object
//---------------------------------------------------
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
" COLLEGE HOSTEL BUS PASS\n" +
"===================================\n" +
" Admission No: " + adm + "\n" +
" Name: " + name + "\n" +
" Course/Class: " + course + " (" + year + "/" + className + ")\n" +
"-----------------------------------\n" +
" Destination: " + destination + "\n" +
" Valid From: " + issueDate + "\n" +
" Valid Until: " + returnDate + "\n" +
" Fare Paid: ₹" + String.format("%.2f", fare) + "\n" +
"-----------------------------------\n" +
" STATUS: PAID & VALID\n" +
"===================================\n";
}

public String toCsvString() {
return String.join(",", adm, name, course, year, className, destination, String.valueOf(fare), issueDate, returnDate);
}
}

//---------------------------------------------------
// Handles saving/loading passes
//---------------------------------------------------
class BusPassService {
private final double DEFAULT_FARE = 100.00;
private final String DATA_FILE = "pass_registry.csv";
private ArrayList<StudentPass> passes = new ArrayList<>();

BusPassService() {
loadPassesFromFile();
}

private void loadPassesFromFile() {
File file = new File(DATA_FILE);
if (!file.exists()) return;

try (Scanner scanner = new Scanner(file)) {
while (scanner.hasNextLine()) {
String line = scanner.nextLine();
String[] data = line.split(",");
if (data.length == 9) {
passes.add(new StudentPass(data[0], data[1], data[2], data[3], data[4], data[5],
Double.parseDouble(data[6]), data[7], data[8]));
}
}
} catch (Exception e) {
e.printStackTrace();
}
}

public void savePassToFile(StudentPass sp) throws IOException {
try (BufferedWriter bw = new BufferedWriter(new FileWriter(DATA_FILE, true))) {
bw.write(sp.toCsvString());
bw.newLine();
}
}

public StudentPass generatePass(String adm, String name, String course, String year,
String className, String destination, String issueDate, String returnDate) {
StudentPass sp = new StudentPass(adm, name, course, year, className, destination, DEFAULT_FARE, issueDate, returnDate);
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

public boolean isNameValid(String s) { return s.matches("^[a-zA-Z\\s]+$"); }
public boolean isYearValid(String s) { return s.matches("^\\d+$"); }
public boolean isAdmNoValid(String s) { return s.matches("^[a-zA-Z0-9]+$"); }
}

//---------------------------------------------------
// Student Bus Pass GUI
//---------------------------------------------------
class BusPass extends JFrame {
private static final long serialVersionUID = 1L;
private final BusPassService service = new BusPassService();

JTextField tfAdm, tfName, tfCourse, tfYear, tfClass, tfDestination;
JSpinner spIssueDate, spReturnDate;
JTextArea taPass;
JLabel lblFareDisplay;
JButton btnPayAndGenerate, btnSave;

public BusPass() {
setTitle("🚌 College Bus Pass Generator");
setSize(900, 600);
setDefaultCloseOperation(EXIT_ON_CLOSE);
setLayout(new BorderLayout(10, 10));
getContentPane().setBackground(new Color(240, 248, 255));

JLabel title = new JLabel("COLLEGE BUS PASS SYSTEM", SwingConstants.CENTER);
title.setFont(new Font("SansSerif", Font.BOLD, 22));
title.setOpaque(true);
title.setBackground(new Color(30, 60, 110));
title.setForeground(Color.WHITE);
add(title, BorderLayout.NORTH);

JPanel inputPanel = new JPanel(new GridLayout(0, 2, 10, 10));
inputPanel.setBorder(BorderFactory.createTitledBorder(
BorderFactory.createLineBorder(new Color(150, 180, 220)),
"Student & Travel Details", TitledBorder.LEFT, TitledBorder.TOP,
new Font("SansSerif", Font.BOLD, 16), new Color(30, 60, 110)));
inputPanel.setBackground(new Color(245, 250, 255));

tfAdm = new JTextField(); tfName = new JTextField();
tfCourse = new JTextField(); tfYear = new JTextField();
tfClass = new JTextField(); tfDestination = new JTextField();

spIssueDate = new JSpinner(new SpinnerDateModel(new Date(), null, null, Calendar.DAY_OF_MONTH));
spIssueDate.setEditor(new JSpinner.DateEditor(spIssueDate, "yyyy-MM-dd"));
spReturnDate = new JSpinner(new SpinnerDateModel(new Date(), null, null, Calendar.DAY_OF_MONTH));
spReturnDate.setEditor(new JSpinner.DateEditor(spReturnDate, "yyyy-MM-dd"));

addInput(inputPanel, "Admission No:", tfAdm);
addInput(inputPanel, "Name:", tfName);
addInput(inputPanel, "Course:", tfCourse);
addInput(inputPanel, "Year:", tfYear);
addInput(inputPanel, "Class:", tfClass);
addInput(inputPanel, "Destination:", tfDestination);
addInput(inputPanel, "Travel Date:", spIssueDate);
addInput(inputPanel, "Return Date:", spReturnDate);

taPass = new JTextArea(20, 35);
taPass.setEditable(false);
taPass.setFont(new Font("Monospaced", Font.PLAIN, 12));
taPass.setBorder(BorderFactory.createTitledBorder("Generated Pass"));
JScrollPane scroll = new JScrollPane(taPass);

JPanel center = new JPanel(new GridLayout(1, 2, 10, 10));
center.add(inputPanel);
center.add(scroll);
add(center, BorderLayout.CENTER);

JPanel actions = new JPanel(new FlowLayout());
JButton btnCalc = new JButton("Calculate Fare");
btnPayAndGenerate = new JButton("Pay & Generate");
btnSave = new JButton("Save Pass");
lblFareDisplay = new JLabel("Total Fare: ₹0.00");
actions.add(btnCalc); actions.add(lblFareDisplay);
actions.add(btnPayAndGenerate); actions.add(btnSave);
add(actions, BorderLayout.SOUTH);

btnCalc.addActionListener(e -> calculateFare());
btnPayAndGenerate.addActionListener(e -> generatePass());
btnSave.addActionListener(e -> savePass());

setLocationRelativeTo(null);
setVisible(true);
}

private void addInput(JPanel panel, String label, JComponent comp) {
panel.add(new JLabel(label));
panel.add(comp);
}

private void calculateFare() {
lblFareDisplay.setText("Total Fare: ₹" + service.getDefaultFare());
taPass.setText("Fare calculated. Click 'Pay & Generate Pass'.");
}

private void generatePass() {
if (!validateInputs()) return;
String adm = tfAdm.getText().trim();
String name = tfName.getText().trim();
String course = tfCourse.getText().trim();
String year = tfYear.getText().trim();
String className = tfClass.getText().trim();
String dest = tfDestination.getText().trim();

SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
String issue = sdf.format((Date) spIssueDate.getValue());
String ret = sdf.format((Date) spReturnDate.getValue());

JOptionPane.showMessageDialog(this, "Simulated Payment of ₹" + service.getDefaultFare());
StudentPass sp = service.generatePass(adm, name, course, year, className, dest, issue, ret);
taPass.setText(sp.getPassDetails());
}

private void savePass() {
try {
JFileChooser chooser = new JFileChooser();
chooser.setSelectedFile(new File(tfAdm.getText().trim() + "_BusPass.txt"));
if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
BufferedWriter bw = new BufferedWriter(new FileWriter(chooser.getSelectedFile()));
bw.write(taPass.getText());
bw.close();
JOptionPane.showMessageDialog(this, "Pass saved!");
}
} catch (Exception ex) {
ex.printStackTrace();
}
}

private boolean validateInputs() {
if (tfAdm.getText().trim().isEmpty() || tfName.getText().trim().isEmpty() ||
tfDestination.getText().trim().isEmpty()) {
JOptionPane.showMessageDialog(this, "All fields required!");
return false;
}
return true;
}
}

//---------------------------------------------------
// Admin Dashboard (View / Approve / Reject)
//---------------------------------------------------
class AdminDashboard extends JFrame {
JTable table;
DefaultTableModel model;
private final String PASS_FILE = "pass_registry.csv";
private final String DECISION_FILE = "admin_decisions.csv";

public AdminDashboard() {
setTitle("Admin Dashboard - Bus Pass Approvals");
setSize(900, 500);
setDefaultCloseOperation(EXIT_ON_CLOSE);
setLayout(new BorderLayout(10, 10));
setLocationRelativeTo(null);

model = new DefaultTableModel(new String[]{
"Adm No", "Name", "Course", "Year", "Class", "Destination", "Fare", "Issue Date", "Return Date"
}, 0);
table = new JTable(model);
add(new JScrollPane(table), BorderLayout.CENTER);

JPanel panel = new JPanel();
JButton approve = new JButton("✅ Approve");
JButton reject = new JButton("❌ Reject");
JButton refresh = new JButton("🔄 Refresh");
panel.add(approve); panel.add(reject); panel.add(refresh);
add(panel, BorderLayout.SOUTH);

approve.addActionListener(e -> saveDecision("Approved", "-"));
reject.addActionListener(e -> {
String reason = JOptionPane.showInputDialog(this, "Reason for rejection:");
if (reason != null && !reason.trim().isEmpty())
saveDecision("Rejected", reason);
});
refresh.addActionListener(e -> loadPasses());

loadPasses();
setVisible(true);
}

private void loadPasses() {
model.setRowCount(0);
try (Scanner sc = new Scanner(new File(PASS_FILE))) {
while (sc.hasNextLine()) {
String[] data = sc.nextLine().split(",");
if (data.length == 9) model.addRow(data);
}
} catch (Exception e) {
JOptionPane.showMessageDialog(this, "No pass data found!");
}
}

private void saveDecision(String status, String reason) {
int row = table.getSelectedRow();
if (row == -1) { JOptionPane.showMessageDialog(this, "Select a pass first!"); return; }
String adm = model.getValueAt(row, 0).toString();
try (BufferedWriter bw = new BufferedWriter(new FileWriter(DECISION_FILE, true))) {
bw.write(adm + "," + status + "," + reason);
bw.newLine();
JOptionPane.showMessageDialog(this, "Decision saved for " + adm);
} catch (Exception e) { e.printStackTrace(); }
}
}

//---------------------------------------------------
// Admin Login Page
//---------------------------------------------------
public class CollegeBusPassSystem extends JFrame {
JTextField tfUser;
JPasswordField pfPass;

public CollegeBusPassSystem() {
setTitle("Admin Login - College Bus Pass System");
setSize(400, 250);
setDefaultCloseOperation(EXIT_ON_CLOSE);
setLocationRelativeTo(null);
setLayout(new GridLayout(3, 2, 10, 10));

add(new JLabel("Username:")); tfUser = new JTextField(); add(tfUser);
add(new JLabel("Password:")); pfPass = new JPasswordField(); add(pfPass);
JButton login = new JButton("Login");
JButton student = new JButton("Open Student Module");
add(login); add(student);

login.addActionListener(e -> doLogin());
student.addActionListener(e -> {
dispose();
new BusPass();
});

setVisible(true);
}

private void doLogin() {
String user = tfUser.getText();
String pass = new String(pfPass.getPassword());
if (user.equals("admin") && pass.equals("1234")) {
JOptionPane.showMessageDialog(this, "Login Successful!");
dispose();
new AdminDashboard();
} else {
JOptionPane.showMessageDialog(this, "Invalid Credentials!");
}
}

public static void main(String[] args) {
SwingUtilities.invokeLater(CollegeBusPassSystem::new);
}
}
	
