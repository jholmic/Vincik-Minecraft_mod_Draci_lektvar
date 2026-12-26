package cz.vincik.dracilektvar;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record ShootDragonFire() implements CustomPacketPayload {
	public static final ShootDragonFire INSTANCE = new ShootDragonFire();
	public static final Type<ShootDragonFire> TYPE = new Type<>(DraciLektvar.id("shoot_dragon_fire"));
	public static final StreamCodec<RegistryFriendlyByteBuf, ShootDragonFire> CODEC = StreamCodec.unit(INSTANCE);

	@Override
	public Type<ShootDragonFire> type() {
		return TYPE;
	}
}
