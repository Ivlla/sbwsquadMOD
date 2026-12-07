package tech.squadmc.squadmcor.client.sound;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import tech.squadmc.squadmcor.entity.PumaEntity;

/** Engine loop of the PumaEntity; the logic is shared in {@link EngineLoopManager}. */
@OnlyIn(Dist.CLIENT)
public class PumaSoundManager {
    private static final EngineLoopManager<PumaEntity, PumaEngineSoundInstance> LOOPS = new EngineLoopManager<>(PumaEngineSoundInstance::new);

    public static void updateSounds(PumaEntity vehicle) {
        LOOPS.update(vehicle, vehicle.isEngineStarted());
    }
}
