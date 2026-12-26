package cz.vincik.dracilektvar;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record SonicAttack() implements CustomPacketPayload {
	public static final SonicAttack INSTANCE = new SonicAttack();
	public static final Type<SonicAttack> TYPE = new Type<>(DraciLektvar.id("sonic_attack"));
	public static final StreamCodec<RegistryFriendlyByteBuf, SonicAttack> CODEC = StreamCodec.unit(INSTANCE);
	@Override public Type<SonicAttack> type() { return TYPE; }
}
