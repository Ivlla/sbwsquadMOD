package tech.squadmc.squadmcor.client.thermal;

import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;
import tech.squadmc.squadmcor.heli.entity.vehicle.engine.EngineControl;
import tech.squadmc.squadmcor.squadmc;
import tech.squadmc.squadmcor.client.SpikeClient;
import tech.squadmc.squadmcor.item.launcher.FclLauncherItem;
import tech.squadmc.squadmcor.item.launcher.FclLauncherSpec;
import tech.squadmc.squadmcor.network.SpikeNetwork;

import javax.annotation.Nullable;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * РўРµРїР»РѕРІРёР·РѕСЂ. РҐРѕР»РѕРґРЅС‹Р№ РјРёСЂ СЂРёСЃСѓРµС‚СЃСЏ СЃРµСЂРѕР№ Р»Р°Р№С‚РјР°РїРѕР№, Р° С‚С‘РїР»С‹Рµ СЃСѓС‰РЅРѕСЃС‚Рё РїРѕРїР°РґР°СЋС‚ РІ СЃС‚РѕР»Р±РµС† Р»Р°Р№С‚РјР°РїС‹
 * Р±РµР· СЃРёРЅРµРіРѕ РєР°РЅР°Р»Р°, РіРґРµ СѓСЂРѕРІРµРЅСЊ СЃРІРµС‚Р° СЂР°РІРµРЅ РЅР°РіСЂРµРІСѓ. РЁРµР№РґРµСЂ РѕС‚Р»РёС‡Р°РµС‚ РёС… РїРѕ СЌС‚РѕРјСѓ РїСЂРёР·РЅР°РєСѓ Рё СЃС‚СЂРѕРёС‚
 * РєР°СЂС‚РёРЅРєСѓ РїСЂРёС†РµР»Р°. РљР°СЂС‚РёРЅРєР° Р·Р°РІРёСЃРёС‚ РѕС‚ РїСЂРёР±РѕСЂР° РєРѕРЅРєСЂРµС‚РЅРѕР№ С‚РµС…РЅРёРєРё, СЃРј. {@link ThermalSight}.
 */
public final class ThermalVision {
    /** РџСЂРѕРіСЂРµРІ СЂР°Р±РѕС‚Р°СЋС‰РµРіРѕ РґРІРёРіР°С‚РµР»СЏ РїСЂРёРјРµСЂРЅРѕ Р·Р° 20 СЃРµРєСѓРЅРґ. */
    private static final float WARM_UP_PER_TICK = 1F / 400F;
    /** РћСЃС‚С‹РІР°РЅРёРµ Р·Р°РіР»СѓС€С‘РЅРЅРѕРіРѕ РґРІРёРіР°С‚РµР»СЏ РїСЂРёРјРµСЂРЅРѕ Р·Р° 90 СЃРµРєСѓРЅРґ. */
    private static final float COOL_DOWN_PER_TICK = 1F / 1800F;
    private static final float RUNNING_HEAT = 0.95F;
    private static final float LIT_ITEM_HEAT = 0.9F;

    public static final KeyMapping TOGGLE = new KeyMapping("key.squadmc.thermal", KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_Y, "key.categories.squadmc_heli");

    private static final Map<VehicleEntity, Float> VEHICLE_HEAT = new WeakHashMap<>();
    @Nullable
    private static ThermalSight active;

    private ThermalVision() {}

    public static boolean isActive() {
        return active != null;
    }

    /** РќР°РіСЂРµРІ РѕС‚ 0 РґРѕ 1. */
    public static float heatOf(Entity entity) {
        if (entity instanceof VehicleEntity vehicle) return VEHICLE_HEAT.getOrDefault(vehicle, 0F);
        if (entity.isOnFire() || entity instanceof Projectile) return 1F;
        if (entity instanceof ItemEntity item && emitsLight(item.getItem())) return LIT_ITEM_HEAT;
        if (entity instanceof ItemFrame frame && emitsLight(frame.getItem())) return LIT_ITEM_HEAT;
        if (entity instanceof LivingEntity living) return living.getMobType() == MobType.UNDEAD ? 0.2F : 0.85F;
        return 0F;
    }

