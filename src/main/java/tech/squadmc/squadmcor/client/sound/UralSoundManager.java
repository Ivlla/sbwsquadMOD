package tech.squadmc.squadmcor.client.sound;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import tech.squadmc.squadmcor.entity.UralEntity;

/** Engine loop of the UralEntity; the logic is shared in {@link EngineLoopManager}. */
@OnlyIn(Dist.CLIENT)
public class UralSoundManager {
    private static final EngineLoopManager<UralEntity, UralEngineSoundInstance> LOOPS = new EngineLoopManager<>(UralEngineSoundInstance::new);

    public static void updateSounds(UralEntity vehicle) {
        LOOPS.update(vehicle, vehicle.isEngineStarted());
    }
}
