import java.util.*;

// -------------------- PASSENGER CLASS --------------------
class Passenger {
    String name;
    int seatNo;
    String pickup;
    String drop;
    String journeyDate;
    String journeyTime;
    Passenger next;

    Passenger(String name, int seatNo, String pickup, String drop, String date, String time) {
        this.name = name;
        this.seatNo = seatNo;
        this.pickup = pickup;
        this.drop = drop;
        this.journeyDate = date;
        this.journeyTime = time;
        this.next = null;
    }
}

// -------------------- SNACK ORDER CLASS --------------------
class SnackOrder {
    List<String> snacks;
    List<String> drinks;

    SnackOrder() {
        snacks = new ArrayList<>();
        drinks = new ArrayList<>();
    }

    void addSnack(String item) {
        snacks.add(item);
    }

    void addDrink(String drink) {
        drinks.add(drink);
    }

    void displayOrder() {
        System.out.println("  🍿 Snacks: " + (snacks.isEmpty() ? "None" : snacks));
        System.out.println("  🥤 Drinks: " + (drinks.isEmpty() ? "None" : drinks));
    }
}

// -------------------- BUS CLASS --------------------
class Bus {
    String busName;
    String busType; // Normal or Luxury
    private Passenger head = null;
    private Queue<String> waitingList;
    private Stack<Passenger> cancelHistory;
    private final int MAX_SEATS;

    private int totalIssuedSeats = 0;
    private PriorityQueue<Integer> availableSeats;

    private List<Long> bookingTimes;
    private List<Long> cancelTimes;

    private Map<Integer, SnackOrder> snackOrders;

    Bus(String name, String type, int maxSeats) {
        this.busName = name;
        this.busType = type;
        this.MAX_SEATS = maxSeats;
        waitingList = new LinkedList<>();
        cancelHistory = new Stack<>();
        bookingTimes = new ArrayList<>();
        cancelTimes = new ArrayList<>();
        snackOrders = new HashMap<>();
        availableSeats = new PriorityQueue<>();
    }

    // ---------------- BOOKING SYSTEM ----------------
    void bookTicket(String name, String pickup, String drop, String date, String time) {
        int currentBookings = countPassengers();

        if (currentBookings < MAX_SEATS) {
            int seatNo;
            if (!availableSeats.isEmpty()) {
                seatNo = availableSeats.poll();
            } else {
                seatNo = ++totalIssuedSeats;
            }

            Passenger newPassenger = new Passenger(name, seatNo, pickup, drop, date, time);
            addPassenger(newPassenger);
            bookingTimes.add(System.currentTimeMillis());

            System.out.println("✅ Ticket booked for " + name + " | Seat No: " + seatNo);
            System.out.println("   🚌 Bus: " + busName + " (" + busType + ")");
            System.out.println("   🏁 Route: " + pickup + " → " + drop);
            System.out.println("   📅 Date: " + date + " | ⏰ Time: " + time);
        } else {
            waitingList.add(name);
            System.out.println("⏳ No seats available! " + name + " added to waiting list for " + busName);
        }
    }

    private void addPassenger(Passenger newP) {
        if (head == null) head = newP;
        else {
            Passenger temp = head;
            while (temp.next != null) temp = temp.next;
            temp.next = newP;
        }
    }

    private int countPassengers() {
        Passenger temp = head;
        int count = 0;
        while (temp != null) {
            count++;
            temp = temp.next;
        }
        return count;
    }

    // ---------------- CANCEL SYSTEM ----------------
    void cancelTicket(int seatNo) {
        if (head == null) {
            System.out.println("❌ No bookings found.");
            return;
        }

        Passenger temp = head, prev = null;
        while (temp != null && temp.seatNo != seatNo) {
            prev = temp;
            temp = temp.next;
        }

        if (temp == null) {
            System.out.println("❌ Seat not found.");
            return;
        }

        if (prev == null) head = temp.next;
        else prev.next = temp.next;

        cancelHistory.push(temp);
        cancelTimes.add(System.currentTimeMillis());
        snackOrders.remove(temp.seatNo);
        availableSeats.add(temp.seatNo);

        System.out.println("🚫 Ticket canceled for " + temp.name + " | Seat No: " + temp.seatNo);
        System.out.println("   🚌 Bus: " + busName + " (" + busType + ")");

        if (!waitingList.isEmpty()) {
            String nextPassenger = waitingList.poll();
            Scanner sc = new Scanner(System.in);
            System.out.println("🆕 " + nextPassenger + " from waiting list, please enter details:");
            System.out.print("Enter pickup: ");
            String pickup = sc.nextLine();
            System.out.print("Enter drop: ");
            String drop = sc.nextLine();
            System.out.print("Enter date (DD-MM-YYYY): ");
            String date = sc.nextLine();
            System.out.print("Enter time (HH:MM AM/PM): ");
            String time = sc.nextLine();
            bookTicket(nextPassenger, pickup, drop, date, time);
        }
    }

