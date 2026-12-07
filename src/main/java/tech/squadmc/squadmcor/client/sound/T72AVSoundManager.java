package tech.squadmc.squadmcor.client.sound;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import tech.squadmc.squadmcor.entity.T72AVEntity;

/** Engine loop of the T72AVEntity; the logic is shared in {@link EngineLoopManager}. */
@OnlyIn(Dist.CLIENT)
public class T72AVSoundManager {
    private static final EngineLoopManager<T72AVEntity, T72AVEngineSoundInstance> LOOPS = new EngineLoopManager<>(T72AVEngineSoundInstance::new);

    public static void updateSounds(T72AVEntity vehicle) {
        LOOPS.update(vehicle, vehicle.isEngineStarted());
    }
}
