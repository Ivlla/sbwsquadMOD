package tech.squadmc.squadmcor.client.sound;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import tech.squadmc.squadmcor.entity.m1a2Entity;

/** Engine loop of the m1a2Entity; the logic is shared in {@link EngineLoopManager}. */
@OnlyIn(Dist.CLIENT)
public class m1a2SoundManager {
    private static final EngineLoopManager<m1a2Entity, m1a2EngineSoundInstance> LOOPS = new EngineLoopManager<>(m1a2EngineSoundInstance::new);

    public static void updateSounds(m1a2Entity vehicle) {
        LOOPS.update(vehicle, vehicle.isEngineStarted());
    }
}
