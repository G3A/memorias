package fluentshoppingcart;

class DeliveryBuilder implements IDeliveryBuilderStep1, IDeliveryBuilderStep2 {
    private final Delivery delivery;

    DeliveryBuilder() {
        this.delivery = new Delivery();
    }

    @Override
    public IDeliveryBuilderStep2 withAddress(String address) {
        delivery.setAddress(address);
        return this;
    }

    @Override
    public Delivery withPostalCode(String code) {
        delivery.setPostalCode(code);
        return delivery;
    }
}