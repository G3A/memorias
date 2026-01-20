package fluentshoppingcart;

class ItemBuilder implements IItemBuilderStep1, IItemBuilderStep2, IItemBuilderStep3 {
    private final Item item;

    ItemBuilder() {
        this.item = new Item();
    }

    @Override
    public IItemBuilderStep2 withName(String name) {
        item.setName(name);
        return this;
    }

    @Override
    public IItemBuilderStep3 withPrice(double price) {
        item.setPrice(price);
        return this;
    }

    @Override
    public Item withQuantity(int quantity) {
        item.setQuantity(quantity);
        return item;
    }
}