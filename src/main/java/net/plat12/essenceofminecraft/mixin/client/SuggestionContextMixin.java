package net.plat12.essenceofminecraft.mixin.client;

import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.StreamSupport;

@Mixin(SuggestionContext.class)
public interface SuggestionContextMixin {

    /**
     * @author plat12
     * @reason cannot inject on interface
     */
    @Overwrite
    static <E> void filterResources(Iterable<E> items, String query, Function<E, Identifier> locator,
                                    Consumer<E> collector) {
        Predicate<Identifier> matcher = query.contains(":") ?
                (loc -> SuggestionContext.matchesSubStr(query, loc.toString()))
                :
                (loc -> SuggestionContext.matchesSubStr(query, loc.getNamespace()) ||
                        SuggestionContext.matchesSubStr(query, loc.getPath()));
        StreamSupport.stream(items.spliterator(), false)
                .filter(item -> matcher.test(locator.apply(item)))
                .forEach(collector);
    }

}