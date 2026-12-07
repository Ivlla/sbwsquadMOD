package tech.squadmc.squadmcor.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import tech.squadmc.squadmcor.sound.DistantGunfire;

import java.util.function.Supplier;

/** Server -> client: one round fired by an infantry gun; the client plays its distant layers. */
public class DistantGunfirePacket {
    private final DistantGunfire.Caliber caliber;
    private final Vec3 pos;
    private final int shooterId;

    public DistantGunfirePacket(DistantGunfire.Caliber caliber, Vec3 pos, int shooterId) {
        this.caliber = caliber;
        this.pos = pos;
        this.shooterId = shooterId;
    }

    public DistantGunfirePacket(FriendlyByteBuf buf) {
        this.caliber = buf.readEnum(DistantGunfire.Caliber.class);
        this.pos = new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble());
        this.shooterId = buf.readVarInt();
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeEnum(this.caliber);
        buf.writeDouble(this.pos.x);
        buf.writeDouble(this.pos.y);
        buf.writeDouble(this.pos.z);
        buf.writeVarInt(this.shooterId);
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> tech.squadmc.squadmcor.client.sound.DistantGunfireClient.play(this.caliber, this.pos, this.shooterId)));
        ctx.get().setPacketHandled(true);
    }
}
