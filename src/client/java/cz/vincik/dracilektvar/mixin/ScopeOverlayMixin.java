package cz.vincik.dracilektvar.mixin;

import cz.vincik.dracilektvar.client.DraciLektvarClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
public abstract class ScopeOverlayMixin {
    @Inject(method = "extractCrosshair", at = @At("HEAD"), cancellable = true)
    private void draci_lektvar$scopeOverlay(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        if (!DraciLektvarClient.sniperZoom || !Minecraft.getInstance().options.getCameraType().isFirstPerson()) return;
        ci.cancel();
        int width = graphics.guiWidth(), height = graphics.guiHeight();
        int cx = width / 2, cy = height / 2, radius = Math.max(1, Math.min(width, height) * 46 / 100);
        int black = 0xff080b0c;
        for (int y = 0; y < height; y++) {
            int dy = y - cy;
            if (Math.abs(dy) >= radius) {
                graphics.fill(0, y, width, y + 1, black);
            } else {
                int dx = (int) Math.sqrt((double) radius * radius - (double) dy * dy);
                graphics.fill(0, y, Math.max(0, cx - dx), y + 1, black);
                graphics.fill(Math.min(width, cx + dx), y, width, y + 1, black);
            }
        }
        graphics.fill(cx - radius, cy, cx + radius, cy + 1, 0xff101010);
        graphics.fill(cx, cy - radius, cx + 1, cy + radius, 0xff101010);
        for (int i = 1; i <= 3; i++) {
            int d = i * radius / 4;
            graphics.fill(cx - 3, cy - d, cx + 4, cy - d + 1, 0xff101010);
            graphics.fill(cx - 3, cy + d, cx + 4, cy + d + 1, 0xff101010);
            graphics.fill(cx - d, cy - 3, cx - d + 1, cy + 4, 0xff101010);
            graphics.fill(cx + d, cy - 3, cx + d + 1, cy + 4, 0xff101010);
        }
    }
}
