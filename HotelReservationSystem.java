import java.io.*;
import java.nio.file.*;
import java.util.*;

public class HotelReservationSystem {
    enum Category {
        STANDARD(1500), DELUXE(2500), SUITE(5000);
        final int price;
        Category(int price) { this.price = price; }
    }
    record Room(int number, Category category) {}
    record Booking(int room, String guest, int nights, int amount) {}

    static final Path FILE = Path.of("bookings.csv");
    static final List<Room> rooms = new ArrayList<>();
    static final Map<Integer, Booking> bookings = new TreeMap<>(); // room number -> booking
    static final Scanner in = new Scanner(System.in);

    public static void main(String[] args) {
        for (int i = 101; i <= 105; i++) rooms.add(new Room(i, Category.STANDARD));
        for (int i = 201; i <= 203; i++) rooms.add(new Room(i, Category.DELUXE));
        for (int i = 301; i <= 302; i++) rooms.add(new Room(i, Category.SUITE));
        load();
        while (true) {
            System.out.print("\n1.Search 2.Book 3.Cancel 4.View bookings 5.Exit\nChoice: ");
            switch (in.nextLine().trim()) {
                case "1" -> search();
                case "2" -> book();
                case "3" -> cancel();
                case "4" -> {
                    if (bookings.isEmpty()) System.out.println("No bookings.");
                    bookings.values().forEach(b -> System.out.printf("Room %d | %s | %d night(s) | Rs.%d%n",
                            b.room(), b.guest(), b.nights(), b.amount()));
                }
                case "5" -> { return; }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    static String ask(String prompt) {
        System.out.print(prompt);
        return in.nextLine().trim();
    }

    static int askInt(String prompt) {
        try { return Integer.parseInt(ask(prompt)); }
        catch (NumberFormatException e) { return -1; }
    }

    static void search() {
        String c = ask("Category (STANDARD/DELUXE/SUITE or blank for all): ").toUpperCase();
        for (Room r : rooms)
            if (!bookings.containsKey(r.number()) && (c.isEmpty() || r.category().name().equals(c)))
                System.out.printf("Room %d  %-9s Rs.%d/night%n", r.number(), r.category(), r.category().price);
    }

    static void book() {
        int no = askInt("Room number: ");
        Room room = rooms.stream().filter(r -> r.number() == no).findFirst().orElse(null);
        if (room == null || bookings.containsKey(no)) { System.out.println("Room not available."); return; }
        String name = ask("Guest name: ").replace(",", " ");
        int nights = askInt("Nights (1-30): ");
        if (name.isBlank() || nights < 1 || nights > 30) { System.out.println("Invalid details."); return; }
        int amount = nights * room.category().price;
        System.out.println("Amount to pay: Rs." + amount);
        if (!ask("Simulate payment? (y/n): ").equalsIgnoreCase("y")) { System.out.println("Booking cancelled."); return; }
        bookings.put(no, new Booking(no, name, nights, amount));
        save();
        System.out.println("Payment successful. Room booked!");
    }

    static void cancel() {
        if (bookings.remove(askInt("Room number to cancel: ")) == null) System.out.println("No such booking.");
        else { save(); System.out.println("Reservation cancelled."); }
    }

    static void save() {
        List<String> lines = bookings.values().stream()
                .map(b -> b.room() + "," + b.guest() + "," + b.nights() + "," + b.amount()).toList();
        try { Files.write(FILE, lines); }
        catch (IOException e) { System.out.println("Save failed."); }
    }

    static void load() {
        if (!Files.exists(FILE)) return;
        try {
            for (String line : Files.readAllLines(FILE)) {
                String[] p = line.split(",");
                int no = Integer.parseInt(p[0]);
                bookings.put(no, new Booking(no, p[1], Integer.parseInt(p[2]), Integer.parseInt(p[3])));
            }
        } catch (IOException | RuntimeException e) { System.out.println("Could not load bookings."); }
    }
}
