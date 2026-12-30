package cz.vincik.dracilektvar.menu;

import cz.vincik.dracilektvar.DraciLektvar;
import cz.vincik.dracilektvar.block.GunWorkbench;
import cz.vincik.dracilektvar.item.ModItems;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Each viewer has temporary inputs; the server checks and consumes every recipe. */
public class GunWorkbenchMenu extends AbstractContainerMenu {
    public static final ExtendedMenuType<GunWorkbenchMenu, BlockPos> TYPE = Registry.register(BuiltInRegistries.MENU,
        DraciLektvar.id("gun_workbench"), new ExtendedMenuType<>(GunWorkbenchMenu::new, BlockPos.STREAM_CODEC));
    public static void init() { }
    private final SimpleContainer inputs = new SimpleContainer(5);
    private final ContainerLevelAccess access;
    private final Player player;
    private int selectedRecipe;
    private boolean crafting;

    public GunWorkbenchMenu(int id, Inventory inventory, BlockPos pos) {
        super(TYPE, id);
        player = inventory.player;
        access = ContainerLevelAccess.create(inventory.player.level(), pos);
        for (int i = 0; i < 5; i++) addSlot(new Slot(inputs, i, 43 + i * 18, 38, Slot.Section.INPUT));
        for (int row = 0; row < 3; row++) for (int col = 0; col < 9; col++)
            addSlot(new Slot(inventory, col + row * 9 + 9, 31 + col * 18, 144 + row * 18, Slot.Section.INVENTORY));
        for (int col = 0; col < 9; col++) addSlot(new Slot(inventory, col, 31 + col * 18, 202, Slot.Section.HOTBAR));
    }
    @Override public boolean stillValid(Player player) { return stillValid(access, player, GunWorkbench.BLOCK); }
    @Override public void removed(Player player) {
        super.removed(player);
        if (!player.level().isClientSide()) clearContainer(player, inputs);
    }
    @Override public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        if (index < 5) {
            if (!moveItemStackTo(stack, 5, slots.size(), true)) return ItemStack.EMPTY;
        } else if (!moveItemStackTo(stack, 0, 5, false)) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY); else slot.setChanged();
        return original;
    }
    private int count(Item item) {
        int total = 0;
        for (int i = 0; i < inputs.getContainerSize(); i++) if (inputs.getItem(i).is(item)) total += inputs.getItem(i).getCount();
        return total;
    }
    private void consume(Item item, int amount) {
        for (int i = 0; i < inputs.getContainerSize() && amount > 0; i++) {
            ItemStack stack = inputs.getItem(i);
            if (stack.is(item)) { int taken = Math.min(amount, stack.getCount()); stack.shrink(taken); amount -= taken; }
        }
    }
    private int space(Inventory inventory, Item item) {
        int result = 0;
        ItemStack sample = new ItemStack(item);
        int limit = item.getDefaultMaxStackSize();
        for (ItemStack stack : inventory.getNonEquipmentItems()) {
            if (stack.isEmpty()) result += limit;
            else if (ItemStack.isSameItemSameComponents(stack, sample)) result += Math.max(0, limit - stack.getCount());
        }
        return result;
    }
    @Override public boolean clickMenuButton(Player player, int button) {
        if (player.level().isClientSide() || !stillValid(player) || button < 10 || button > 17) return false;
        selectedRecipe = button - 10;
        broadcastChanges();
        return true;
    }
    @Override public void broadcastChanges() {
        if (!crafting && !player.level().isClientSide() && stillValid(player)) {
            crafting = true;
            try { craft(player, selectedRecipe); } finally { crafting = false; }
        }
        super.broadcastChanges();
    }
    private boolean craft(Player player, int recipe) {
        if (player.level().isClientSide() || !stillValid(player) || recipe < 0 || recipe > 7) return false;
        Item a, b = null, c = null, d = null, output;
        int na, nb = 0, nc = 0, nd = 0, produced;
        boolean batch = false;
        switch (recipe) {
            case 0 -> { a = Items.IRON_INGOT; na = 64; b = Items.BLAZE_POWDER; nb = 5; c = Items.DIAMOND; nc = 20; d = Items.NETHERITE_SCRAP; nd = 1; output = ModItems.AK; produced = 1; }
            case 1 -> { a = Items.COPPER_INGOT; na = 1; b = Items.IRON_INGOT; nb = 1; output = ModItems.AK_AMMO; produced = 3; batch = true; }
            case 2 -> { a = Items.IRON_INGOT; na = 48; b = Items.DIAMOND; nb = 5; c = Items.GOLD_INGOT; nc = 30; d = Items.EMERALD; nd = 5; output = ModItems.SNIPER_RIFLE; produced = 1; }
            case 3 -> { a = Items.COPPER_INGOT; na = 2; output = ModItems.SNIPER_AMMO; produced = 4; batch = true; }
            case 4 -> { a = Items.IRON_INGOT; na = 16; output = ModItems.GLOCK; produced = 1; }
            case 5 -> { a = Items.COPPER_INGOT; na = 1; output = ModItems.GLOCK_AMMO; produced = 3; batch = true; }
            case 6 -> { a = Items.TNT; na = 5; b = Items.DIAMOND; nb = 5; c = Items.IRON_INGOT; nc = 64; d = Items.GOLD_INGOT; nd = 5; output = ModItems.ROCKET_LAUNCHER; produced = 1; }
            default -> { a = Items.GUNPOWDER; na = 1; b = Items.COPPER_INGOT; nb = 1; output = ModItems.ROCKET_AMMO; produced = 4; batch = true; }
        }
        for (int i = 0; i < inputs.getContainerSize(); i++) {
            ItemStack stack = inputs.getItem(i);
            if (!stack.isEmpty() && !stack.is(a) && (b == null || !stack.is(b)) && (c == null || !stack.is(c))
                    && (d == null || !stack.is(d))) {
                return false;
            }
        }
        int times = count(a) / na;
        if (b != null) times = Math.min(times, count(b) / nb);
        if (c != null) times = Math.min(times, count(c) / nc);
        if (d != null) times = Math.min(times, count(d) / nd);
        int copperPair = -1;
        if (recipe == 3) {
            for (int i = 0; i < 4; i++) if (inputs.getItem(i).is(Items.COPPER_INGOT) && inputs.getItem(i + 1).is(Items.COPPER_INGOT)) { copperPair = i; break; }
            if (copperPair < 0) return false;
            times = Math.min(times, Math.min(inputs.getItem(copperPair).getCount(), inputs.getItem(copperPair + 1).getCount()));
        }
        if (recipe == 7) {
            int adjacent = -1;
            for (int i = 0; i < 4; i++) {
                ItemStack left = inputs.getItem(i), right = inputs.getItem(i + 1);
                if ((left.is(Items.GUNPOWDER) && right.is(Items.COPPER_INGOT)) || (left.is(Items.COPPER_INGOT) && right.is(Items.GUNPOWDER))) { adjacent = i; break; }
            }
            if (adjacent < 0) return false;
            times = Math.min(times, Math.min(inputs.getItem(adjacent).getCount(), inputs.getItem(adjacent + 1).getCount()));
        }
        if (!batch) times = Math.min(times, 1);
        times = Math.min(times, space(player.getInventory(), output) / produced);
        if (times <= 0) return false;
        if (copperPair >= 0) { inputs.getItem(copperPair).shrink(times); inputs.getItem(copperPair + 1).shrink(times); }
        else consume(a, na * times);
        if (b != null) consume(b, nb * times);
        if (c != null) consume(c, nc * times);
        if (d != null) consume(d, nd * times);
        int remaining = produced * times;
        while (remaining > 0) {
            int amount = Math.min(remaining, output.getDefaultMaxStackSize());
            ItemStack result = new ItemStack(output, amount);
            player.getInventory().add(result);
            if (!result.isEmpty()) player.drop(result, false, net.minecraft.util.Prediction.SERVER_ONLY);
            remaining -= amount;
        }
        inputs.setChanged();
        return true;
    }
}