    private static boolean emitsLight(ItemStack stack) {
        return stack.getItem() instanceof BlockItem item && item.getBlock().defaultBlockState().getLightEmission() > 0;
    }

    private static boolean engineRunning(VehicleEntity vehicle) {
        if (vehicle.isWreck()) return true;
        if (EngineControl.appliesTo(vehicle)) return EngineControl.state(vehicle) == EngineControl.RUNNING;
        return Math.abs(vehicle.getPower()) > 0.01F;
    }

    private static void updateHeat(VehicleEntity vehicle) {
        boolean running = engineRunning(vehicle);
        Float known = VEHICLE_HEAT.get(vehicle);
        // РњР°С€РёРЅР°, РєРѕС‚РѕСЂСѓСЋ РєР»РёРµРЅС‚ РІРёРґРёС‚ РІРїРµСЂРІС‹Рµ, СѓР¶Рµ РјРѕРіР»Р° РїСЂРѕРіСЂРµС‚СЊСЃСЏ.
        float heat = known == null ? (running ? RUNNING_HEAT : 0F) : known;
        heat = running ? Math.min(RUNNING_HEAT, heat + WARM_UP_PER_TICK) : Math.max(0F, heat - COOL_DOWN_PER_TICK);
        VEHICLE_HEAT.put(vehicle, heat);
    }

    @Nullable
    private static ThermalSight sightFor(Player player) {
        if (!(player.getVehicle() instanceof VehicleEntity vehicle)) return null;
        String id = EntityType.getKey(vehicle.getType()).getPath();
        ThermalSight sight = ThermalSight.of(id);
        if (sight == null) return null;
        int seat = vehicle.getSeatIndex(player);
        boolean helicopter = EngineControl.isHelicopter(vehicle);
        if (helicopter) return seat <= 1 ? sight : null;
        return (seat == vehicle.getTurretControllerIndex() || ThermalSight.hasExtraSeat(id, seat)) ? sight : null;
    }

    /**
     * Тепловизор ручных гранатомётов: РПГ-29М с оптикой (как у БМП-2М), PF-98 и Carl Gustaf M4 с оптикой
     * (как у Абрамса). Работает, пока игрок смотрит в оптику; включается той же клавишей, что и у техники.
     */
    @Nullable
    private static ThermalSight launcherSight(Minecraft mc) {
        Player player = mc.player;
        if (player == null || !player.isAlive() || player.isSpectator() || mc.screen != null
                || !(player.getMainHandItem().getItem() instanceof FclLauncherItem launcher)
                || !mc.options.getCameraType().isFirstPerson()
                || !ClientEventHandler.zoom || ClientEventHandler.zoomPos <= 0.8
                || ClientEventHandler.isEditing) return null;
        if (player.getVehicle() instanceof VehicleEntity vehicle && vehicle.banHand(player)) return null;
        ThermalSight sight;
        if (launcher.spec == FclLauncherSpec.FCL_RPG29M_SCOPE) sight = ThermalSight.VESNA;
        else if (launcher.spec == FclLauncherSpec.FCL_PF98 || launcher.spec == FclLauncherSpec.FCL_CARLGUSTAFM4_SCOPE) sight = ThermalSight.ABRAMS_TIS;
        else return null;
        return GunData.from(player.getMainHandItem()).reloading() ? null : sight;
    }

    private static void play(Minecraft mc, String sound) {
        mc.getSoundManager().play(SimpleSoundInstance.forUI(
                SoundEvent.createVariableRangeEvent(new ResourceLocation(squadmc.MODID, sound)), 1F));
    }

    private static void setActive(Minecraft mc, @Nullable ThermalSight sight) {
        if (active == sight) return;
        if (sight != null) mc.gameRenderer.loadEffect(sight.effect());
        else mc.gameRenderer.shutdownEffect();
        active = sight;
    }

