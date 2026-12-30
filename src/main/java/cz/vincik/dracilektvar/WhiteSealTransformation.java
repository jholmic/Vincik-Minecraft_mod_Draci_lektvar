package cz.vincik.dracilektvar;

import cz.vincik.dracilektvar.item.ModItems;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;

public final class WhiteSealTransformation extends MobEffect {
    public static final Holder<MobEffect> EFFECT = Registry.registerForHolder(
        BuiltInRegistries.MOB_EFFECT, DraciLektvar.id("white_seal_form"), new WhiteSealTransformation());
    private WhiteSealTransformation() { super(MobEffectCategory.BENEFICIAL, 0xf4f8ff); }
    public static boolean fullSet(Player player) {
        return player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.WHITE_HELMET)
            && player.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.WHITE_CHESTPLATE)
            && player.getItemBySlot(EquipmentSlot.LEGS).is(ModItems.WHITE_LEGGINGS)
            && player.getItemBySlot(EquipmentSlot.FEET).is(ModItems.WHITE_BOOTS);
    }
    public static void register() {
        EFFECT.value();
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (var player : server.getPlayerList().getPlayers()) {
                boolean full = fullSet(player);
                boolean changed = player.hasEffect(EFFECT);
                if (!full && changed) { player.removeEffect(EFFECT); continue; }
                if (full && !changed && player.isInWater()) {
                    Transformations.clear(player);
                    player.addEffect(new MobEffectInstance(EFFECT, MobEffectInstance.INFINITE_DURATION, 0, false, false, false));
                }
                if (player.hasEffect(EFFECT)) {
                    if (player.isInWater()) player.setAirSupply(player.getMaxAirSupply());
                    else if (!player.isCreative() && !player.isSpectator() && player.tickCount % 20 == 0)
                        player.hurtServer(player.level(), player.damageSources().drown(), 2.0F);
                }
            }
        });
    }
}