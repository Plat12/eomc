package net.plat12.essenceofminecraft.mixin.component;

import com.mojang.serialization.DataResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.GrowableMutableContainer;
import net.plat12.essenceofminecraft.util.ModUtils;
import org.apache.commons.lang3.math.Fraction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(BundleContents.class)
public class BundleContentsMixin implements ModUtils.BundleContentsAccessor {

    @Unique
    private int eomc$maxCapacity = 64;

    @Override
    public int eomc$getMaxCapacity() {
        return this.eomc$maxCapacity;
    }

    @Override
    public void eomc$setMaxCapacity(int maxCapacity) {
        this.eomc$maxCapacity = maxCapacity;
    }

    @Inject(method = "asMutable", at = @At("RETURN"))
    private void eomc$copyMaxCapacity(CallbackInfoReturnable<BundleContents.Mutable> cir) {
        ((ModUtils.BundleContentsMutableAccessor) cir.getReturnValue()).eomc$setMaxCapacity(this.eomc$maxCapacity);
    }

    @Mixin(BundleContents.Mutable.class)
    public static abstract class BundleContentsMutableMixin extends GrowableMutableContainer<BundleContents> implements ModUtils.BundleContentsMutableAccessor {

        @Shadow
        private Fraction weight;
        @Unique
        private int eomc$maxCapacity = 64;

        private BundleContentsMutableMixin(List<ItemStack> items) {
            super(items);
        }

        @Shadow
        protected abstract int findStackIndex(ItemStack stack);

        @Override
        public int eomc$getMaxCapacity() {
            return this.eomc$maxCapacity;
        }

        @Override
        public void eomc$setMaxCapacity(int maxCapacity) {
            this.eomc$maxCapacity = maxCapacity;
        }

        @Inject(method = "getMaxAmountToAdd", at = @At("HEAD"), cancellable = true)
        private void eomc$limitToMaxCapacity(Fraction itemWeight, CallbackInfoReturnable<Integer> cir) {
            Fraction maxFraction = Fraction.getFraction(eomc$maxCapacity, 64);
            Fraction fraction = maxFraction.subtract(this.weight);
            int result = Math.max(fraction.divideBy(itemWeight).intValue(), 0);
            cir.setReturnValue(result);
        }

        /**
         * @author Plat12
         * @reason needed for scalable bundles
         */
        @Overwrite
        public int tryInsert(ItemStack stack) {
            if (!BundleContents.canItemBeInBundle(stack)) {
                return 0;
            }

            DataResult<Fraction> maybeItemWeight = BundleContents.getWeight(stack);
            if (maybeItemWeight.isError()) {
                return 0;
            }

            Fraction itemWeight = maybeItemWeight.getOrThrow();
            int i = Math.min(stack.getCount(), this.eomc$getMaxAmountToAdd(itemWeight));
            if (i == 0) {
                return 0;
            }

            this.weight = this.weight.add(itemWeight.multiplyBy(Fraction.getFraction(i, 1)));
            int j = this.findStackIndex(stack);
            if (j != -1) {
                ItemStack itemstack = this.items.remove(j);
                int newCount = itemstack.getCount() + i;

                if (newCount <= itemstack.getMaxStackSize()) {
                    ItemStack merged = itemstack.copyWithCount(newCount);
                    stack.shrink(i);
                    this.items.addFirst(merged);
                } else {
                    int firstStackSize = itemstack.getMaxStackSize();
                    int remainingSize = newCount - firstStackSize;

                    ItemStack firstStack = itemstack.copyWithCount(firstStackSize);
                    ItemStack secondStack = itemstack.copyWithCount(remainingSize);

                    stack.shrink(i);
                    this.items.addFirst(secondStack);
                    this.items.addFirst(firstStack);
                }
            } else {
                this.items.addFirst(stack.split(i));
            }

            return i;
        }

        @Inject(method = "toImmutable", at = @At("RETURN"))
        private void eomc$keepMaxCapacity(CallbackInfoReturnable<BundleContents> cir) {
            BundleContents result = cir.getReturnValue();
            ((ModUtils.BundleContentsAccessor) (Object) result).eomc$setMaxCapacity(this.eomc$maxCapacity);
        }

        @Unique
        private int eomc$getMaxAmountToAdd(Fraction itemWeight) {
            Fraction maxFraction = Fraction.getFraction(eomc$maxCapacity, 64);
            Fraction fraction = maxFraction.subtract(this.weight);
            return Math.max(fraction.divideBy(itemWeight).intValue(), 0);
        }
    }
}