    // ---------------- UNDO CANCEL FUNCTION ----------------
    void undoCancel() {
        if (cancelHistory.isEmpty()) {
            System.out.println("❌ Nothing to undo.");
            return;
        }
        Passenger lastCanceled = cancelHistory.pop();
        bookTicket(lastCanceled.name, lastCanceled.pickup, lastCanceled.drop,
                   lastCanceled.journeyDate, lastCanceled.journeyTime);
        System.out.println("↩️ Undo successful: Rebooked for " + lastCanceled.name);
    }

    // ---------------- SNACK ORDER FUNCTION ----------------
    void orderSnacks() {
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter seat number to order snacks for: ");
        int seatNo = sc.nextInt();
        sc.nextLine();

        Passenger temp = head;
        while (temp != null && temp.seatNo != seatNo)
            temp = temp.next;

        if (temp == null) {
            System.out.println("❌ No passenger found for this seat.");
            return;
        }

        SnackOrder order = new SnackOrder();

        String[] snacksMenu = {"Chips", "Sandwich", "Samosa", "Biscuit"};
        System.out.println("\n🍿 Available Snacks:");
        for (int i = 0; i < snacksMenu.length; i++)
            System.out.println((i + 1) + ". " + snacksMenu[i]);
        System.out.println("0. Done selecting snacks");

        while (true) {
            System.out.print("Select snack number: ");
            int choice = sc.nextInt();
            if (choice == 0) break;
            if (choice >= 1 && choice <= snacksMenu.length) {
                order.addSnack(snacksMenu[choice - 1]);
                System.out.println("✅ Added: " + snacksMenu[choice - 1]);
            } else System.out.println("❌ Invalid choice.");
        }

        String[] drinksMenu = {"Water", "Coke", "Sprite", "Coffee"};
        System.out.println("\n🥤 Available Drinks:");
        for (int i = 0; i < drinksMenu.length; i++)
            System.out.println((i + 1) + ". " + drinksMenu[i]);
        System.out.println("0. Done selecting drinks");

        while (true) {
            System.out.print("Select drink number: ");
            int choice = sc.nextInt();
            if (choice == 0) break;
            if (choice >= 1 && choice <= drinksMenu.length) {
                order.addDrink(drinksMenu[choice - 1]);
                System.out.println("✅ Added: " + drinksMenu[choice - 1]);
            } else System.out.println("❌ Invalid choice.");
        }

        snackOrders.put(seatNo, order);
        System.out.println("✅ Order placed successfully for Seat " + seatNo);
    }

    // ---------------- DISPLAY FUNCTIONS ----------------
    void displayBookings() {
        System.out.println("\n📋 Bookings for " + busName + " (" + busType + "):");
        Passenger temp = head;
        if (temp == null) {
            System.out.println("No confirmed bookings.");
            return;
        }
        while (temp != null) {
            System.out.println("Seat " + temp.seatNo + ": " + temp.name +
                               " | " + temp.pickup + " → " + temp.drop +
                               " | 📅 " + temp.journeyDate + " ⏰ " + temp.journeyTime);
            if (snackOrders.containsKey(temp.seatNo)) {
                System.out.println("   🍽️ Order Details:");
                snackOrders.get(temp.seatNo).displayOrder();
            }
            temp = temp.next;
        }
    }

    void displayWaitingList() {
        System.out.println("\n🕒 Waiting List for " + busName + ":");
        if (waitingList.isEmpty()) System.out.println("No one waiting.");
        else for (String name : waitingList) System.out.println(name);
    }
}

// -------------------- MAIN SYSTEM --------------------
public class busManagementSystem {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        List<Bus> buses = new ArrayList<>();

        System.out.println("Welcome to 🚍 BUS MANAGEMENT SYSTEM");

