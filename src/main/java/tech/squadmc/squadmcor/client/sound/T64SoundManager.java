package tech.squadmc.squadmcor.client.sound;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import tech.squadmc.squadmcor.entity.T64Entity;

/** Engine loop of the T64Entity; the logic is shared in {@link EngineLoopManager}. */
@OnlyIn(Dist.CLIENT)
public class T64SoundManager {
    private static final EngineLoopManager<T64Entity, T64EngineSoundInstance> LOOPS = new EngineLoopManager<>(T64EngineSoundInstance::new);

    public static void updateSounds(T64Entity vehicle) {
        LOOPS.update(vehicle, vehicle.isEngineStarted());
    }
}
