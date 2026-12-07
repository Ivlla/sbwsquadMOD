package tech.squadmc.squadmcor.client.sound;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import tech.squadmc.squadmcor.entity.StrykerMortalEntity;

/** Engine loop of the StrykerMortalEntity; the logic is shared in {@link EngineLoopManager}. */
@OnlyIn(Dist.CLIENT)
public class StrykerMortarSoundManager {
    private static final EngineLoopManager<StrykerMortalEntity, StrykerMortarEngineSoundInstance> LOOPS = new EngineLoopManager<>(StrykerMortarEngineSoundInstance::new);

    public static void updateSounds(StrykerMortalEntity vehicle) {
        LOOPS.update(vehicle, vehicle.isEngineStarted());
    }
}
