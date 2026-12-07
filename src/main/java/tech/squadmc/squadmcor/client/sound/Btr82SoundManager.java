package tech.squadmc.squadmcor.client.sound;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import tech.squadmc.squadmcor.entity.btr82Entity;

/** Engine loop of the btr82Entity; the logic is shared in {@link EngineLoopManager}. */
@OnlyIn(Dist.CLIENT)
public class Btr82SoundManager {
    private static final EngineLoopManager<btr82Entity, Btr82EngineSoundInstance> LOOPS = new EngineLoopManager<>(Btr82EngineSoundInstance::new);

    public static void updateSounds(btr82Entity vehicle) {
        LOOPS.update(vehicle, vehicle.isEngineStarted());
    }
}
