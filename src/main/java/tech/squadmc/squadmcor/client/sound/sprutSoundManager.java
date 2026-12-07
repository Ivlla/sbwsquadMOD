package tech.squadmc.squadmcor.client.sound;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import tech.squadmc.squadmcor.entity.sprutEntity;

/** Engine loop of the sprutEntity; the logic is shared in {@link EngineLoopManager}. */
@OnlyIn(Dist.CLIENT)
public class sprutSoundManager {
    private static final EngineLoopManager<sprutEntity, sprutEngineSoundInstance> LOOPS = new EngineLoopManager<>(sprutEngineSoundInstance::new);

    public static void updateSounds(sprutEntity vehicle) {
        LOOPS.update(vehicle, vehicle.isEngineStarted());
    }
}
