import javax.swing.*;
import java.awt.*;

public class UserDashboardFrame extends JFrame {
    private final BusTicketSystem bus;
    private final User currentUser;

    private final DefaultListModel<String> bookingModel = new DefaultListModel<>();
    private final DefaultListModel<String> waitingModel = new DefaultListModel<>();
    private final JTextArea predictionArea = new JTextArea(6, 30);

    public UserDashboardFrame(BusTicketSystem bus, User currentUser) {
        super("Bus Ticket - Dashboard");
        this.bus = bus;
        this.currentUser = currentUser;
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(700, 500);
        setLocationRelativeTo(null);
        initUi();
        refreshData();
    }

    private void initUi() {
        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JLabel header = new JLabel("Logged in as: " + currentUser.getUsername());
        header.setFont(header.getFont().deriveFont(Font.BOLD, 14f));
        root.add(header, BorderLayout.NORTH);

        JPanel center = new JPanel(new GridLayout(1, 3, 8, 8));
        JList<String> bookingList = new JList<>(bookingModel);
        JList<String> waitingList = new JList<>(waitingModel);

        JPanel bookingPanel = new JPanel(new BorderLayout());
        bookingPanel.add(new JLabel("Bookings"), BorderLayout.NORTH);
        bookingPanel.add(new JScrollPane(bookingList), BorderLayout.CENTER);

        JPanel waitingPanel = new JPanel(new BorderLayout());
        waitingPanel.add(new JLabel("Waiting List"), BorderLayout.NORTH);
        waitingPanel.add(new JScrollPane(waitingList), BorderLayout.CENTER);

        JPanel predPanel = new JPanel(new BorderLayout());
        predPanel.add(new JLabel("Prediction"), BorderLayout.NORTH);
        predictionArea.setEditable(false);
        predPanel.add(new JScrollPane(predictionArea), BorderLayout.CENTER);

        center.add(bookingPanel);
        center.add(waitingPanel);
        center.add(predPanel);

        JPanel actions = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField nameTf = new JTextField(currentUser.getUsername());
        nameTf.setToolTipText("Passenger name");
        JButton bookBtn = new JButton("Book Ticket");

        JTextField seatCancelTf = new JTextField();
        seatCancelTf.setToolTipText("Seat number to cancel");
        JButton cancelBtn = new JButton("Cancel Ticket");
        JButton undoBtn = new JButton("Undo Last Cancel");
        JButton refreshBtn = new JButton("Refresh");

        gbc.gridx = 0; gbc.gridy = 0; actions.add(new JLabel("Passenger"), gbc);
        gbc.gridx = 1; gbc.gridy = 0; actions.add(nameTf, gbc);
        gbc.gridx = 0; gbc.gridy = 1; actions.add(bookBtn, gbc);
        gbc.gridx = 0; gbc.gridy = 2; actions.add(new JLabel("Seat #"), gbc);
        gbc.gridx = 1; gbc.gridy = 2; actions.add(seatCancelTf, gbc);
        gbc.gridx = 0; gbc.gridy = 3; actions.add(cancelBtn, gbc);
        gbc.gridx = 1; gbc.gridy = 3; actions.add(undoBtn, gbc);
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2; actions.add(refreshBtn, gbc);

        root.add(center, BorderLayout.CENTER);
        root.add(actions, BorderLayout.SOUTH);

        bookBtn.addActionListener(e -> {
            String name = nameTf.getText().trim();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Enter a passenger name", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            bus.bookTicket(name);
            refreshData();
        });

        cancelBtn.addActionListener(e -> {
            try {
                int seat = Integer.parseInt(seatCancelTf.getText().trim());
                bus.cancelTicket(seat);
                refreshData();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Enter a valid seat number", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        undoBtn.addActionListener(e -> {
            bus.undoCancel();
            refreshData();
        });

        refreshBtn.addActionListener(e -> refreshData());

        setContentPane(root);
    }

    private void refreshData() {
        bookingModel.clear();
        for (String line : bus.getBookingLines()) {
            bookingModel.addElement(line);
        }
        waitingModel.clear();
        for (String line : bus.getWaitingListLines()) {
            waitingModel.addElement(line);
        }
        predictionArea.setText(bus.getPredictionReport());
    }
}
