package tech.squadmc.squadmcor.client.sound;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import tech.squadmc.squadmcor.entity.leopardEntity;

/** Engine loop of the leopardEntity; the logic is shared in {@link EngineLoopManager}. */
@OnlyIn(Dist.CLIENT)
public class leopardSoundManager {
    private static final EngineLoopManager<leopardEntity, leopardEngineSoundInstance> LOOPS = new EngineLoopManager<>(leopardEngineSoundInstance::new);

    public static void updateSounds(leopardEntity vehicle) {
        LOOPS.update(vehicle, vehicle.isEngineStarted());
    }
}
