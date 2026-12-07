package tech.squadmc.squadmcor.client.sound;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import tech.squadmc.squadmcor.entity.FMTVEntity;

/** Engine loop of the FMTVEntity; the logic is shared in {@link EngineLoopManager}. */
@OnlyIn(Dist.CLIENT)
public class FMTVSoundManager {
    private static final EngineLoopManager<FMTVEntity, FMTVEngineSoundInstance> LOOPS = new EngineLoopManager<>(FMTVEngineSoundInstance::new);

    public static void updateSounds(FMTVEntity vehicle) {
        LOOPS.update(vehicle, vehicle.isEngineStarted());
    }
}
