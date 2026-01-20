package fluentshoppingcart;

import java.util.function.Function;

interface ICheckoutBuilder {
    IDeliveryBuilder setDelivery(Function<IDeliveryBuilderStep1, Delivery> deliveryConfigurator);
}