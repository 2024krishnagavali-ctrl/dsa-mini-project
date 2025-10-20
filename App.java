import javax.swing.*;

public class App {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            UserManager userManager = new UserManager();
            BusTicketSystem bus = new BusTicketSystem();

            LoginFrame login = new LoginFrame(userManager, (User user) -> {
                UserDashboardFrame dash = new UserDashboardFrame(bus, user);
                dash.setVisible(true);
            });
            login.setVisible(true);
        });
    }
}
