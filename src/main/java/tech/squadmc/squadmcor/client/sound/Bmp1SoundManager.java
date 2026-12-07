package tech.squadmc.squadmcor.client.sound;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import tech.squadmc.squadmcor.entity.Bmp1Entity;

/** Engine loop of the Bmp1Entity; the logic is shared in {@link EngineLoopManager}. */
@OnlyIn(Dist.CLIENT)
public class Bmp1SoundManager {
    private static final EngineLoopManager<Bmp1Entity, Bmp1EngineSoundInstance> LOOPS = new EngineLoopManager<>(Bmp1EngineSoundInstance::new);

    public static void updateSounds(Bmp1Entity vehicle) {
        LOOPS.update(vehicle, vehicle.isEngineStarted());
    }
}
