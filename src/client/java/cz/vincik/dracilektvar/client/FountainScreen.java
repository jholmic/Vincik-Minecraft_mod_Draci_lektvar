package cz.vincik.dracilektvar.client;
import cz.vincik.dracilektvar.menu.FountainMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class FountainScreen extends AbstractContainerScreen<FountainMenu> {
    public FountainScreen(FountainMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 176, 166); titleLabelX = 8; titleLabelY = 7; inventoryLabelX = 8; inventoryLabelY = 72;
    }
    @Override public void extractBackground(GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);
        int x=leftPos, y=topPos;
        graphics.fill(x,y,x+176,y+166,0xff376d8c); graphics.fill(x+3,y+3,x+173,y+163,0xffa4cfe4);
        drawSlot(graphics,x+79,y+34);
        for(int row=0;row<3;row++) for(int col=0;col<9;col++) drawSlot(graphics,x+7+col*18,y+82+row*18);
        for(int col=0;col<9;col++) drawSlot(graphics,x+7+col*18,y+140);
    }
    private static void drawSlot(GuiGraphicsExtractor g,int x,int y) { g.fill(x,y,x+18,y+18,0xff35647f); g.fill(x+1,y+1,x+17,y+17,0xffd5ecf5); }
}