    @Mod.EventBusSubscriber(modid = squadmc.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Registration {
        private Registration() {}

        @SubscribeEvent
        public static void onRegisterKeys(RegisterKeyMappingsEvent event) {
            event.register(TOGGLE);
        }
    }

    @Mod.EventBusSubscriber(modid = squadmc.MODID, value = Dist.CLIENT)
    public static final class Events {
        private Events() {}

        @SubscribeEvent
        public static void onClientTick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END) return;
            Minecraft mc = Minecraft.getInstance();
            if (mc.level == null || mc.player == null) {
                active = null;
                return;
            }
            if (!mc.isPaused()) {
                for (Entity entity : mc.level.entitiesForRendering()) {
                    if (entity instanceof VehicleEntity vehicle) updateHeat(vehicle);
                }
            }

            ThermalSight available = sightFor(mc.player);
            // РџСЂРёС†РµР» РЎРїР°Р№РєР°: С‚РµРїР»РѕРІРёР·РѕСЂ С…СЂР°РЅРёС‚СЃСЏ РЅР° СЃР°РјРѕРј РѕСЂСѓР¶РёРё (NBT), РїРѕСЌС‚РѕРјСѓ РїСЂРё РєР°Р¶РґРѕРј Р·Р°С…РѕРґРµ
            // РІ РїСЂРёС†РµР» РѕРЅ СЃР°Рј РІРєР»СЋС‡Р°РµС‚СЃСЏ, РµСЃР»Рё РІ РїСЂРѕС€Р»С‹Р№ СЂР°Р· Р±С‹Р» РІРєР»СЋС‡С‘РЅ.
            boolean spike = available == null && SpikeClient.isScoped();
            if (available == null && !spike) available = launcherSight(mc);
            while (TOGGLE.consumeClick()) {
                if (spike) {
                    toggleSpike(mc);
                } else if (active != null) {
                    setActive(mc, null);
                    play(mc, "thermal.flir_off");
                } else if (available != null) {
                    setActive(mc, available);
                    play(mc, "thermal.flir_on");
                }
            }
            if (spike) {
                ThermalSight wanted = SpikeNetwork.thermalOn(mc.player.getMainHandItem()) ? ThermalSight.SPIKE : null;
                if (wanted != active) setActive(mc, wanted);
            } else if (active != null && active != available) {
                setActive(mc, null);
            }
        }

        private static void toggleSpike(Minecraft mc) {
            ItemStack stack = mc.player.getMainHandItem();
            boolean on = !SpikeNetwork.thermalOn(stack);
            // РЎСЂР°Р·Сѓ Сѓ СЃРµР±СЏ, С‡С‚РѕР±С‹ РЅРµ Р¶РґР°С‚СЊ РѕС‚РІРµС‚Р° СЃРµСЂРІРµСЂР°; СЃРµСЂРІРµСЂ Р·Р°РїРёС€РµС‚ С‚Рѕ Р¶Рµ СЃР°РјРѕРµ РІ РЅР°СЃС‚РѕСЏС‰РёР№ РїСЂРµРґРјРµС‚.
            stack.getOrCreateTag().putBoolean(SpikeNetwork.THERMAL_TAG, on);
            SpikeNetwork.CHANNEL.sendToServer(new SpikeNetwork.ThermalToggle(mc.player.getInventory().selected, on));
            play(mc, on ? "thermal.flir_on" : "thermal.flir_off");
        }

        @SubscribeEvent
        public static void onRenderGui(RenderGuiEvent.Post event) {
            if (active == null) return;
            Minecraft mc = Minecraft.getInstance();
            GuiGraphics graphics = event.getGuiGraphics();
            String label = active.label();
            graphics.drawString(mc.font, label, mc.getWindow().getGuiScaledWidth() - mc.font.width(label) - 6, 6, 0xFFFFFF, true);
        }
    }
}

