// Based on Frontline Combat Pack by Commissar_Mado (see FCP_LICENSE.txt). Modified for SquadMC.
package tech.squadmc.squadmcor.heli.client.model.Projectile.Hellfire;

import com.atsuishio.superbwarfare.Mod;
import tech.squadmc.squadmcor.squadmc;
import tech.squadmc.squadmcor.heli.entity.projectile.Hellfire.LockOnHellfireEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class LockOnHellfireModel extends GeoModel<LockOnHellfireEntity> {
    private static final ResourceLocation ANIMATION = new ResourceLocation("superbwarfare", "animations/javelin.animation.json");
    private static final ResourceLocation MODEL = new ResourceLocation(squadmc.MODID, "geo/hellfire.geo.json");
    private static final ResourceLocation TEXTURE = new ResourceLocation(squadmc.MODID, "textures/entity/hellfire/hellfire.png");


    @Override
    public ResourceLocation getAnimationResource(LockOnHellfireEntity entity) {
        return ANIMATION;
    }

    @Override
    public ResourceLocation getModelResource(LockOnHellfireEntity entity) {
        return MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(LockOnHellfireEntity entity) {
        return TEXTURE;
    }
}
