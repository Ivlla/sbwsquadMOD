package tech.squadmc.squadmcor.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * Сервер - игроку: идёт ремонт. Вместо текста над хотбаром клиент рисует кольцо с иконкой части,
 * которое заполняется по мере ремонта (client.hud.RepairHud).
 */
public class RepairProgressPacket {
    /** Что чинится: выбирает иконку в центре кольца. */
    /** REGEN - техника лечится на станции (белый плюс 16x16), показывается мехводу. */
    public enum Icon { HULL, TURRET, TRACK, WHEEL, ENGINE, REGEN }

    /** Ремонт идёт - белая дуга. */
    public static final byte REPAIRING = 0;
    /** Чинить нельзя (техника противника, корпус выше предела горелки) - красное кольцо. */
    public static final byte BLOCKED = 1;

    private final Icon icon;
    private final float progress;
    private final byte state;

    public RepairProgressPacket(Icon icon, float progress, byte state) {
        this.icon = icon;
        this.progress = progress;
        this.state = state;
    }

    public RepairProgressPacket(FriendlyByteBuf buf) {
        this.icon = buf.readEnum(Icon.class);
        this.progress = buf.readFloat();
        this.state = buf.readByte();
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeEnum(this.icon);
        buf.writeFloat(this.progress);
        buf.writeByte(this.state);
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> tech.squadmc.squadmcor.client.hud.RepairHud.update(this.icon, this.progress, this.state)));
        ctx.get().setPacketHandled(true);
    }
}
