
package admin;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.Scanner;

public class AdminLogin extends JFrame {
private JTextField tfUsername;
private JPasswordField pfPassword;
private JButton btnLogin;

public AdminLogin() {
setTitle("Admin Login - Bus Pass System");
setSize(400, 250);
setDefaultCloseOperation(EXIT_ON_CLOSE);
setLayout(new BorderLayout(10, 10));
setLocationRelativeTo(null);

JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));
panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

JLabel lblUser = new JLabel("Username:");
JLabel lblPass = new JLabel("Password:");

tfUsername = new JTextField();
pfPassword = new JPasswordField();
btnLogin = new JButton("Login");

panel.add(lblUser);
panel.add(tfUsername);
panel.add(lblPass);
panel.add(pfPassword);
panel.add(new JLabel(""));
panel.add(btnLogin);

add(panel, BorderLayout.CENTER);

btnLogin.addActionListener(this::handleLogin);

setVisible(true);
}

private void handleLogin(ActionEvent e) {
String username = tfUsername.getText().trim();
String password = new String(pfPassword.getPassword());

// Static login credentials
if (username.equals("admin") && password.equals("1234")) {
JOptionPane.showMessageDialog(this, "Login Successful!");
dispose();
new AdminDashboard();
} else {
JOptionPane.showMessageDialog(this, "Invalid credentials!", "Error", JOptionPane.ERROR_MESSAGE);
}
}

public static void main(String[] args) {
SwingUtilities.invokeLater(AdminLogin::new);
}
}

class AdminDashboard extends JFrame {
private JTable table;
private DefaultTableModel model;
private JButton btnApprove, btnReject, btnRefresh;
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
JScrollPane scrollPane = new JScrollPane(table);
loadPasses();

JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
btnApprove = new JButton("✅ Approve");
btnReject = new JButton("❌ Reject");
btnRefresh = new JButton("🔄 Refresh");

btnApprove.addActionListener(this::approvePass);
btnReject.addActionListener(this::rejectPass);
btnRefresh.addActionListener(e -> loadPasses());

buttonPanel.add(btnApprove);
buttonPanel.add(btnReject);
buttonPanel.add(btnRefresh);

add(new JLabel("Admin Panel - Review Student Passes", SwingConstants.CENTER), BorderLayout.NORTH);
add(scrollPane, BorderLayout.CENTER);
add(buttonPanel, BorderLayout.SOUTH);

setVisible(true);
}

private void loadPasses() {
model.setRowCount(0);
File file = new File(PASS_FILE);
if (!file.exists()) {
JOptionPane.showMessageDialog(this, "No passes found!", "Info", JOptionPane.INFORMATION_MESSAGE);
return;
}
try (Scanner sc = new Scanner(file)) {
while (sc.hasNextLine()) {
String[] data = sc.nextLine().split(",");
if (data.length == 9)
model.addRow(data);
}
} catch (IOException e) {
e.printStackTrace();
}
}

private void approvePass(ActionEvent e) {
int row = table.getSelectedRow();
if (row == -1) {
JOptionPane.showMessageDialog(this, "Please select a pass to approve.");
return;
}

String adm = model.getValueAt(row, 0).toString();
saveDecision(adm, "Approved", "-");
JOptionPane.showMessageDialog(this, "Pass Approved for: " + adm);
}

private void rejectPass(ActionEvent e) {
int row = table.getSelectedRow();
if (row == -1) {
JOptionPane.showMessageDialog(this, "Please select a pass to reject.");
return;
}

String adm = model.getValueAt(row, 0).toString();
String reason = JOptionPane.showInputDialog(this, "Enter reason for rejection:");
if (reason == null || reason.trim().isEmpty()) {
JOptionPane.showMessageDialog(this, "Rejection reason required!");
return;
}

saveDecision(adm, "Rejected", reason);
JOptionPane.showMessageDialog(this, "Pass Rejected for: " + adm);
}

private void saveDecision(String adm, String status, String reason) {
try (BufferedWriter bw = new BufferedWriter(new FileWriter(DECISION_FILE, true))) {
bw.write(adm + "," + status + "," + reason);
bw.newLine();
} catch (IOException ex) {
ex.printStackTrace();
}
}
}
