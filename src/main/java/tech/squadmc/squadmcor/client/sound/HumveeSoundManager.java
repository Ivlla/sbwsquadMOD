package tech.squadmc.squadmcor.client.sound;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import tech.squadmc.squadmcor.entity.HumveeEntity;

/** Engine loop of the HumveeEntity; the logic is shared in {@link EngineLoopManager}. */
@OnlyIn(Dist.CLIENT)
public class HumveeSoundManager {
    private static final EngineLoopManager<HumveeEntity, HumveeEngineSoundInstance> LOOPS = new EngineLoopManager<>(HumveeEngineSoundInstance::new);

    public static void updateSounds(HumveeEntity vehicle) {
        LOOPS.update(vehicle, vehicle.isEngineStarted());
    }
}
