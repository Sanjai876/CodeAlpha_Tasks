import java.io.*;
import java.util.*;

public class StockTradingPlatform {
    static class Stock {
        final String symbol;
        double price;
        Stock(String symbol, double price) { this.symbol = symbol; this.price = price; }
        void tick(Random r) { price *= 1 + (r.nextDouble() - 0.5) * 0.1; } // up to +/-5%
    }

    static class User implements Serializable {
        double cash = 100000;
        final Map<String, Integer> holdings = new TreeMap<>();
        final List<String> transactions = new ArrayList<>();
        final List<Double> history = new ArrayList<>();
    }

    static final File FILE = new File("portfolio.dat");
    static final Map<String, Stock> market = new LinkedHashMap<>();
    static final Scanner in = new Scanner(System.in);
    static User user = new User();

    public static void main(String[] args) {
        for (Stock s : new Stock[]{new Stock("TCS", 3500), new Stock("INFY", 1500),
                new Stock("RELI", 2800), new Stock("HDFC", 1650)}) market.put(s.symbol, s);
        load();
        Random r = new Random();
        while (true) {
            System.out.print("\n1.Market 2.Buy 3.Sell 4.Portfolio 5.History 6.Exit\nChoice: ");
            switch (in.nextLine().trim()) {
                case "1" -> {
                    market.values().forEach(s -> s.tick(r));
                    market.values().forEach(s -> System.out.printf("%-6s %10.2f%n", s.symbol, s.price));
                }
                case "2" -> trade(true);
                case "3" -> trade(false);
                case "4" -> portfolio();
                case "5" -> {
                    user.transactions.forEach(System.out::println);
                    System.out.println("Portfolio value after each trade:");
                    user.history.forEach(v -> System.out.printf("  %.2f%n", v));
                }
                case "6" -> { save(); return; }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    static void trade(boolean buy) {
        System.out.print("Symbol: ");
        Stock s = market.get(in.nextLine().trim().toUpperCase());
        if (s == null) { System.out.println("Unknown symbol."); return; }
        System.out.print("Quantity: ");
        int q;
        try { q = Integer.parseInt(in.nextLine().trim()); }
        catch (NumberFormatException e) { System.out.println("Invalid quantity."); return; }
        int owned = user.holdings.getOrDefault(s.symbol, 0);
        double cost = q * s.price;
        if (q <= 0) { System.out.println("Quantity must be positive."); return; }
        if (buy && cost > user.cash) { System.out.println("Not enough cash."); return; }
        if (!buy && q > owned) { System.out.println("Not enough shares."); return; }
        user.cash += buy ? -cost : cost;
        int left = owned + (buy ? q : -q);
        if (left == 0) user.holdings.remove(s.symbol);
        else user.holdings.put(s.symbol, left);
        user.transactions.add(String.format("%s %d %s @ %.2f", buy ? "BUY" : "SELL", q, s.symbol, s.price));
        user.history.add(totalValue());
        save();
        System.out.println("Done.");
    }

    static double totalValue() {
        double v = user.cash;
        for (var e : user.holdings.entrySet()) v += e.getValue() * market.get(e.getKey()).price;
        return v;
    }

    static void portfolio() {
        System.out.printf("Cash: %.2f%n", user.cash);
        user.holdings.forEach((k, q) -> System.out.printf("%-6s qty %d  value %.2f%n", k, q, q * market.get(k).price));
        System.out.printf("Total: %.2f  Profit/Loss: %.2f%n", totalValue(), totalValue() - 100000);
    }

    static void save() {
        try (var out = new ObjectOutputStream(new FileOutputStream(FILE))) { out.writeObject(user); }
        catch (IOException e) { System.out.println("Save failed: " + e.getMessage()); }
    }

    static void load() {
        if (!FILE.exists()) return;
        try (var i = new ObjectInputStream(new FileInputStream(FILE))) { user = (User) i.readObject(); }
        catch (IOException | ClassNotFoundException e) { System.out.println("Could not load saved data."); }
    }
}
