package tech.squadmc.squadmcor.client.sound;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import tech.squadmc.squadmcor.entity.mtlbEntity;

/** Engine loop of the mtlbEntity; the logic is shared in {@link EngineLoopManager}. */
@OnlyIn(Dist.CLIENT)
public class MtlbSoundManager {
    private static final EngineLoopManager<mtlbEntity, MtlbSoundInstance> LOOPS = new EngineLoopManager<>(MtlbSoundInstance::new);

    public static void updateSounds(mtlbEntity vehicle) {
        LOOPS.update(vehicle, vehicle.isEngineStarted());
    }
}
