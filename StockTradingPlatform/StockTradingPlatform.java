import java.util.*;

class Stock {
    String name;
    double price;

    Stock(String name, double price) {
        this.name = name;
        this.price = price;
    }

    void updatePrice() {
        // Random price change between -5% and +5%
        double change = (Math.random() - 0.5) * 0.1;
        price += price * change;
        if (price < 1) price = 1; // Minimum price
    }

    @Override
    public String toString() {
        return name + " - Rs " + String.format("%.2f", price);
    }
}

class Portfolio {
    Map<String, Integer> holdings = new HashMap<>();
    Map<String, Double> avgBuyPrice = new HashMap<>(); // track average buy price

    boolean buy(String stockName, int qty, double pricePerShare) {
        holdings.put(stockName, holdings.getOrDefault(stockName, 0) + qty);

        // update average buy price
        if (avgBuyPrice.containsKey(stockName)) {
            int existingQty = holdings.get(stockName) - qty;
            double oldTotal = avgBuyPrice.get(stockName) * existingQty;
            double newTotal = pricePerShare * qty;
            avgBuyPrice.put(stockName, (oldTotal + newTotal) / (existingQty + qty));
        } else {
            avgBuyPrice.put(stockName, pricePerShare);
        }
        return true;
    }

    boolean sell(String stockName, int qty, double currentPrice) {
        if (holdings.containsKey(stockName) && holdings.get(stockName) >= qty) {
            double buyPrice = avgBuyPrice.getOrDefault(stockName, currentPrice);
            double totalSale = currentPrice * qty;
            double profitLoss = (currentPrice - buyPrice) * qty;

            holdings.put(stockName, holdings.get(stockName) - qty);
            if (holdings.get(stockName) == 0) {
                holdings.remove(stockName);
                avgBuyPrice.remove(stockName);
            }

            System.out.println("Sold " + qty + " shares of " + stockName);
            System.out.println("Transaction value: Rs " + String.format("%.2f", totalSale));
            if (profitLoss > 0) {
                System.out.println("Profit: Rs " + String.format("%.2f", profitLoss));
            } else if (profitLoss < 0) {
                System.out.println("Loss: Rs " + String.format("%.2f", -profitLoss));
            } else {
                System.out.println("No Profit, No Loss");
            }
            return true;
        } else {
            System.out.println("Not enough shares to sell!");
            return false;
        }
    }

    void showPortfolio(Map<String, Stock> market) {
        System.out.println("\nYour Portfolio:");
        if (holdings.isEmpty()) {
            System.out.println("No stocks owned.");
            return;
        }
        double totalValue = 0;
        for (var entry : holdings.entrySet()) {
            String stockName = entry.getKey();
            int qty = entry.getValue();
            double price = market.get(stockName).price;
            double value = qty * price;
            totalValue += value;
            System.out.println(stockName + " - " + qty + " shares - Rs " + String.format("%.2f", value) +
                    " (Avg Buy Price: Rs " + String.format("%.2f", avgBuyPrice.get(stockName)) + ")");
        }
        System.out.println("Total Portfolio Value: Rs " + String.format("%.2f", totalValue));
    }
}

class TradingPlatform {
    Map<String, Stock> market = new HashMap<>();
    Portfolio portfolio = new Portfolio();

    TradingPlatform() {
        market.put("TCS", new Stock("TCS", 3500));
        market.put("INFY", new Stock("INFY", 1500));
        market.put("RELIANCE", new Stock("RELIANCE", 2500));
    }

    void displayMarket() {
        System.out.println("\nCurrent Market Prices:");
        for (Stock stock : market.values()) {
            System.out.println(stock);
        }
    }

    void updateMarketPrices() {
        for (Stock stock : market.values()) {
            stock.updatePrice();
        }
    }

    void buyStock(Scanner sc) {
        System.out.print("Enter stock name to buy: ");
        String name = sc.next().toUpperCase();
        if (!market.containsKey(name)) {
            System.out.println("Stock not found!");
            return;
        }
        System.out.print("Enter quantity: ");
        int qty = sc.nextInt();

        double totalCost = market.get(name).price * qty;
        System.out.println("Total cost: Rs " + String.format("%.2f", totalCost));
        System.out.print("Confirm purchase? (yes/no): ");
        String confirm = sc.next().toLowerCase();

        if (confirm.equals("yes")) {
            portfolio.buy(name, qty, market.get(name).price);
            System.out.println("Bought " + qty + " shares of " + name);
        } else {
            System.out.println("Purchase cancelled.");
        }
    }

    void sellStock(Scanner sc) {
        System.out.print("Enter stock name to sell: ");
        String name = sc.next().toUpperCase();
        if (!market.containsKey(name)) {
            System.out.println("Stock not found!");
            return;
        }
        System.out.print("Enter quantity: ");
        int qty = sc.nextInt();
        portfolio.sell(name, qty, market.get(name).price);
    }
}

public class StockTradingPlatform {
    public static void main(String[] args) {
        TradingPlatform platform = new TradingPlatform();
        Scanner sc = new Scanner(System.in);

        while (true) {
            platform.updateMarketPrices();
            System.out.println("\n=== STOCK TRADING PLATFORM ===");
            System.out.println("1. View Market Prices");
            System.out.println("2. Buy Stock");
            System.out.println("3. Sell Stock");
            System.out.println("4. View Portfolio");
            System.out.println("5. Exit");
            System.out.print("Enter choice: ");
            int choice = sc.nextInt();

            switch (choice) {
                case 1 -> platform.displayMarket();
                case 2 -> platform.buyStock(sc);
                case 3 -> platform.sellStock(sc);
                case 4 -> platform.portfolio.showPortfolio(platform.market);
                case 5 -> {
                    System.out.println("Exiting... Thank you!");
                    return;
                }
                default -> System.out.println("Invalid choice!");
            }
        }
    }
}
