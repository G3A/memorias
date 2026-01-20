package fluentshoppingcart;

public class Program {
    public static void main(String[] args) {
        ShoppingCart cart = ShoppingCart.create()
            .forClient("Juan Pérez")
            .addItem(i -> i.withName("Producto 1").withPrice(100).withQuantity(1))
            .addItem(i -> i.withName("producto 2").withPrice(250).withQuantity(2))
            .addItem(i -> i.withName("un nombre").withPrice(200).withQuantity(1))
            .checkout()
            .setDelivery(d -> d.withAddress("direccion 1").withPostalCode("123"))
            .setPayment(p -> p.withName("visa").withSecurityCode("123"))
            .process();
        System.out.println(cart.getTotal());


    }
}