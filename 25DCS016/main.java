
public class main {

    final class Menu {

        private Menu() {
        }

        public static int price(String item) throws ItemUnavailableException {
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

    static class ItemUnavailableException extends Exception {

        ItemUnavailableException(String item) {
            super(item + " not in menu.");
        }
    }

    static class DaySales {

        private int billc;
        private int total;

        public synchronized int issueBill(int amount) {
            billc++;
            total += amount;
            return billc;
        }

        public synchronized int getBillCount() {
            return billc;
        }

        public synchronized int getTotal() {
            return total;
        }
    }

    static abstract class Counter implements Runnable {

        private final String name;
        private final String[] items;
        private final DaySales sales;
        private int b;
        private int rej;
        private int amt;

        Counter(String name, String[] items, DaySales sales) {
            this.name = name;
            this.items = items;
            this.sales = sales;
        }

        protected abstract int extraCharge();

        public void run() {
            for (String item : items) {
                try {
                    int price = Menu.price(item) + extraCharge();
                    Thread.sleep(50);
                    int billNumber = sales.issueBill(price);
                    b++;
                    amt += price;
                    System.out.printf("B%02d %s %s Rs. %d%n", billNumber, name, item, price);
                } catch (ItemUnavailableException e) {
                    rej++;
                    System.out.println(name + " rejected: " + e.getMessage());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
        }

        public String getName() {
            return name;
        }

        public int getBills() {
            return b;
        }

        public int getRejected() {
            return rej;
        }

        public int getAmount() {
            return amt;
        }
    }

    static class DineInCounter extends Counter {

        DineInCounter(String[] items, DaySales sales) {
            super("Dine-in", items, sales);
        }

        protected int extraCharge() {
            return 20;
        }
    }

    static class OnlineCounter extends Counter {

        OnlineCounter(String[] items, DaySales sales) {
            super("Online", items, sales);
        }

        protected int extraCharge() {
            return 40;
        }
    }

    static class Main {

        public static void main(String[] args) throws InterruptedException {
            DaySales s = new DaySales();
            Counter[] counters = {
                new DineInCounter(new String[]{"Pizza", "Soup", "Sushi", "Pasta"}, s),
                new OnlineCounter(new String[]{"Soup", "Pasta", "Burger", "Pizza"}, s)
            };
            Thread[] thd = new Thread[counters.length];

            for (int i = 0; i < counters.length; i++) {
                thd[i] = new Thread(counters[i], counters[i].getName());
                thd[i].start();
            }

            for (Thread thread : thd) {
                thread.join();
            }

            int rejected = 0;
            System.out.println("---- Day summary ----");
            for (Counter counter : counters) {
                System.out.printf("%s: %d bill, %d rejected, Rs. %d%n",
                        counter.getName(), counter.getBills(), counter.getRejected(), counter.getAmount());
                rejected += counter.getRejected();
            }
            System.out.println("Total bills: " + s.getBillCount());
            System.out.println("Rejected: " + rejected);
            System.out.println("Day total: Rs. " + s.getTotal());
        }
    }

    public static void main(String[] args) throws InterruptedException {
        Main.main(args);
    }
}
