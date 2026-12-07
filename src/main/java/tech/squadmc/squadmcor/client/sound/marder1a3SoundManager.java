package tech.squadmc.squadmcor.client.sound;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import tech.squadmc.squadmcor.entity.marder1a3Entity;

/** Engine loop of the marder1a3Entity; the logic is shared in {@link EngineLoopManager}. */
@OnlyIn(Dist.CLIENT)
public class marder1a3SoundManager {
    private static final EngineLoopManager<marder1a3Entity, marder1a3SoundInstance> LOOPS = new EngineLoopManager<>(marder1a3SoundInstance::new);

    public static void updateSounds(marder1a3Entity vehicle) {
        LOOPS.update(vehicle, vehicle.isEngineStarted());
    }
}
