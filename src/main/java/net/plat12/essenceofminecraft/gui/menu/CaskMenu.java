package net.plat12.essenceofminecraft.gui.menu;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ResourceHandlerSlot;
import net.plat12.essenceofminecraft.block.entity.entities.CaskBlockEntity;
import net.plat12.essenceofminecraft.gui.ModMenus;
import net.plat12.essenceofminecraft.sound.ModSounds;
import net.plat12.essenceofminecraft.sound.SoundHelper;
import net.plat12.essenceofminecraft.util.container.ItemStackContainer;

import static net.plat12.essenceofminecraft.util.ModUtils.giveOrDrop;

public class CaskMenu extends AbstractBlockEntityMenu<CaskBlockEntity> {
    public static final int BUTTON_ID = 0;
    private static final int VANILLA_FIRST_SLOT_INDEX = 9;
    private static final int CONTENTS_SLOT_COUNT = 8;
    public static final int SLOT_COUNT = CONTENTS_SLOT_COUNT + ModMenus.VANILLA_SLOT_COUNT + 1;
    private static final int INGREDIENT_FIRST_SLOT_INDEX = 0;
    private static final int ADDITIVE_FIRST_SLOT_INDEX = 4;
    private static final int HONEYCOMB_SLOT_INDEX = 8;
    private static final int CONTENTS_LAST_SLOT_INDEX = HONEYCOMB_SLOT_INDEX - 1;
    private static final int LEFT_GROUP_X = 17;
    private static final int RIGHT_GROUP_X = 71;
    private static final int TOP_ROW_Y = 30;
    private static final int SLOT_SPACING = 18;
    private static final int BOTTOM_ROW_Y = TOP_ROW_Y + SLOT_SPACING;
    private static final int[][][] SLOT_LAYOUT = {
            {
                    {LEFT_GROUP_X, TOP_ROW_Y, 0},
                    {LEFT_GROUP_X + SLOT_SPACING, TOP_ROW_Y, 1},
                    {LEFT_GROUP_X, BOTTOM_ROW_Y, 2},
                    {LEFT_GROUP_X + SLOT_SPACING, BOTTOM_ROW_Y, 3}
            },
            {
                    {RIGHT_GROUP_X, TOP_ROW_Y, 4},
                    {RIGHT_GROUP_X + SLOT_SPACING, TOP_ROW_Y, 5},
                    {RIGHT_GROUP_X, BOTTOM_ROW_Y, 6},
                    {RIGHT_GROUP_X + SLOT_SPACING, BOTTOM_ROW_Y, 7}
            }
    };
    private final ItemStackContainer honeyComb = new ItemStackContainer(1) {
        @Override
        public boolean isValid(int index, ItemResource resource) {
            return resource.is(Items.HONEYCOMB);
        }

        @Override
        protected int getCapacity(int index, ItemResource resource) {
            return 1;
        }
    };
    private ItemStackContainer contents;
    private boolean isSealing = false;


    public CaskMenu(int containerId, Inventory playerInventory, CaskBlockEntity cask) {
        this(containerId, playerInventory, cask.getContents(), cask);
    }

    public CaskMenu(int containerId, Inventory playerInventory, ItemStackContainer contents, CaskBlockEntity cask) {
        super(ModMenus.CASK_MENU.get(), containerId, cask);
        if (contents != null) {
            this.contents = contents;
            addContents(this.contents);
        }
        addHoneyCombSlot();
        addPlayerSlots(playerInventory, 84);
    }

    public CaskMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new ItemStackContainer(8), null);
    }

    private void addHoneyCombSlot() {
        this.addSlot(new ResourceHandlerSlot(honeyComb, honeyComb::set, 0, 143, 48, Slot.Section.SECOND_INPUT));
    }

    private void addContents(ItemStackContainer contents) {
        for (int[][] group : SLOT_LAYOUT) {
            for (int[] slotInfo : group) {
                int x = slotInfo[0];
                int y = slotInfo[1];
                int index = slotInfo[2];

                this.addSlot(new ResourceHandlerSlot(contents, contents::set, index, x, y, Slot.Section.INPUT));
            }
        }
    }


    public Item getIngredient() {
        for (int i = 0; i < 4; i++) {
            ItemStack stack = contents.getStackInSlot(i);
            if (!stack.isEmpty()) {
                return stack.getItem();
            }
        }
        return null;
    }

    public ItemStack getHoneyComb() {
        return honeyComb.getStackInSlot(0);
    }

    public boolean hasHoneyComb() {
        return !getHoneyComb().isEmpty();
    }

    public boolean canSeal() {
        return CaskBlockEntity.canSeal(contents) && hasHoneyComb();
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        ItemStack comb = getHoneyComb();
        if (!comb.isEmpty() && !isSealing) {
            giveOrDrop(player, comb);
        }
        SoundHelper.sound(ModSounds.CASK_CLOSE).boundTo(player).withVolume(0.6f).withPitch(0.6f, 1.2f).clientOnly()
                .play(player.level());

    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (id != BUTTON_ID) {
            return false;
        }
        if (this.canSeal() && blockEntity != null) {
            blockEntity.seal();
            isSealing = true;
            player.closeContainer();
            return true;
        }
        return super.clickMenuButton(player, id);
    }

}
