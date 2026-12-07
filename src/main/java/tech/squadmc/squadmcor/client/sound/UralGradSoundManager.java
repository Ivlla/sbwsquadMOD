package tech.squadmc.squadmcor.client.sound;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import tech.squadmc.squadmcor.entity.UralGradEntity;

/** Engine loop of the UralGradEntity; the logic is shared in {@link EngineLoopManager}. */
@OnlyIn(Dist.CLIENT)
public class UralGradSoundManager {
    private static final EngineLoopManager<UralGradEntity, UralGradEngineSoundInstance> LOOPS = new EngineLoopManager<>(UralGradEngineSoundInstance::new);

    public static void updateSounds(UralGradEntity vehicle) {
        LOOPS.update(vehicle, vehicle.isEngineStarted());
    }
}
