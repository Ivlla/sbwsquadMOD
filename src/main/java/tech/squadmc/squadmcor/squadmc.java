package tech.squadmc.squadmcor;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;
import tech.squadmc.squadmcor.explosion.ExplosionSettings;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import tech.squadmc.squadmcor.init.*;
import tech.squadmc.squadmcor.network.ModNetworking;

@Mod(squadmc.MODID)
public class squadmc {
    public static final String MODID = "squadmc";

    public squadmc() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, ExplosionSettings.SPEC,
                "squadmc-explosions.toml");
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT,
                tech.squadmc.squadmcor.client.sound.SoundDistanceSettings.SPEC, "squadmc-sound-client.toml");
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();

        ModItems.ITEMS.register(bus);
        SpikeContent.register(bus);
        tech.squadmc.squadmcor.heli.HeliEntities.init();
        ModEntities.register(bus);
        ModSounds.register(bus);
        ModTabs.TABS.register(bus);
        ModNetworking.register();

        // Distant gunfire of TACZ guns; TACZ is optional, its API is only touched when it is installed.
        if (net.minecraftforge.fml.ModList.get().isLoaded("tacz")) {
            tech.squadmc.squadmcor.compat.TaczDistantGunfire.register();
        }

        MinecraftForge.EVENT_BUS.register(this);
    }
}
