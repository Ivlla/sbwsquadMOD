// Based on Frontline Combat Pack by Commissar_Mado (see FCP_LICENSE.txt). Modified for SquadMC.
package tech.squadmc.squadmcor.heli.entity.vehicle.engine;

import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import tech.squadmc.squadmcor.network.ModNetworking;
import tech.squadmc.squadmcor.heli.network.SquadFirePacket;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.network.PacketDistributor;

import java.util.Map;
import java.util.Set;

/**
 * Server side of the Squad weapon sounds: every shot of a listed vehicle is forwarded to the
 * clients tracking it, which play the layered Squad fire cue (SquadWeaponSounds). The vehicle's
 * own SBW fire sounds are pointed at {@code fcp:squad.silent} in its JSON so they don't double up.
 *
 * Hooked from VehicleEntity.playShootSound3p (VehicleShootFxMixin): SBW calls it once per shot,
 * server-side, for every weapon of every vehicle.
 */
public final class SquadWeaponFire {

    /** Vehicles whose weapons use Squad fire sounds (generated with their squad_weapons profiles). */
    public static final Set<String> VEHICLES = Set.of(
            "squadmc:bmd4",
            "squadmc:bmp1",
            "squadmc:bmp2",
            "squadmc:bmp2m",
            "squadmc:bmp2md",
            "squadmc:bradley",
            "squadmc:brdm2",
            "squadmc:btr80",
            "squadmc:btr82",
            "squadmc:dingo_gmg",
            "squadmc:dingo_m2",
            "squadmc:dingo_mg3",
            "squadmc:emplags17",
            "squadmc:fenek",
            "squadmc:gaz_tigr_mg",
            "squadmc:gaz_tigr_rws",
            "squadmc:huey_door_gunner_m134",
            "squadmc:huey_door_gunner_m60",
            "squadmc:huey_m134_door_guns",
            "squadmc:huey_m134_gunship",
            "squadmc:huey_m60_door_guns",
            "squadmc:huey_m60_gunship",
            "squadmc:huey_rockets",
            "squadmc:humvee_m2",
            "squadmc:lav25",
            "squadmc:leopard_2a7v",
            "squadmc:littlebird_armed",
            "squadmc:littlebird_heavy",
            "squadmc:m113",
            "squadmc:m113_a2",
            "squadmc:m1a2",
            "squadmc:m2empl",
            "squadmc:marder1a3",
            "squadmc:mh60l",
            "squadmc:mi17_door_guns",
            "squadmc:mi8_amtsh",
            "squadmc:mi8_door_guns",
            "squadmc:mi8_mtv",
            "squadmc:mtlb_zu23",
            "squadmc:puma",
            "squadmc:rg_33",
            "squadmc:sprut",
            "squadmc:stryker_m2",
            "squadmc:stryker_mgs",
            "squadmc:t64",
            "squadmc:t72av",
            "squadmc:t80",
            "squadmc:toyota_hilux_zu23",
            "squadmc:uaz_dshka",
            "squadmc:venom_door_guns",
            "squadmc:venom_gunship",
            "squadmc:zu23"
    );

    /** Vehicles with a Squad turret traverse loop; SBW's own turret sound is skipped on these. */
    public static final Set<String> TURRETS = Set.of(
            "squadmc:rg_33",
            "squadmc:m113",
                        "squadmc:huey_m134_door_guns",
            "squadmc:huey_m134_gunship",
            "squadmc:huey_m60_door_guns",
            "squadmc:huey_m60_gunship",
            "squadmc:mi17_door_guns",
            "squadmc:mi8_door_guns",
            "squadmc:venom_door_guns",
            "squadmc:venom_gunship"
);

    private SquadWeaponFire() {
    }

    public static void onShoot(VehicleEntity vehicle, LivingEntity shooter, GunData data) {
        if (vehicle.level().isClientSide() || !VEHICLES.contains(EngineControl.id(vehicle))) return;
        String weapon = null;
        for (Map.Entry<String, GunData> e : vehicle.getGunDataMap().entrySet()) {
            if (e.getValue() == data) {
                weapon = e.getKey();
                break;
            }
            if (weapon == null && data != null && data.equals(e.getValue())) weapon = e.getKey();
        }
        if (weapon == null) return;
        // A gun firing a second ammo type with its own cue (e.g. the BMP-3's 100 mm firing its 9M117) is
        // keyed "weapon#index"; clients fall back to the plain weapon when the profile has no such entry.
        if (data != null && data.selectedAmmoType.get() > 0) weapon = weapon + "#" + data.selectedAmmoType.get();
        int range = (int) Math.ceil(data.get(com.atsuishio.superbwarfare.data.gun.GunProp.SOUND_RADIUS) * 6.4D);
        if (range <= 0) return;
        final String key = weapon;
        ModNetworking.CHANNEL.send(PacketDistributor.NEAR.with(() -> new PacketDistributor.TargetPoint(
                        vehicle.getX(), vehicle.getY(), vehicle.getZ(), range, vehicle.level().dimension())),
                new SquadFirePacket(vehicle.getId(), key, shooter == null ? -1 : shooter.getId(),
                        EngineControl.id(vehicle), vehicle.position(), range));
    }
}
