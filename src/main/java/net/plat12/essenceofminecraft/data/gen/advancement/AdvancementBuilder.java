package net.plat12.essenceofminecraft.data.gen.advancement;

import com.mojang.datafixers.util.Pair;
import net.minecraft.advancements.*;
import net.minecraft.advancements.triggers.Criterion;
import net.minecraft.advancements.triggers.InventoryChangeTrigger;
import net.minecraft.core.ClientAsset;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.stats.Stat;
import net.minecraft.stats.StatType;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.storage.loot.LootTable;
import net.plat12.essenceofminecraft.data.gen.advancement.trigger.ManualTrigger;
import net.plat12.essenceofminecraft.data.gen.advancement.trigger.StatsTrigger;

import java.util.*;

import static net.plat12.essenceofminecraft.EssenceOfMinecraft.modIdentifier;
import static net.plat12.essenceofminecraft.data.gen.advancement.ModAdvancements.ADVANCEMENTS_KEY;
import static net.plat12.essenceofminecraft.data.gen.advancement.ModAdvancements.DESCRIPTION_KEY;
import static net.plat12.essenceofminecraft.data.gen.villager.VillagerTradeBuilder.applyRawEntry;
import static net.plat12.essenceofminecraft.util.ModUtils.getItemTagContents;
import static net.plat12.essenceofminecraft.util.ModUtils.getNamespaceLessItemName;

public class AdvancementBuilder {

    private final String id;
    private final Map<String, Criterion<?>> criteria = new HashMap<>();
    private final List<ResourceKey<LootTable>> lootReward = new ArrayList<>();
    private final List<ResourceKey<Recipe<?>>> recipesReward = new ArrayList<>();
    private final List<String> requirements = new ArrayList<>();
    private Optional<AdvancementHolder> parent = Optional.empty();
    private String title = "";
    private String description = "";
    private ItemStackTemplate icon = new ItemStackTemplate(Items.GRASS_BLOCK);
    private Identifier background = null;
    private AdvancementType type = AdvancementType.TASK;
    private boolean showToast = true;
    private boolean announceChat = true;
    private boolean hidden = false;
    private Identifier rewardFunction = null;
    private AdvancementRequirements.Strategy requirementsStrategy = AdvancementRequirements.Strategy.AND;

    private AdvancementBuilder(String id) {
        this.id = id;
    }

    public static AdvancementBuilder create(String id) {
        return new AdvancementBuilder(id);
    }


    public static AdvancementBuilder createRoot(String name, String backgroundId) {
        AdvancementBuilder result = new AdvancementBuilder(name + "_root");
        result.background = modIdentifier("advancement/background/" + backgroundId);
        return result;
    }


    public AdvancementHolder build(BootstrapContext<Advancement> output) {
        Advancement.Builder builder = Advancement.Builder.advancement();
        parent.ifPresent(builder::parent);
        builder.display(new DisplayInfo(
                icon,
                Component.translatable(ADVANCEMENTS_KEY.formatted(id)),
                Component.translatable(DESCRIPTION_KEY.formatted(id)),
                Optional.ofNullable(background).map(ClientAsset.ResourceTexture::new), type, showToast, announceChat, hidden));
        AdvancementRewards.Builder rewardsBuilder = AdvancementRewards.Builder.experience(0);
        if (!lootReward.isEmpty()) {
            lootReward.forEach(l -> rewardsBuilder.addLootTable(output.lookup(Registries.LOOT_TABLE).getOrThrow(l)));
        }
        if (!recipesReward.isEmpty()) {
            recipesReward.forEach(rewardsBuilder::addRecipe);
        }
        if (rewardFunction != null) {
            rewardsBuilder.runs(rewardFunction);
        }
        builder.rewards(rewardsBuilder);
        if (criteria.isEmpty()) {
            this.triggeredManually();
        }
        criteria.forEach(builder::addCriterion);
        builder.requirements(requirementsStrategy);
        if (!requirements.isEmpty()) {
            if (requirementsStrategy == AdvancementRequirements.Strategy.AND) {
                builder.requirements(AdvancementRequirements.allOf(requirements));
            } else {
                builder.requirements(AdvancementRequirements.anyOf(requirements));
            }
        }

        ModAdvancements.TITLES_AND_DESCRIPTIONS.put(id, Pair.of(title, description));

        return builder.save(output, modIdentifier(id).toString());
    }

    public AdvancementBuilder parent(AdvancementHolder parent) {
        this.parent = Optional.of(parent);
        return this;
    }

    public AdvancementBuilder parent(String minecraftId) {
        return parent(new AdvancementHolder(Identifier.withDefaultNamespace(minecraftId), null));
    }

    public AdvancementBuilder title(String title) {
        this.title = title;
        return this;
    }

    public AdvancementBuilder description(String description) {
        this.description = description;
        return this;
    }

    public AdvancementBuilder icon(ItemStackTemplate icon) {
        this.icon = icon;
        return this;
    }

