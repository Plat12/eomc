package net.plat12.essenceofminecraft.util.container;

import net.neoforged.neoforge.transfer.DelegatingResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import java.util.function.Predicate;

public class RestrictedItemHandler extends DelegatingResourceHandler<ItemResource> {
    private final Predicate<ItemResource> insertable;
    private final Predicate<ItemResource> extractable;

    public RestrictedItemHandler(ResourceHandler<ItemResource> delegate, Predicate<ItemResource> insertable,
                                 Predicate<ItemResource> extractable) {
        super(delegate);
        this.insertable = insertable;
        this.extractable = extractable;
    }

    @Override
    public boolean isValid(int index, ItemResource resource) {
        return super.isValid(index, resource) && (resource.isEmpty() || insertable.test(resource));
    }

    @Override
    public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
        return insertable.test(resource) ? super.insert(index, resource, amount, transaction) : 0;
    }

    @Override
    public int insert(ItemResource resource, int amount, TransactionContext transaction) {
        return insertable.test(resource) ? super.insert(resource, amount, transaction) : 0;
    }

    @Override
    public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
        return extractable.test(resource) ? super.extract(index, resource, amount, transaction) : 0;
    }

    @Override
    public int extract(ItemResource resource, int amount, TransactionContext transaction) {
        return extractable.test(resource) ? super.extract(resource, amount, transaction) : 0;
    }
}
