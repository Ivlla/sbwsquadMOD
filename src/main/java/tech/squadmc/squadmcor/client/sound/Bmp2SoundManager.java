package tech.squadmc.squadmcor.client.sound;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import tech.squadmc.squadmcor.entity.bmp2Entity;

/** Engine loop of the bmp2Entity; the logic is shared in {@link EngineLoopManager}. */
@OnlyIn(Dist.CLIENT)
public class Bmp2SoundManager {
    private static final EngineLoopManager<bmp2Entity, Bmp2EngineSoundInstance> LOOPS = new EngineLoopManager<>(Bmp2EngineSoundInstance::new);

    public static void updateSounds(bmp2Entity vehicle) {
        LOOPS.update(vehicle, vehicle.isEngineStarted());
    }
}
