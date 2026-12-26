package cz.vincik.dracilektvar;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record ShootWitherSkull() implements CustomPacketPayload {
	public static final ShootWitherSkull INSTANCE = new ShootWitherSkull();
	public static final Type<ShootWitherSkull> TYPE = new Type<>(DraciLektvar.id("shoot_wither_skull"));
	public static final StreamCodec<RegistryFriendlyByteBuf, ShootWitherSkull> CODEC = StreamCodec.unit(INSTANCE);
	@Override public Type<ShootWitherSkull> type() { return TYPE; }
}
