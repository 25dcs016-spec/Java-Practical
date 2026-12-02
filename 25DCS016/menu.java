
final class Menu {

    private Menu() {
    }

    static int price(String item) throws ItemUnavailableException {
        switch (item) {
            case "Pizza":
                return 300;
            case "Pasta":
                return 250;
            case "Soup":
                return 150;
            default:
                throw new ItemUnavailableException(item);
        }
    }
}

class ItemUnavailableException extends Exception {

    ItemUnavailableException(String item) {
        super(item + " is not on the menu");
    }
}

class DaySales {

    private int billC;
    private int total;

    synchronized int issueBill(int amt) {
        billC++;
        total += amt;
        return billC;
    }

    synchronized int getBillCount() {
        return billC;
    }

    synchronized int getTotal() {
        return total;
    }
}

abstract class Counter implements Runnable {

    private final String name;
    private final String[] items;
    private final DaySales day;
    private int bills;
    private int rej;
    private int amnt;

    Counter(String name, String[] items, DaySales daySales) {
        this.name = name;
        this.items = items;
        this.day = daySales;
    }

    abstract int extraCharge();

    public void run() {
        for (String item : items) {
            try {
                int price = Menu.price(item) + extraCharge();
                Thread.sleep(50);
                int billNumber = day.issueBill(price);
                bills++;
                amnt += price;
                System.out.println(String.format("B%02d", billNumber)
                        + " " + name + " " + item + " Rs. " + price);
            } catch (ItemUnavailableException exception) {
                rej++;
                System.out.println(name + " rejected: " + exception.getMessage());
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    String getName() {
        return name;
    }

    int getBills() {
        return bills;
    }

    int getRejected() {
        return rej;
    }

    int getAmount() {
        return amnt;
    }
}

class DineInCounter extends Counter {

    DineInCounter(String[] items, DaySales daySales) {
        super("Dine-in", items, daySales);
    }

    int extraCharge() {
        return 20;
    }
}

class OnlineCounter extends Counter {

    OnlineCounter(String[] items, DaySales daySales) {
        super("Online", items, daySales);
    }

    int extraCharge() {
        return 40;
    }
}

public class menu {

    public static void main(String[] args) {
        DaySales daySales = new DaySales();
        String[] dineInItems = {"Pizza", "Soup", "Sushi", "Pasta"};
        String[] onlineItems = {"Soup", "Pasta", "Burger", "Pizza"};

        Counter[] counters = {
            new DineInCounter(dineInItems, daySales),
            new OnlineCounter(onlineItems, daySales)
        };

        Thread[] th = new Thread[counters.length];
        for (int i = 0; i < counters.length; i++) {
            th[i] = new Thread(counters[i], counters[i].getName());
            th[i].start();
        }

        for (Thread thread : th) {
            try {
                thread.join();
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
            }
        }

        System.out.println("----- Day summary -----");
        int tr = 0;
        for (Counter counter : counters) {
            tr += counter.getRejected();
            System.out.println(counter.getName() + ": " + counter.getBills()
                    + " bill(s), " + counter.getRejected()
                    + " rejected, Rs. " + counter.getAmount());
        }
        System.out.println("Total bills: " + daySales.getBillCount());
        System.out.println("Rejected: " + tr);
        System.out.println("Day total: Rs. " + daySales.getTotal());
    }
} 