package fluentshoppingcart;

import java.util.function.Function;

interface IItemsBuilder {
    IItemsBuilder addItem(Function<IItemBuilderStep1, Item> itemConfigurator);
    ICheckoutBuilder checkout();
}