package fluentshoppingcart;

class PaymentBuilder implements IPaymentBuilderStep1, IPaymentBuilderStep2 {
    private final Payment payment;

    PaymentBuilder() {
        this.payment = new Payment();
    }

    @Override
    public IPaymentBuilderStep2 withName(String name) {
        payment.setName(name);
        return this;
    }

    @Override
    public Payment withSecurityCode(String code) {
        payment.setSecurityCode(code);
        return payment;
    }
}