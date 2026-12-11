package tech.squadmc.squadmcor.heli.entity.vehicle.M939;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/** Отдельная сущность того же грузовика без тента. */
public class M939NoTentEntity extends M939Entity {
    public M939NoTentEntity(EntityType<M939NoTentEntity> type, Level world) {
        super(type, world);
    }

    @Override
    public boolean hasTent() {
        return false;
    }
}
