package tech.squadmc.squadmcor.client.sound;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import tech.squadmc.squadmcor.entity.t80Entity;

/** Engine loop of the t80Entity; the logic is shared in {@link EngineLoopManager}. */
@OnlyIn(Dist.CLIENT)
public class t80SoundManager {
    private static final EngineLoopManager<t80Entity, t80EngineSoundInstance> LOOPS = new EngineLoopManager<>(t80EngineSoundInstance::new);

    public static void updateSounds(t80Entity vehicle) {
        LOOPS.update(vehicle, vehicle.isEngineStarted());
    }
}
