package cz.vincik.dracilektvar.item;

import cz.vincik.dracilektvar.DraciLektvar;
import java.util.Map;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;

public final class WhiteArmor {
    private WhiteArmor() { }
    public static final TagKey<Item> REPAIR = TagKey.create(Registries.ITEM, DraciLektvar.id("repairs_white_armor"));
    public static final ResourceKey<EquipmentAsset> ASSET = ResourceKey.create(EquipmentAssets.ROOT_ID, DraciLektvar.id("white_armor"));
    public static final ArmorMaterial MATERIAL = new ArmorMaterial(15, Map.of(
        ArmorType.HELMET, 3, ArmorType.CHESTPLATE, 5, ArmorType.LEGGINGS, 4, ArmorType.BOOTS, 2,
        ArmorType.BODY, 5), 12, SoundEvents.ARMOR_EQUIP_IRON, 0.0F, 0.0F, REPAIR, ASSET);
}