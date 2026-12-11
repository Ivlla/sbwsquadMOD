package tech.squadmc.squadmcor.radio;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.fml.ModList;
import tech.squadmc.squadmcor.repair.AasStations;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Locale;

/**
 * Фракция команды техники для радио в УАЗ-452 (синергия с модом AAS, без прямой зависимости от его кода).
 *
 * В AAS команда техники лежит в NBT "AAS_VehicleTeam" ("BLUE" или "RED"), а фракции команд - в
 * AASWorldData (поля blueFaction / redFaction; значения "militia", "insurgency" и т.д.). Мы читаем их
 * через рефлексию, поэтому AAS остаётся необязательным.
 */
public final class AasFactions {
    public static final byte NONE = 0;
    public static final byte MILITIA = 1;
    public static final byte INSURGENTS = 2;

    private static Method getData;
    private static Field blueFaction;
    private static Field redFaction;
    private static boolean failed;

    private AasFactions() {}

    /** Режим радио для техники: NONE, MILITIA или INSURGENTS. Вызывать на сервере. */
    public static byte radioMode(Entity vehicle) {
        if (failed || !(vehicle.level() instanceof ServerLevel level) || !ModList.get().isLoaded("aas")) return NONE;
        String team = AasStations.vehicleTeam(vehicle);
        if (team.isEmpty()) return NONE;
        String faction = factionOf(level, team).toLowerCase(Locale.ROOT);
        if (faction.contains("militia") || faction.contains("melitia")) return MILITIA;
        if (faction.contains("insurgen")) return INSURGENTS;
        return NONE;
    }

    private static String factionOf(ServerLevel level, String team) {
        try {
            if (getData == null) {
                Class<?> data = Class.forName("com.example.aas.world.AASWorldData");
                getData = data.getMethod("get", ServerLevel.class);
                blueFaction = data.getField("blueFaction");
                redFaction = data.getField("redFaction");
            }
            Object data = getData.invoke(null, level);
            if (team.equalsIgnoreCase("BLUE")) return String.valueOf(blueFaction.get(data));
            if (team.equalsIgnoreCase("RED")) return String.valueOf(redFaction.get(data));
        } catch (ReflectiveOperationException | RuntimeException e) {
            failed = true; // AAS другой версии: не долбим рефлексией каждую секунду
        }
        return "";
    }
}
