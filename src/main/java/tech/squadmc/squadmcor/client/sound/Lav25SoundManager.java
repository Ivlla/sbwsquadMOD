package tech.squadmc.squadmcor.client.sound;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import tech.squadmc.squadmcor.entity.lav25Entity;

/** Engine loop of the lav25Entity; the logic is shared in {@link EngineLoopManager}. */
@OnlyIn(Dist.CLIENT)
public class Lav25SoundManager {
    private static final EngineLoopManager<lav25Entity, Lav25EngineSoundInstance> LOOPS = new EngineLoopManager<>(Lav25EngineSoundInstance::new);

    public static void updateSounds(lav25Entity vehicle) {
        LOOPS.update(vehicle, vehicle.isEngineStarted());
    }
}
