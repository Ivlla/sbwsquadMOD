package tech.squadmc.squadmcor.client.sound;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import tech.squadmc.squadmcor.entity.DingoEntity;

/** Engine loop of the DingoEntity; the logic is shared in {@link EngineLoopManager}. */
@OnlyIn(Dist.CLIENT)
public class DingoSoundManager {
    private static final EngineLoopManager<DingoEntity, DingoEngineSoundInstance> LOOPS = new EngineLoopManager<>(DingoEngineSoundInstance::new);

    public static void updateSounds(DingoEntity vehicle) {
        LOOPS.update(vehicle, vehicle.isEngineStarted());
    }
}
