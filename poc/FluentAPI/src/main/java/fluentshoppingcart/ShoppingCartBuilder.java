package fluentshoppingcart;

import java.util.function.Function;

class ShoppingCartBuilder implements IClientBuilder, IItemsBuilder, IDeliveryBuilder, IPaymentBuilder, ICheckoutBuilder {
    private final ShoppingCart cart;

    ShoppingCartBuilder() {
        this.cart = new ShoppingCart();
    }

    @Override
    public IItemsBuilder addItem(Function<IItemBuilderStep1, Item> itemConfigurator) {
        Item item = itemConfigurator.apply(new ItemBuilder());
        cart.addItem(item);
        return this;
    }

    @Override
    public ICheckoutBuilder checkout() {
        return this;
    }

    @Override
    public IPaymentBuilder setPayment(Function<IPaymentBuilderStep1, Payment> paymentConfigurator) {
        cart.setPayment(paymentConfigurator.apply(new PaymentBuilder()));
        return this;
    }

    @Override
    public ShoppingCart process() {
        return cart;
    }

    @Override
    public IDeliveryBuilder setDelivery(Function<IDeliveryBuilderStep1, Delivery> deliveryConfigurator) {
        cart.setDelivery(deliveryConfigurator.apply(new DeliveryBuilder()));
        return this;
    }

    @Override
    public IItemsBuilder forClient(String name) {
        cart.setClient(new Client(name));
        return this;
    }
}