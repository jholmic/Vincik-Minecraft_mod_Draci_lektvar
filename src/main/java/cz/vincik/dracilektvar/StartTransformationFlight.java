package cz.vincik.dracilektvar;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record StartTransformationFlight() implements CustomPacketPayload {
	public static final StartTransformationFlight INSTANCE = new StartTransformationFlight();
	public static final Type<StartTransformationFlight> TYPE = new Type<>(DraciLektvar.id("start_transformation_flight"));
	public static final StreamCodec<RegistryFriendlyByteBuf, StartTransformationFlight> CODEC = StreamCodec.unit(INSTANCE);
	@Override public Type<StartTransformationFlight> type() { return TYPE; }
}
