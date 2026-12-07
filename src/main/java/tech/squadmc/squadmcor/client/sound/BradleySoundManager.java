package tech.squadmc.squadmcor.client.sound;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import tech.squadmc.squadmcor.entity.bradleyEntity;

/** Engine loop of the bradleyEntity; the logic is shared in {@link EngineLoopManager}. */
@OnlyIn(Dist.CLIENT)
public class BradleySoundManager {
    private static final EngineLoopManager<bradleyEntity, BradleyEngineSoundInstance> LOOPS = new EngineLoopManager<>(BradleyEngineSoundInstance::new);

    public static void updateSounds(bradleyEntity vehicle) {
        LOOPS.update(vehicle, vehicle.isEngineStarted());
    }
}
