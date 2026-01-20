package fluentshoppingcart;

import java.util.function.Function;

interface IDeliveryBuilder {
    IPaymentBuilder setPayment(Function<IPaymentBuilderStep1, Payment> paymentConfigurator);
}