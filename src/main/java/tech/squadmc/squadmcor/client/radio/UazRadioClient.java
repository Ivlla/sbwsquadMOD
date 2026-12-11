package tech.squadmc.squadmcor.client.radio;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import tech.squadmc.squadmcor.heli.entity.vehicle.Uaz.UAZ452Entity;
import tech.squadmc.squadmcor.radio.AasFactions;
import tech.squadmc.squadmcor.squadmc;

/**
 * Радио в кабине УАЗ-452 (буханки): если техника заклеймена за команду фракции "Ополчение" или
 * "Повстанцы" (AAS), у сидящих внутри играет музыка фракции по кругу. Файлы звуков:
 * assets/squadmc/sounds/radio/militia.ogg и insurgents.ogg (см. sounds.json).
 */
@Mod.EventBusSubscriber(modid = squadmc.MODID, value = Dist.CLIENT)
public final class UazRadioClient {
    private static RadioSound current;

    private UazRadioClient() {}

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        byte wanted = AasFactions.NONE;
        UAZ452Entity uaz = null;
        if (mc.player != null && mc.player.getVehicle() instanceof UAZ452Entity v && !v.isRemoved()) {
            uaz = v;
            wanted = v.getRadioMode();
        }
        if (current != null && (current.isStopped() || current.vehicle != uaz || current.mode != wanted)) {
            mc.getSoundManager().stop(current);
            current = null;
        }
        if (current == null && uaz != null && wanted != AasFactions.NONE) {
            current = new RadioSound(uaz, wanted);
            mc.getSoundManager().play(current);
        }
    }

    private static final class RadioSound extends AbstractTickableSoundInstance {
        private final UAZ452Entity vehicle;
        private final byte mode;

        RadioSound(UAZ452Entity vehicle, byte mode) {
            super(SoundEvent.createVariableRangeEvent(new ResourceLocation(squadmc.MODID,
                    mode == AasFactions.MILITIA ? "uaz_radio_militia" : "uaz_radio_insurgents")),
                    SoundSource.RECORDS, RandomSource.create());
            this.vehicle = vehicle;
            this.mode = mode;
            this.looping = true;
            this.delay = 0;
            this.volume = 0.7F;
            this.relative = true;
            this.attenuation = SoundInstance.Attenuation.NONE;
        }

        @Override
        public void tick() {
            Minecraft mc = Minecraft.getInstance();
            if (vehicle.isRemoved() || mc.player == null || mc.player.getVehicle() != vehicle
                    || vehicle.getRadioMode() != mode) {
                this.stop();
            }
        }
    }
}
