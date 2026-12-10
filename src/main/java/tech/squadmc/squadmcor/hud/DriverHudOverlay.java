package tech.squadmc.squadmcor.hud;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import tech.squadmc.squadmcor.squadmc;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * РўСЂРёРїР»РµРєСЃ РїРѕРІРµСЂС… СЌРєСЂР°РЅР° РґР»СЏ РјРµСЃС‚, Сѓ РєРѕС‚РѕСЂС‹С… РЅРµС‚ СЃРІРѕРµРіРѕ РїСЂРёС†РµР»Р°.
 *
 * Р’РѕРґРёС‚РµР»Рё MT-LB / M113 Рё РґРµСЃР°РЅС‚ С‚СЏР¶С‘Р»РѕР№ С‚РµС…РЅРёРєРё. РљР°РјРµСЂР° РґРµСЃР°РЅС‚Р° СЃС‚РѕРёС‚ РЅР° Р±РѕСЂС‚Сѓ РјР°С€РёРЅС‹
 * (CameraPos РІ data/squadmc/sbw/vehicles/*.json) Рё СЃРјРѕС‚СЂРёС‚ СЃС‚СЂРѕРіРѕ РЅР°СЂСѓР¶Сѓ РѕС‚ Р±РѕСЂС‚Р°, РїРѕРІРµСЂРЅСѓС‚СЊ РµС‘ РЅРµР»СЊР·СЏ:
 * Р±РѕРµС† СЃРјРѕС‚СЂРёС‚ РІ СЃРјРѕС‚СЂРѕРІРѕР№ РїСЂРёР±РѕСЂ. РџРѕРІРµСЂС… РЅР°РєР»Р°РґС‹РІР°РµС‚СЃСЏ РєР°СЂС‚РёРЅРєР° С‚СЂРёРїР»РµРєСЃР°, РІРёРґ РѕС‚ 3-РіРѕ Р»РёС†Р° Р·Р°РїСЂРµС‰С‘РЅ.
 * РўРµС…РЅРёРєР° СЃ РїСЂРѕСЂР°Р±РѕС‚Р°РЅРЅС‹Рј СЃР°Р»РѕРЅРѕРј (Р‘РўР -80/82, Р‘РњРџ-1/2, Р‘РњРџ-2РњР”) СЃСЋРґР° РЅРµ РІС…РѕРґРёС‚.
 */
@Mod.EventBusSubscriber(modid = squadmc.MODID, value = Dist.CLIENT)
public class DriverHudOverlay {

    private static final ResourceLocation TRIPLEX = new ResourceLocation(squadmc.MODID, "textures/overlay/triplex.png");

    /** РќР°РєР»РѕРЅ РІР·РіР»СЏРґР° РґРµСЃР°РЅС‚Р°, РіСЂР°РґСѓСЃС‹ (РїР»СЋСЃ - РІРЅРёР·). */
    private static final float PASSENGER_PITCH = 3F;
    /**
     * РџРѕРІРѕСЂРѕС‚ РІР·РіР»СЏРґР° Р»РµРІРѕРіРѕ Р±РѕСЂС‚Р° РѕС‚РЅРѕСЃРёС‚РµР»СЊРЅРѕ РЅРѕСЃР° РјР°С€РёРЅС‹. РџСЂР°РІС‹Р№ Р±РѕСЂС‚ - СЃ РѕР±СЂР°С‚РЅС‹Рј Р·РЅР°РєРѕРј.
     * Р•СЃР»Рё РѕРєР°Р¶РµС‚СЃСЏ, С‡С‚Рѕ Р»РµРІС‹Р№ Р±РѕСЂС‚ СЃРјРѕС‚СЂРёС‚ РІРЅСѓС‚СЂСЊ РјР°С€РёРЅС‹, РїРѕРјРµРЅСЏР№ РЅР° 90.
     */
    private static final float LEFT_SIDE_YAW = -90F;

    /** Р’РѕРґРёС‚РµР»Рё Рё РїСЂРѕС‡РёРµ РјРµСЃС‚Р° СЌРєРёРїР°Р¶Р° СЃ С‚СЂРёРїР»РµРєСЃРѕРј, СЃС‡С‘С‚ РјРµСЃС‚ СЃ 0. РљР°РјРµСЂСѓ РёРј РЅРµ Р±Р»РѕРєРёСЂСѓРµРј. */
    private static final Map<String, Set<Integer>> CREW_SEATS = Map.of(
            "mtlb", Set.of(0, 1),
            "mtlb_zu23", Set.of(0, 2),
            "m113", Set.of(0),
            "m113_a2", Set.of(0));

    /** Р”РµСЃР°РЅС‚: С‚РµС…РЅРёРєР° -> РјРµСЃС‚Рѕ -> Р±РѕСЂС‚ (true - Р»РµРІС‹Р№). РЎРѕРІРїР°РґР°РµС‚ СЃ CameraPos РІ json С‚РµС…РЅРёРєРё. */
    private static final Map<String, Map<Integer, Boolean>> PASSENGER_SEATS = new HashMap<>();

    static {
        // РџРµСЂРІР°СЏ РїРѕР»РѕРІРёРЅР° РјРµСЃС‚ РЅР° Р»РµРІРѕРј Р±РѕСЂС‚Сѓ, РѕСЃС‚Р°Р»СЊРЅС‹Рµ РЅР° РїСЂР°РІРѕРј (РєР°Рє РІ json).
        sides("mtlb", 2, 7);
        // МТ-ЛБ ЗУ: место 2 - наводчик ЗУ, место 3 - как второе место обычного МТ-ЛБ, десант с 4 по 9.
        sides("mtlb_zu23", 3, 8);
        sides("bmd4", 2, 6);
        sides("bmp2m", 3, 7);
        explicit("bradley", 2, true, true, true, false, false, false, false);
        sides("lav25", 2, 7);
        // 13 мест: места 7-13 повторяют камеры мест 3-6 (потом 3-5), как в json.
        explicit("m113", 2, true, true, false, false, true, true, false, false, true, true, false);
        explicit("m113_a2", 2, true, true, false, false, true, true, false, false, true, true, false);
        sides("marder1a3", 2, 7);
        sides("puma", 2, 7);
        sides("stryker_m2", 2, 7);
        sides("brdm2", 2, 3);
        PASSENGER_SEATS.put("fenek", Map.of(3, false));
    }

    /** Борт каждого места подряд, начиная с first (true - левый). */
    private static void explicit(String vehicle, int first, boolean... left) {
        Map<Integer, Boolean> seats = new HashMap<>();
        for (int i = 0; i < left.length; i++) seats.put(first + i, left[i]);
        PASSENGER_SEATS.put(vehicle, seats);
    }

    private static void sides(String vehicle, int first, int last) {
        Map<Integer, Boolean> seats = new HashMap<>();
        int count = last - first + 1;
        int left = (count + 1) / 2;
        for (int i = 0; i < count; i++) seats.put(first + i, i < left);
        PASSENGER_SEATS.put(vehicle, seats);
    }

    private static String id(VehicleEntity vehicle) {
        return EntityType.getKey(vehicle.getType()).getPath();
    }

    /** Р‘РѕСЂС‚ РјРµСЃС‚Р° РґРµСЃР°РЅС‚Р°: TRUE - Р»РµРІС‹Р№, FALSE - РїСЂР°РІС‹Р№, null - РЅРµ РґРµСЃР°РЅС‚ СЃ Р±РѕСЂС‚РѕРІРѕР№ РєР°РјРµСЂРѕР№. */
    private static Boolean passengerSide(VehicleEntity vehicle, int seat) {
        Map<Integer, Boolean> seats = PASSENGER_SEATS.get(id(vehicle));
        return seats == null ? null : seats.get(seat);
    }

    private static boolean crew(VehicleEntity vehicle, int seat) {
        Set<Integer> seats = CREW_SEATS.get(id(vehicle));
        return seats != null && seats.contains(seat);
    }

    /** РљСѓРґР° СЃРјРѕС‚СЂРёС‚ РґРµСЃР°РЅС‚РЅРёРє: РЅРѕСЃ РјР°С€РёРЅС‹ РїР»СЋСЃ РїРѕРІРѕСЂРѕС‚ Рє СЃРІРѕРµРјСѓ Р±РѕСЂС‚Сѓ. */
    private static float passengerYaw(VehicleEntity vehicle, boolean left, float partial) {
        float vehicleYaw = Mth.rotLerp(partial, vehicle.yRotO, vehicle.getYRot());
        return vehicleYaw + (left ? LEFT_SIDE_YAW : -LEFT_SIDE_YAW);
    }

    /** РЎС‚Р°РІРёС‚ РёРіСЂРѕРєСѓ РІР·РіР»СЏРґ РЅР°СЂСѓР¶Сѓ РѕС‚ Р±РѕСЂС‚Р°, С‡С‚РѕР±С‹ РјС‹С€СЊ РµРіРѕ РЅРµ СЃРґРІРёРіР°Р»Р°. */
    private static void lockLook(LocalPlayer player, VehicleEntity vehicle, boolean left, float partial) {
        float yaw = passengerYaw(vehicle, left, partial);
        player.setYRot(yaw);
        player.yRotO = yaw;
        player.setYHeadRot(yaw);
        player.yHeadRotO = yaw;
        player.setXRot(PASSENGER_PITCH);
        player.xRotO = PASSENGER_PITCH;
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || !(mc.player.getVehicle() instanceof VehicleEntity vehicle)) return;
        Boolean left = passengerSide(vehicle, vehicle.getSeatIndex(mc.player));
        if (left == null) return;
        if (mc.options.getCameraType() != CameraType.FIRST_PERSON) {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
        }
        lockLook(mc.player, vehicle, left, 1F);
    }

    @SubscribeEvent
    public static void onRenderTick(TickEvent.RenderTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || !(mc.player.getVehicle() instanceof VehicleEntity vehicle)) return;
        Boolean left = passengerSide(vehicle, vehicle.getSeatIndex(mc.player));
        if (left != null) lockLook(mc.player, vehicle, left, event.renderTickTime);
    }

    /** РџРѕСЃР»РµРґРЅРёРј РёР· РІСЃРµС…: С‡С‚Рѕ Р±С‹ РЅРё РїРѕРІРµСЂРЅСѓР»Рѕ РєР°РјРµСЂСѓ СЂР°РЅСЊС€Рµ, Сѓ РґРµСЃР°РЅС‚Р° РѕРЅР° СЃРјРѕС‚СЂРёС‚ РЅР°СЂСѓР¶Сѓ РѕС‚ Р±РѕСЂС‚Р°. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onCameraAngles(ViewportEvent.ComputeCameraAngles event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || !(mc.player.getVehicle() instanceof VehicleEntity vehicle)) return;
        Boolean left = passengerSide(vehicle, vehicle.getSeatIndex(mc.player));
        if (left == null) return;
        event.setYaw(passengerYaw(vehicle, left, (float) event.getPartialTick()));
        event.setPitch(PASSENGER_PITCH);
    }

    @SubscribeEvent
    public static void onRenderGuiPre(RenderGuiEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;
        if (!(mc.player.getVehicle() instanceof VehicleEntity vehicle)) return;
        int seat = vehicle.getSeatIndex(mc.player);
        boolean passenger = passengerSide(vehicle, seat) != null;
        if (!passenger && !crew(vehicle, seat)) return;
        // Р”РµСЃР°РЅС‚ РІСЃРµРіРґР° РІ С‚СЂРёРїР»РµРєСЃРµ; СЌРєРёРїР°Р¶ - С‚РѕР»СЊРєРѕ РѕС‚ 1-РіРѕ Р»РёС†Р° РёР»Рё РІ Р·СѓРјРµ.
        if (!passenger && !mc.options.getCameraType().isFirstPerson() && !ClientEventHandler.zoomVehicle) return;

        int width = mc.getWindow().getGuiScaledWidth();
        int height = mc.getWindow().getGuiScaledHeight();
        GuiGraphics graphics = event.getGuiGraphics();

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
        graphics.blit(TRIPLEX, 0, 0, 0, 0, width, height, width, height);
        RenderSystem.disableBlend();
    }
}

