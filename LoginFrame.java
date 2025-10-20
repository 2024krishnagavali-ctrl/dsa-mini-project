import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class LoginFrame extends JFrame {
    private final UserManager userManager;
    private final java.util.function.Consumer<User> onLoginSuccess;

    public LoginFrame(UserManager userManager, java.util.function.Consumer<User> onLoginSuccess) {
        super("Bus Ticket System - Login");
        this.userManager = userManager;
        this.onLoginSuccess = onLoginSuccess;
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(360, 240);
        setLocationRelativeTo(null);
        setResizable(false);
        initUi();
    }

    private void initUi() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("Login or Register", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));

        JLabel userLbl = new JLabel("Username");
        JTextField userTf = new JTextField();

        JLabel passLbl = new JLabel("Password");
        JPasswordField passPf = new JPasswordField();

        JButton loginBtn = new JButton("Login");
        JButton registerBtn = new JButton("Register");
        JLabel statusLbl = new JLabel(" ");
        statusLbl.setForeground(Color.DARK_GRAY);

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2; panel.add(title, gbc);
        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 1; panel.add(userLbl, gbc);
        gbc.gridx = 1; gbc.gridy = 1; panel.add(userTf, gbc);
        gbc.gridx = 0; gbc.gridy = 2; panel.add(passLbl, gbc);
        gbc.gridx = 1; gbc.gridy = 2; panel.add(passPf, gbc);
        gbc.gridx = 0; gbc.gridy = 3; panel.add(loginBtn, gbc);
        gbc.gridx = 1; gbc.gridy = 3; panel.add(registerBtn, gbc);
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2; panel.add(statusLbl, gbc);

        loginBtn.addActionListener((ActionEvent e) -> {
            String u = userTf.getText().trim();
            String p = new String(passPf.getPassword());
            User user = userManager.login(u, p);
            if (user != null) {
                statusLbl.setText("Welcome, " + user.getUsername() + "!");
                SwingUtilities.invokeLater(() -> onLoginSuccess.accept(user));
                dispose();
            } else {
                statusLbl.setText("Invalid credentials");
                statusLbl.setForeground(Color.RED);
            }
        });

        registerBtn.addActionListener((ActionEvent e) -> {
            String u = userTf.getText().trim();
            String p = new String(passPf.getPassword());
            if (userManager.register(u, p)) {
                statusLbl.setText("Registered! You can now login.");
                statusLbl.setForeground(new Color(0, 128, 0));
            } else {
                statusLbl.setText("Registration failed (username taken or empty)");
                statusLbl.setForeground(Color.RED);
            }
        });

        setContentPane(panel);
    }
}
