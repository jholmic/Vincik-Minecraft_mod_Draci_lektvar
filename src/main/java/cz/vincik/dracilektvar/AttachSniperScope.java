package cz.vincik.dracilektvar;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
public record AttachSniperScope() implements CustomPacketPayload {
    public static final AttachSniperScope INSTANCE = new AttachSniperScope();
    public static final Type<AttachSniperScope> TYPE = new Type<>(DraciLektvar.id("attach_sniper_scope"));
    public static final StreamCodec<RegistryFriendlyByteBuf, AttachSniperScope> CODEC = StreamCodec.unit(INSTANCE);
    @Override public Type<AttachSniperScope> type() { return TYPE; }
}
