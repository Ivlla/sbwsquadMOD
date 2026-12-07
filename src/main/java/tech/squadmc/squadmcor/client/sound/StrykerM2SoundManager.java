package tech.squadmc.squadmcor.client.sound;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import tech.squadmc.squadmcor.entity.StrykerM2Entity;

/** Engine loop of the StrykerM2Entity; the logic is shared in {@link EngineLoopManager}. */
@OnlyIn(Dist.CLIENT)
public class StrykerM2SoundManager {
    private static final EngineLoopManager<StrykerM2Entity, StrykerM2EngineSoundInstance> LOOPS = new EngineLoopManager<>(StrykerM2EngineSoundInstance::new);

    public static void updateSounds(StrykerM2Entity vehicle) {
        LOOPS.update(vehicle, vehicle.isEngineStarted());
    }
}
