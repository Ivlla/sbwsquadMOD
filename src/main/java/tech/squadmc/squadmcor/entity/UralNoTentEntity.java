package tech.squadmc.squadmcor.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/** Отдельная сущность того же грузовика без тента. */
public class UralNoTentEntity extends UralEntity {
    public UralNoTentEntity(EntityType<UralNoTentEntity> type, Level world) {
        super(type, world);
    }

    @Override
    public boolean hasTent() {
        return false;
    }
}
