package tech.squadmc.squadmcor.client.launcher;

import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoItemRenderer;
import tech.squadmc.squadmcor.item.launcher.FclAmmoItem;
import tech.squadmc.squadmcor.squadmc;

public class FclAmmoRenderer extends GeoItemRenderer<FclAmmoItem> {
    private static final ResourceLocation ANIMATION = new ResourceLocation(squadmc.MODID, "animations/item/fcl_empty.animation.json");


    public FclAmmoRenderer(String id) {
        this(new ResourceLocation(squadmc.MODID, "geo/item/" + id + ".geo.json"),
                new ResourceLocation(squadmc.MODID, "textures/item/" + id + ".png"));
    }

    private FclAmmoRenderer(ResourceLocation model, ResourceLocation texture) {
        super(new GeoModel<>() {
            @Override
            public ResourceLocation getModelResource(FclAmmoItem animatable) {
                return model;
            }

            @Override
            public ResourceLocation getTextureResource(FclAmmoItem animatable) {
                return texture;
            }

            @Override
            public ResourceLocation getAnimationResource(FclAmmoItem animatable) {
                return ANIMATION;
            }
        });
    }
}