        while (true) {
            System.out.println("\nSelect mode:");
            System.out.println("1. Admin Mode");
            System.out.println("2. User Mode");
            System.out.println("3. Exit");
            System.out.print("Enter choice: ");
            int mode = sc.nextInt();
            sc.nextLine();

            // ---------------- ADMIN MODE ----------------
            if (mode == 1) {
                System.out.print("Enter Admin Password: ");
                String pass = sc.nextLine();
                if (!pass.equals("admin123")) {
                    System.out.println("❌ Incorrect password. Returning to main menu...");
                    continue;
                }
                System.out.println("✅ Logged in as ADMIN");

                while (true) {
                    System.out.println("\n--- ADMIN MENU ---");
                    System.out.println("1. Add New Bus");
                    System.out.println("2. View All Buses");
                    System.out.println("3. Exit Admin Mode");
                    System.out.print("Enter choice: ");
                    int ch = sc.nextInt();
                    sc.nextLine();

                    switch (ch) {
                        case 1 -> {
                            System.out.print("Enter Bus Name: ");
                            String name = sc.nextLine();
                            System.out.print("Enter Bus Type (Normal/Luxury): ");
                            String type = sc.nextLine().trim();

                            // ✅ Validation added
                            if (!type.equalsIgnoreCase("Normal") && !type.equalsIgnoreCase("Luxury")) {
                                System.out.println("❌ Invalid bus type! Please enter only 'Normal' or 'Luxury'.");
                                break;
                            }

                            int seats = type.equalsIgnoreCase("Luxury") ? 10 : 20;
                            buses.add(new Bus(name, type, seats));
                            System.out.println("✅ " + type + " Bus '" + name + "' added with " + seats + " seats!");
                        }
                        case 2 -> {
                            if (buses.isEmpty()) System.out.println("No buses available.");
                            else {
                                System.out.println("\n🚌 Current Buses:");
                                for (int i = 0; i < buses.size(); i++) {
                                    System.out.println((i + 1) + ". " + buses.get(i).busName + " (" + buses.get(i).busType + ")");
                                }
                            }
                        }
                        case 3 -> {
                            System.out.println("👋 Exiting Admin Mode...");
                            break;
                        }
                        default -> System.out.println("❌ Invalid choice.");
                    }
                    if (ch == 3) break;
                }
            }

            // ---------------- USER MODE ----------------
            else if (mode == 2) {
                if (buses.isEmpty()) {
                    System.out.println("❌ No buses available. Please ask admin to add buses first.");
                    continue;
                }

                while (true) {
                    System.out.println("\nAvailable Buses:");
                    for (int i = 0; i < buses.size(); i++)
                        System.out.println((i + 1) + ". " + buses.get(i).busName + " (" + buses.get(i).busType + ")");
                    System.out.print("Select bus number (0 to Exit): ");
                    int busChoice = sc.nextInt();
                    sc.nextLine();

                    if (busChoice == 0) break;
                    if (busChoice < 1 || busChoice > buses.size()) {
                        System.out.println("❌ Invalid bus number.");
                        continue;
                    }

                    Bus bus = buses.get(busChoice - 1);

                    while (true) {
                        System.out.println("\n--- USER MENU for " + bus.busName + " ---");
                        System.out.println("1. Book Ticket");
                        System.out.println("2. Cancel Ticket");
                        System.out.println("3. Undo Last Cancel");
                        System.out.println("4. Show Bookings");
                        System.out.println("5. Show Waiting List");
                        System.out.println("6. Order Snacks & Drinks 🍿🥤");
                        System.out.println("7. Exit this Bus");
                        System.out.print("Enter choice: ");
                        int ch = sc.nextInt();
                        sc.nextLine();

                        switch (ch) {
                            case 1 -> {
                                System.out.print("Enter passenger name: ");
                                String name = sc.nextLine();
                                System.out.print("Enter pickup: ");
                                String pickup = sc.nextLine();
                                System.out.print("Enter drop: ");
                                String drop = sc.nextLine();
                                System.out.print("Enter date (DD-MM-YYYY): ");
                                String date = sc.nextLine();
                                System.out.print("Enter time (HH:MM AM/PM): ");
                                String time = sc.nextLine();
                                bus.bookTicket(name, pickup, drop, date, time);
                            }
                            case 2 -> {
                                System.out.print("Enter seat number to cancel: ");
                                bus.cancelTicket(sc.nextInt());
                            }
                            case 3 -> bus.undoCancel();
                            case 4 -> bus.displayBookings();
                            case 5 -> bus.displayWaitingList();
                            case 6 -> bus.orderSnacks();
                            case 7 -> {
                                System.out.println("🚪 Exiting " + bus.busName + "...");
                                break;
                            }
                            default -> System.out.println("❌ Invalid choice.");
                        }
                        if (ch == 7) break;
                    }
                }
            }

            // ---------------- EXIT PROGRAM ----------------
            else if (mode == 3) {
                System.out.println("👋 Thank you for using Bus Management System!");
                break;
            }

            else {
                System.out.println("❌ Invalid mode. Try again.");
            }
        }

        sc.close();
    }
}
