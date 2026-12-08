package tech.squadmc.squadmcor.hud;

import tech.squadmc.squadmcor.client.hud.RangefinderHud;

import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import tech.squadmc.squadmcor.entity.t80Entity;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

@Mod.EventBusSubscriber(modid = "squadmc", value = Dist.CLIENT)
public class t80ReticleOverlay {

    private static final ResourceLocation TRIPLEX_TEXTURE = new ResourceLocation("squadmc", "textures/overlay/triplex.png");
    private static final ResourceLocation GUNNER_TEXTURE = new ResourceLocation("squadmc", "textures/overlay/gunner.png");
    private static final ResourceLocation T80_SCOPE = new ResourceLocation("squadmc", "textures/overlay/t80_scope.png");
    private static final ResourceLocation CORD_SCOPE = new ResourceLocation("squadmc", "textures/overlay/pkt_scope.png");

    private static Method cachedMethod = null;
    private static Field cachedField = null;
    private static boolean searchedReflection = false;

    @SubscribeEvent
    public static void onRenderGuiPre(RenderGuiEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;

        if (player == null || mc.options.hideGui) {
            return;
        }

        Entity vehicle = player.getVehicle();
        if (!(vehicle instanceof t80Entity t80)) {
            return;
        }

        // РџРѕР»СѓС‡Р°РµРј РёРЅРґРµРєСЃ СЃРёРґРµРЅСЊСЏ РёРіСЂРѕРєР° (РёСЃРїСЂР°РІР»СЏРµС‚ РѕС‚СЃСѓС‚СЃС‚РІРёРµ РїРµСЂРµРјРµРЅРЅРѕР№ seatIndex)
        int seatIndex = t80.getSeatIndex(player);
        if (seatIndex < 0) {
            return;
        }

        boolean isFirstPerson = mc.options.getCameraType().isFirstPerson();
        boolean isZooming = ClientEventHandler.zoomVehicle;

        if (isFirstPerson || isZooming) {
            int screenWidth = mc.getWindow().getGuiScaledWidth();
            int screenHeight = mc.getWindow().getGuiScaledHeight();
            GuiGraphics guiGraphics = event.getGuiGraphics();

            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);

            if (seatIndex == 0) {
                guiGraphics.blit(TRIPLEX_TEXTURE, 0, 0, 0, 0, screenWidth, screenHeight, screenWidth, screenHeight);
                drawDriverHud(guiGraphics, mc, t80, screenWidth, screenHeight);
            } else if (seatIndex == 1) {
                guiGraphics.blit(GUNNER_TEXTURE, 0, 0, 0, 0, screenWidth, screenHeight, screenWidth, screenHeight);
                guiGraphics.blit(T80_SCOPE, 0, 0, 0, 0, screenWidth, screenHeight, screenWidth, screenHeight);
                drawGunnerHud(guiGraphics, mc, player, screenWidth, screenHeight);
            } else if (seatIndex == 2) {
                // РћРІРµСЂР»РµР№ С‚СЂРёРїР»РµРєСЃР° РєРѕРјР°РЅРґРёСЂР° РїСЂРё РёСЃРїРѕР»СЊР·РѕРІР°РЅРёРё РїСѓР»РµРјРµС‚Р° РљРѕСЂРґ
                guiGraphics.blit(GUNNER_TEXTURE, 0, 0, 0, 0, screenWidth, screenHeight, screenWidth, screenHeight);
                guiGraphics.blit(CORD_SCOPE, 0, 0, 0, 0, screenWidth, screenHeight, screenWidth, screenHeight);
                drawCommanderHud(guiGraphics, mc, t80, player, screenWidth, screenHeight);
            }

            RenderSystem.disableBlend();
        }
    }

    private static void drawDriverHud(GuiGraphics guiGraphics, Minecraft mc, t80Entity t80, int width, int height) {
        double speed = t80.getDeltaMovement().horizontalDistance() * 72.0D;


        int color = 0x66FF00;

    }

    private static void drawCommanderHud(GuiGraphics guiGraphics, Minecraft mc, t80Entity t80, Player player, int width, int height) {
        int color = 0x66FF00;

        double distance = calculateDistance(player);
        String distText = distance > 800 ? "LGR: >800m" : String.format("LGR: %.0fm", distance);
        RangefinderHud.draw(guiGraphics, mc, "t80", distText, width, height, color);
    }

    private static void drawGunnerHud(GuiGraphics guiGraphics, Minecraft mc, Player player, int width, int height) {
        int color = 0x66FF00;

        double distance = calculateDistance(player);
        String distText = distance > 800 ? "LGR: >800m" : String.format("LGR: %.0fm", distance);

        RangefinderHud.draw(guiGraphics, mc, "t80", distText, width, height, color);
    }

    private static double calculateDistance(Player player) {
        try {
            BlockHitResult result = player.level().clip(new ClipContext(
                    player.getEyePosition(),
                    player.getEyePosition().add(player.getLookAngle().scale(812.0D)),
                    ClipContext.Block.OUTLINE,
                    ClipContext.Fluid.NONE,
                    player
            ));
            return player.getEyePosition().distanceTo(result.getLocation());
        } catch (Exception e) {
            return 999.0D;
        }
    }
}
