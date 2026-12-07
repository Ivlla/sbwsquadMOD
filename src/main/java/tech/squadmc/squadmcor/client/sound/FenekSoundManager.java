package tech.squadmc.squadmcor.client.sound;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import tech.squadmc.squadmcor.entity.FenekEntity;

/** Engine loop of the FenekEntity; the logic is shared in {@link EngineLoopManager}. */
@OnlyIn(Dist.CLIENT)
public class FenekSoundManager {
    private static final EngineLoopManager<FenekEntity, FenekEngineSoundInstance> LOOPS = new EngineLoopManager<>(FenekEngineSoundInstance::new);

    public static void updateSounds(FenekEntity vehicle) {
        LOOPS.update(vehicle, vehicle.isEngineStarted());
    }
}