    public AdvancementBuilder icon(ItemLike item) {
        this.icon = new ItemStackTemplate(item.asItem());
        return this;
    }

    public AdvancementBuilder icon(ItemLike item, int count) {
        this.icon = new ItemStackTemplate(item.asItem(), count);
        return this;
    }

    public <T> AdvancementBuilder componentOnIcon(DataComponentType<T> type, T value) {
        DataComponentPatch.Builder patchBuilder = DataComponentPatch.builder();
        icon.components().keySet().forEach(t -> applyRawEntry(patchBuilder, icon.components(), t));
        patchBuilder.set(type, value);
        icon = new ItemStackTemplate(icon.item(), icon.count(), patchBuilder.build());
        return this;
    }

    public AdvancementBuilder enchanted() {
        return componentOnIcon(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
    }


    public AdvancementBuilder criterion(String name, Criterion<?> criterion) {
        this.criteria.put(name, criterion);
        return this;
    }

    public AdvancementBuilder triggeredManually(String id) {
        return this.criterion("manual_"
                + criteria.size(), ModAdvancements.MANUAL_TRIGGER.get().createCriterion(new ManualTrigger.TriggerInstance(id)));
    }

    public AdvancementBuilder triggeredManually(ItemLike... items) {
        for (ItemLike item : items) {
            triggeredManually(item.asItem().getDescriptionId());
        }
        return this;
    }

    public AdvancementBuilder triggeredManually() {
        return triggeredManually(id);
    }

    public AdvancementBuilder pickupItem(ItemLike... item) {
        String id = item.length == 1 ? getNamespaceLessItemName(item[0].asItem()) : this.id + "_items";
        return this.criterion(id, InventoryChangeTrigger.TriggerInstance.hasItems(item));
    }

    public AdvancementBuilder pickupSeparately(ItemLike... item) {
        Arrays.stream(item).forEach(this::pickupItem);
        return this;
    }

    public AdvancementBuilder pickupSeparately(List<Item> items) {
        return pickupSeparately(items.toArray(new ItemLike[0]));
    }

    public AdvancementBuilder pickupSeparately(Collection<ItemLike> items) {
        return pickupSeparately(items.toArray(new ItemLike[0]));
    }


    public AdvancementBuilder pickupSeparately(TagKey<Item> items) {
        return pickupSeparately(getItemTagContents(items));
    }


    public AdvancementBuilder completeStat(StatsTrigger.StatSource source, int threshold) {
        String id = "stats_" + criteria.size() + "_" + threshold;
        return this.criterion(id, ModAdvancements.STATS_TRIGGER.get().createCriterion(new StatsTrigger.TriggerInstance(source, threshold)));
    }


    public AdvancementBuilder completeStat(int threshold, Stat<?>... stats) {
        return this.completeStat(new StatsTrigger.StatSource.Standard(Set.of(stats)), threshold);
    }


    public AdvancementBuilder completeStat(int threshold, Identifier... stats) {
        return this.completeStat(new StatsTrigger.StatSource.Custom(Set.of(stats)), threshold);
    }

    public AdvancementBuilder completeStat(int threshold, StatType<?> type) {
        return this.completeStat(new StatsTrigger.StatSource.WholeType(type), threshold);
    }


    public AdvancementBuilder type(AdvancementType type) {
        this.type = type;
        return this;
    }


    public AdvancementBuilder goal() {
        return type(AdvancementType.GOAL);
    }

    public AdvancementBuilder superChallenge() {
        return enchanted().hidden().challenge();
    }

    public AdvancementBuilder superGoal() {
        return enchanted().hidden().goal();
    }

    public AdvancementBuilder challenge() {
        return type(AdvancementType.CHALLENGE);
    }

    public AdvancementBuilder noToast() {
        this.showToast = false;
        return this;
    }

    public AdvancementBuilder noChat() {
        this.announceChat = false;
        return this;
    }

    public AdvancementBuilder discreet() {
        return noChat().noToast();
    }

    public AdvancementBuilder hidden() {
        this.hidden = true;
        return this;
    }

    public AdvancementBuilder lootReward(ResourceKey<LootTable> lootTable) {
        this.lootReward.add(lootTable);
        return this;
    }

    public AdvancementBuilder recipeReward(ResourceKey<Recipe<?>> recipe) {
        this.recipesReward.add(recipe);
        return this;
    }

    public AdvancementBuilder rewardFunction(Identifier function) {
        this.rewardFunction = function;
        return this;
    }

    public AdvancementBuilder requirement(String criterionName) {
        this.requirements.add(criterionName);
        return this;
    }

    public AdvancementBuilder requireAll() {
        this.requirementsStrategy = AdvancementRequirements.Strategy.AND;
        return this;
    }

    public AdvancementBuilder requireAny() {
        this.requirementsStrategy = AdvancementRequirements.Strategy.OR;
        return this;
    }


}
