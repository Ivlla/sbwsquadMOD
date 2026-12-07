package tech.squadmc.squadmcor.client.sound;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import tech.squadmc.squadmcor.entity.brdmEntity;

/** Engine loop of the brdmEntity; the logic is shared in {@link EngineLoopManager}. */
@OnlyIn(Dist.CLIENT)
public class Brdm2SoundManager {
    private static final EngineLoopManager<brdmEntity, Brdm2EngineSoundInstance> LOOPS = new EngineLoopManager<>(Brdm2EngineSoundInstance::new);

    public static void updateSounds(brdmEntity vehicle) {
        LOOPS.update(vehicle, vehicle.isEngineStarted());
    }
}
