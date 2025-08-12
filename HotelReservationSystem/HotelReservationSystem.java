import java.io.*;
import java.util.*;

class Room {
    String roomType;
    int roomNumber;
    boolean isBooked;

    Room(String roomType, int roomNumber) {
        this.roomType = roomType;
        this.roomNumber = roomNumber;
        this.isBooked = false;
    }
}

class Booking {
    String guestName;
    String roomType;
    int roomNumber;
    String paymentStatus;

    Booking(String guestName, String roomType, int roomNumber, String paymentStatus) {
        this.guestName = guestName;
        this.roomType = roomType;
        this.roomNumber = roomNumber;
        this.paymentStatus = paymentStatus;
    }

    @Override
    public String toString() {
        return guestName + "," + roomType + "," + roomNumber + "," + paymentStatus;
    }
}

public class HotelReservationSystem {
    static List<Room> rooms = new ArrayList<>();
    static List<Booking> bookings = new ArrayList<>();
    static final String BOOKING_FILE = "bookings.txt";

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        initializeRooms();
        loadBookings();

        int choice;
        do {
            System.out.println("\n=== Hotel Reservation System ===");
            System.out.println("1. View Available Rooms");
            System.out.println("2. Book Room");
            System.out.println("3. Cancel Booking");
            System.out.println("4. View All Bookings");
            System.out.println("5. Exit");
            System.out.print("Enter choice: ");
            choice = scanner.nextInt();
            scanner.nextLine(); // consume newline

            switch (choice) {
                case 1 -> viewAvailableRooms();
                case 2 -> bookRoom(scanner);
                case 3 -> cancelBooking(scanner);
                case 4 -> viewBookings();
                case 5 -> System.out.println("Exiting system. Thank you!");
                default -> System.out.println("Invalid choice. Try again.");
            }
        } while (choice != 5);

        scanner.close();
    }

    static void initializeRooms() {
        for (int i = 1; i <= 5; i++) rooms.add(new Room("Standard", 100 + i));
        for (int i = 1; i <= 3; i++) rooms.add(new Room("Deluxe", 200 + i));
        for (int i = 1; i <= 2; i++) rooms.add(new Room("Suite", 300 + i));
    }

    static void viewAvailableRooms() {
        System.out.println("\n--- Available Rooms ---");
        for (Room room : rooms) {
            if (!room.isBooked) {
                System.out.println(room.roomType + " - Room No: " + room.roomNumber);
            }
        }
    }

    static void bookRoom(Scanner scanner) {
        System.out.print("\nEnter guest name: ");
        String name = scanner.nextLine();

        System.out.print("Enter room type (Standard/Deluxe/Suite): ");
        String type = scanner.nextLine().trim();

        int price;
        switch (type.toLowerCase()) {
            case "standard" -> price = 1000;
            case "deluxe" -> price = 2000;
            case "suite" -> price = 3000;
            default -> {
                System.out.println("Invalid room type entered.");
                return;
            }
        }

        Room availableRoom = null;
        for (Room room : rooms) {
            if (room.roomType.equalsIgnoreCase(type) && !room.isBooked) {
                availableRoom = room;
                break;
            }
        }

        if (availableRoom == null) {
            System.out.println("No available rooms of type " + type + ".");
            return;
        }

        System.out.println("Room available: Room No " + availableRoom.roomNumber + ", Price: Rs" + price);
        System.out.print("Enter payment amount: Rs");
        double payment = scanner.nextDouble();
        scanner.nextLine(); // consume newline

        if (payment < price) {
            System.out.println("Insufficient payment. Booking failed.");
            return;
        }

        double change = payment - price;
        availableRoom.isBooked = true;
        Booking booking = new Booking(name, type, availableRoom.roomNumber, "Paid Rs" + payment);
        bookings.add(booking);
        saveBookingToFile(booking);

        System.out.println("Booking successful for " + name + "! Room No: " + availableRoom.roomNumber);
        if (change > 0) {
            System.out.printf("Change returned: Rs%.2f\n", change);
        }
    }

    static void cancelBooking(Scanner scanner) {
        System.out.print("\nEnter guest name to cancel booking: ");
        String name = scanner.nextLine();
        Booking toRemove = null;

        for (Booking b : bookings) {
            if (b.guestName.equalsIgnoreCase(name)) {
                toRemove = b;
                break;
            }
        }

        if (toRemove != null) {
            bookings.remove(toRemove);
            for (Room r : rooms) {
                if (r.roomNumber == toRemove.roomNumber) {
                    r.isBooked = false;
                    break;
                }
            }
            saveAllBookingsToFile();
            System.out.println("Booking canceled for " + name);
        } else {
            System.out.println("No booking found under that name.");
        }
    }

    static void viewBookings() {
        System.out.println("\n--- All Bookings ---");
        for (Booking b : bookings) {
            System.out.println("Name: " + b.guestName + ", Room: " + b.roomType + " " + b.roomNumber + ", Payment: " + b.paymentStatus);
        }
    }

    static void saveBookingToFile(Booking booking) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(BOOKING_FILE, true))) {
            writer.write(booking.toString());
            writer.newLine();
        } catch (IOException e) {
            System.out.println("Error saving booking: " + e.getMessage());
        }
    }

    static void saveAllBookingsToFile() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(BOOKING_FILE))) {
            for (Booking b : bookings) {
                writer.write(b.toString());
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving bookings: " + e.getMessage());
        }
    }

    static void loadBookings() {
        File file = new File(BOOKING_FILE);
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;

            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                Booking b = new Booking(parts[0], parts[1], Integer.parseInt(parts[2]), parts[3]);
                bookings.add(b);

                for (Room r : rooms) {
                    if (r.roomNumber == b.roomNumber) {
                        r.isBooked = true;
                        break;
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading bookings: " + e.getMessage());
        }
    }
}
