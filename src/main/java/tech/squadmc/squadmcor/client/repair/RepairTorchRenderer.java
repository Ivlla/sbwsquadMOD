package tech.squadmc.squadmcor.client.repair;

import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoItemRenderer;
import tech.squadmc.squadmcor.repair.RepairTorchItem;

/** Модель и текстура Repair Tool из SBW. */
public class RepairTorchRenderer extends GeoItemRenderer<RepairTorchItem> {
    private static final ResourceLocation MODEL = new ResourceLocation("superbwarfare", "geo/repair_tool.geo.json");
    private static final ResourceLocation TEXTURE = new ResourceLocation("superbwarfare", "textures/item/repair_tool.png");
    private static final ResourceLocation ANIMATION = new ResourceLocation("superbwarfare", "animations/repair_tool.animation.json");

    public RepairTorchRenderer() {
        super(new GeoModel<>() {
            @Override
            public ResourceLocation getModelResource(RepairTorchItem item) {
                return MODEL;
            }

            @Override
            public ResourceLocation getTextureResource(RepairTorchItem item) {
                return TEXTURE;
            }

            @Override
            public ResourceLocation getAnimationResource(RepairTorchItem item) {
                return ANIMATION;
            }
        });
    }
}
