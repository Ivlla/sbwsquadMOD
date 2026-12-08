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
 * Триплекс поверх экрана для мест, у которых нет своего прицела.
 *
 * Водители MT-LB / M113 и десант тяжёлой техники. Камера десанта стоит на борту машины
 * (CameraPos в data/squadmc/sbw/vehicles/*.json) и смотрит строго наружу от борта, повернуть её нельзя:
 * боец смотрит в смотровой прибор. Поверх накладывается картинка триплекса, вид от 3-го лица запрещён.
 * Техника с проработанным салоном (БТР-80/82, БМП-1/2, БМП-2МД) сюда не входит.
 */
@Mod.EventBusSubscriber(modid = squadmc.MODID, value = Dist.CLIENT)
public class DriverHudOverlay {

    private static final ResourceLocation TRIPLEX = new ResourceLocation(squadmc.MODID, "textures/overlay/triplex.png");

    /** Наклон взгляда десанта, градусы (плюс - вниз). */
    private static final float PASSENGER_PITCH = 3F;
    /**
     * Поворот взгляда левого борта относительно носа машины. Правый борт - с обратным знаком.
     * Если окажется, что левый борт смотрит внутрь машины, поменяй на 90.
     */
    private static final float LEFT_SIDE_YAW = -90F;

    /** Водители и прочие места экипажа с триплексом, счёт мест с 0. Камеру им не блокируем. */
    private static final Map<String, Set<Integer>> CREW_SEATS = Map.of(
            "mtlb", Set.of(0, 1),
            "mtlb_zu23", Set.of(0),
            "m113", Set.of(0));

    /** Десант: техника -> место -> борт (true - левый). Совпадает с CameraPos в json техники. */
    private static final Map<String, Map<Integer, Boolean>> PASSENGER_SEATS = new HashMap<>();

    static {
        // Первая половина мест на левом борту, остальные на правом (как в json).
        sides("mtlb", 2, 7);
        sides("bmd4", 2, 8);
        sides("bmp2m", 3, 10);
        sides("bradley", 2, 7);
        sides("lav25", 2, 7);
        sides("m113", 2, 5);
        sides("m113_a2", 2, 5);
        sides("marder1a3", 2, 7);
        sides("puma", 2, 7);
        sides("stryker_m2", 2, 7);
        sides("brdm2", 2, 3);
        PASSENGER_SEATS.put("fenek", Map.of(3, false));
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

    /** Борт места десанта: TRUE - левый, FALSE - правый, null - не десант с бортовой камерой. */
    private static Boolean passengerSide(VehicleEntity vehicle, int seat) {
        Map<Integer, Boolean> seats = PASSENGER_SEATS.get(id(vehicle));
        return seats == null ? null : seats.get(seat);
    }

    private static boolean crew(VehicleEntity vehicle, int seat) {
        Set<Integer> seats = CREW_SEATS.get(id(vehicle));
        return seats != null && seats.contains(seat);
    }

    /** Куда смотрит десантник: нос машины плюс поворот к своему борту. */
    private static float passengerYaw(VehicleEntity vehicle, boolean left, float partial) {
        float vehicleYaw = Mth.rotLerp(partial, vehicle.yRotO, vehicle.getYRot());
        return vehicleYaw + (left ? LEFT_SIDE_YAW : -LEFT_SIDE_YAW);
    }

    /** Ставит игроку взгляд наружу от борта, чтобы мышь его не сдвигала. */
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

    /** Последним из всех: что бы ни повернуло камеру раньше, у десанта она смотрит наружу от борта. */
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
        // Десант всегда в триплексе; экипаж - только от 1-го лица или в зуме.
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
