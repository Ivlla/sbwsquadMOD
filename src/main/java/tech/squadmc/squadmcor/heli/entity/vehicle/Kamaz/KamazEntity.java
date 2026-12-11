// Based on Frontline Combat Pack by Commissar_Mado (see FCP_LICENSE.txt). Modified for SquadMC.
package tech.squadmc.squadmcor.heli.entity.vehicle.Kamaz;

import com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModifier;
import tech.squadmc.squadmcor.heli.HeliVehicleBase;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class KamazEntity extends HeliVehicleBase {

    private static final EntityDataAccessor<Float> STEERING_ANGLE = SynchedEntityData.defineId(KamazEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> TENT = SynchedEntityData.defineId(KamazEntity.class, EntityDataSerializers.BOOLEAN);
    private boolean tentInit = false;

    private float prevSteeringAngle = 0f;
    private float wheelRotation = 0f;
    private float prevWheelRotation = 0f;

    public KamazEntity(EntityType<? extends KamazEntity> type, Level world) {
        super(type, world);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(STEERING_ANGLE, 0f);
        this.entityData.define(TENT, true);
    }

    public float getSteeringAngle() {
        return this.entityData.get(STEERING_ANGLE);
    }

    public void setSteeringAngle(float angle) {
        this.entityData.set(STEERING_ANGLE, angle);
    }

    public float getPrevSteeringAngle() {
        return prevSteeringAngle;
    }

    public float getWheelRotation() {
        return wheelRotation;
    }

    public float getPrevWheelRotation() {
        return prevWheelRotation;
    }

    public boolean hasTent() {return true;}
    public void setTent(boolean v){this.entityData.set(TENT,v);}
    public void toggleTent(){setTent(!hasTent());}

    @Override
    public DamageModifier getDamageModifier() {
        return super.getDamageModifier()
                .custom((entity, source, damage) -> getSourceAngle(source, 0.4f) * damage);
    }

    @Override
    public void addAdditionalSaveData(net.minecraft.nbt.CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        compound.putFloat("SteeringAngle", getSteeringAngle()); compound.putBoolean("Tent", hasTent()); compound.putBoolean("TentInit", tentInit);
    }

    @Override
    public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        if (compound.contains("Tent")) setTent(compound.getBoolean("Tent"));
        if (compound.contains("TentInit")) tentInit = compound.getBoolean("TentInit");
        if (compound.contains("SteeringAngle")) {
            setSteeringAngle(compound.getFloat("SteeringAngle"));
        }
    }

    @Override
    public void baseTick() {
        super.baseTick();

        prevSteeringAngle = getSteeringAngle();
        float currentAngle = getSteeringAngle();

        double speed = Math.sqrt(this.getDeltaMovement().x * this.getDeltaMovement().x +
                this.getDeltaMovement().z * this.getDeltaMovement().z);
        boolean isMoving = speed > 0.05;

        boolean turningLeft = this.leftInputDown();
        boolean turningRight = this.rightInputDown();

        if (turningLeft && !turningRight) {
            currentAngle += 2.0f;
            currentAngle = Math.min(45f, currentAngle);
            setSteeringAngle(currentAngle);
        } else if (turningRight && !turningLeft) {
            currentAngle -= 2.0f;
            currentAngle = Math.max(-45f, currentAngle);
            setSteeringAngle(currentAngle);
        } else if (isMoving && Math.abs(currentAngle) > 0.5f) {
            currentAngle *= 0.9f;
            setSteeringAngle(currentAngle);
        }


        prevWheelRotation = wheelRotation;
        wheelRotation += (float) (speed * 20);
    }

    @Override
    public void travel() {
        tech.squadmc.squadmcor.StockWheelPhysics.ACTIVE.set(true);
        try {
            super.travel();
        } finally {
            tech.squadmc.squadmcor.StockWheelPhysics.ACTIVE.set(false);
        }
    }
}
