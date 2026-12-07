package tech.squadmc.squadmcor.client.sound;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import tech.squadmc.squadmcor.entity.MotorcycleEntity;

/** Engine loop of the MotorcycleEntity; the logic is shared in {@link EngineLoopManager}. */
@OnlyIn(Dist.CLIENT)
public class MotorcycleSoundManager {
    private static final EngineLoopManager<MotorcycleEntity, MotorcycleEngineSoundInstance> LOOPS = new EngineLoopManager<>(MotorcycleEngineSoundInstance::new);

    public static void updateSounds(MotorcycleEntity vehicle) {
        LOOPS.update(vehicle, vehicle.isEngineStarted());
    }
}
