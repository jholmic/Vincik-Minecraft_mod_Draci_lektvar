package cz.vincik.dracilektvar.item;

import cz.vincik.dracilektvar.DraciLektvar;
import java.util.Map;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;

public final class AmethystArmor {
    private AmethystArmor() { }
    public static final TagKey<Item> REPAIR = TagKey.create(Registries.ITEM, DraciLektvar.id("repairs_amethyst_armor"));
    public static final ResourceKey<EquipmentAsset> ASSET = ResourceKey.create(EquipmentAssets.ROOT_ID, DraciLektvar.id("amethyst_armor"));
    public static final ArmorMaterial MATERIAL = new ArmorMaterial(15, Map.of(
        ArmorType.HELMET, 7, ArmorType.CHESTPLATE, 11, ArmorType.LEGGINGS, 8, ArmorType.BOOTS, 6,
        ArmorType.BODY, 11), 18, SoundEvents.ARMOR_EQUIP_NETHERITE, 0.0F, 0.0F, REPAIR, ASSET);
    public static final ToolMaterial TOOL = new ToolMaterial(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 2031, 100.0F, 0.0F, 18, REPAIR);
}
