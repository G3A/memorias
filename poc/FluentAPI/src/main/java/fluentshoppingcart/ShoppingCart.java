package fluentshoppingcart;

import java.util.ArrayList;

class ShoppingCart {
    private final java.time.LocalDateTime dateCreated;
    private final ArrayList<Item> items;
    private Delivery delivery;
    private Payment payment;
    private Client client;

    ShoppingCart() {
        this.dateCreated = java.time.LocalDateTime.now();
        this.items = new ArrayList<>();
    }

    public static IClientBuilder create() {
        return new ShoppingCartBuilder();
    }

    void addItem(Item item) {
        items.add(item);
    }

    public double getTotal() {
        double total = 0;
        for (Item item : items) {
            total += item.getPrice() * item.getQuantity();
        }
        return total;
    }

    public Delivery getDelivery() {
        return delivery;
    }

    public void setDelivery(Delivery delivery) {
        this.delivery = delivery;
    }

    public Payment getPayment() {
        return payment;
    }

    public void setPayment(Payment payment) {
        this.payment = payment;
    }

    public Client getClient() {
        return client;
    }

    public void setClient(Client client) {
        this.client = client;
    }

    public java.time.LocalDateTime getDateCreated() {
        return dateCreated;
    }
}