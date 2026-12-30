package cz.vincik.dracilektvar.client;

import cz.vincik.dracilektvar.menu.GunWorkbenchMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class GunWorkbenchScreen extends AbstractContainerScreen<GunWorkbenchMenu> {
    private static final String[] NAMES = {"ak", "ak_ammo", "sniper", "sniper_ammo", "glock", "glock_ammo", "rocket", "rocket_ammo"};
    private final Button[] recipes = new Button[NAMES.length];
    private boolean bookOpen;
    private int selected;

    public GunWorkbenchScreen(GunWorkbenchMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 224, 232);
        titleLabelX = 8; titleLabelY = 7; inventoryLabelX = 31; inventoryLabelY = 132;
    }
    @Override protected void init() {
        super.init();
        addRenderableWidget(new ImageButton(leftPos + 9, topPos + 37, 20, 18, RecipeBookComponent.RECIPE_BUTTON_SPRITES, button -> {
            bookOpen = !bookOpen;
            for (Button recipe : recipes) if (recipe != null) recipe.setVisible(bookOpen);
        }));
        for (int i = 0; i < recipes.length; i++) {
            final int choice = i;
            recipes[i] = addRenderableWidget(Button.builder(Component.translatable("screen.draci_lektvar.gun_workbench." + NAMES[i]), button -> {
                selected = choice;
                if (minecraft != null && minecraft.gameMode != null) minecraft.gameMode.handleInventoryButtonClick(menu.containerId, 10 + choice);
            })
                .bounds(leftPos + 8 + (i % 4) * 52, topPos + 80 + (i / 4) * 23, 50, 20).build());
            recipes[i].setVisible(bookOpen);
        }
    }
    @Override public void extractBackground(GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);
        int x = leftPos, y = topPos;
        graphics.fill(x, y, x + imageWidth, y + imageHeight, 0xff172719);
        graphics.fill(x + 2, y + 2, x + imageWidth - 2, y + imageHeight - 2, 0xff6a8351);
        graphics.fill(x + 6, y + 22, x + imageWidth - 6, y + 127, 0xff3f5939);
        graphics.fill(x + 27, y + 140, x + 197, y + 221, 0xff3f5939);
        for (int i = 0; i < 5; i++) drawSlot(graphics, x + 42 + i * 18, y + 37);
        for (int row = 0; row < 3; row++) for (int col = 0; col < 9; col++)
            drawSlot(graphics, x + 30 + col * 18, y + 143 + row * 18);
        for (int col = 0; col < 9; col++) drawSlot(graphics, x + 30 + col * 18, y + 201);
    }
    private static void drawSlot(GuiGraphicsExtractor graphics, int x, int y) {
        graphics.fill(x, y, x + 18, y + 18, 0xff243226);
        graphics.fill(x + 1, y + 1, x + 17, y + 17, 0xff9aab87);
    }
    @Override protected void extractLabels(GuiGraphicsExtractor graphics) {
        super.extractLabels(graphics);
        graphics.text(font, Component.translatable("screen.draci_lektvar.gun_workbench.desc." + NAMES[selected]), 8, 61, 0xfff1f8d7, false);
        if (selected == 0 || selected == 2 || selected == 6) graphics.text(font, Component.translatable("screen.draci_lektvar.gun_workbench.extra." + NAMES[selected]), 8, 71, 0xfff1f8d7, false);
    }
}
