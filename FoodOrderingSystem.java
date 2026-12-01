package scdlab7;


class OrderBuffer {

    private int order;
    private boolean available = false;

    // Synchronized method: only one thread accesses it at a time
    public synchronized void put(int newOrder)
            throws InterruptedException {

        while (available) {
            wait(); // Producer waits if buffer is full
        }

        order = newOrder;
        available = true;

        System.out.println("Order Created: " + order);

        notifyAll(); // Notify waiting threads
    }

    public synchronized int get()
            throws InterruptedException {

        while (!available) {
            wait(); // Consumer waits if buffer is empty
        }

        int receivedOrder = order;
        available = false;

        System.out.println("Order Received: " + receivedOrder);

        notifyAll();

        return receivedOrder;
    }
}

// Producer thread
class Producer extends Thread {

    private OrderBuffer buffer;

    Producer(OrderBuffer buffer) {
        this.buffer = buffer;
    }

    public void run() {
        try {
            for (int i = 1; i <= 5; i++) {

                buffer.put(i);

                // Pause for demonstration
                Thread.sleep(500);
            }

            // -1 means no more orders
            buffer.put(-1);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}

// Consumer thread
class Consumer extends Thread {

    private OrderBuffer buffer;

    Consumer(OrderBuffer buffer) {
        this.buffer = buffer;
    }

    public void run() {
        try {
            while (true) {

                int order = buffer.get();

                if (order == -1) {
                    break;
                }

                System.out.println(
                    "Processing Food Order: " + order
                );

                Thread.sleep(700);
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}

// Calculation thread
class BillCalculator extends Thread {

    public void run() {

        int price = 500;
        int quantity = 3;

        int total = price * quantity;

        System.out.println("Calculating Bill...");

        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return;
        }

        System.out.println("Total Bill: Rs. " + total);
    }
}

// Main class
public class FoodOrderingSystem {

    public static void main(String[] args) {

        OrderBuffer buffer = new OrderBuffer();

        Producer producer = new Producer(buffer);
        Consumer consumer = new Consumer(buffer);
        BillCalculator calculator = new BillCalculator();

        // Starting threads
        producer.start();
        consumer.start();
        calculator.start();

        try {

            // join() waits for thread completion
            producer.join();
            consumer.join();
            calculator.join();

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        System.out.println("All Tasks Completed!");
    }
}
