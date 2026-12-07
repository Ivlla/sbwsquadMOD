package tech.squadmc.squadmcor.client.sound;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import tech.squadmc.squadmcor.entity.bmd4Entity;

/** Engine loop of the bmd4Entity; the logic is shared in {@link EngineLoopManager}. */
@OnlyIn(Dist.CLIENT)
public class Bmd4SoundManager {
    private static final EngineLoopManager<bmd4Entity, Bmd4EngineSoundInstance> LOOPS = new EngineLoopManager<>(Bmd4EngineSoundInstance::new);

    public static void updateSounds(bmd4Entity vehicle) {
        LOOPS.update(vehicle, vehicle.isEngineStarted());
    }
}
