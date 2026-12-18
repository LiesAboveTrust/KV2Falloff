package liesabovetrust.kv2falloff.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.sugar.Local;
import liesabovetrust.kv2falloff.KV2Falloff;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Attackable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.Level;
import net.minecraft.world.waypoints.WaypointTransmitter;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(LivingEntity.class)
public abstract class DragOverride_LivingEntityMixin
        extends Entity
        implements Attackable,
        WaypointTransmitter {

    @Shadow protected abstract double getDefaultGravity();

    @Shadow public abstract double getAttributeValue(Holder<Attribute> attribute);

    @Shadow public abstract boolean hasEffect(Holder<MobEffect> effect);

    @Shadow protected abstract double getEffectiveGravity();

    @Shadow public abstract @Nullable AttributeInstance getAttribute(Holder<Attribute> attribute);

    public DragOverride_LivingEntityMixin(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Unique private static final double kv2falloff$MINIMAL_VALUE_IN_ORDER_TO_WORK = 1e-6;

    // Redirect instead of WrapOperation because i can't imagine what other mods will change this line, and even if they do, i have no idea how to make it compatible.
    @Redirect(at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;setDeltaMovement(DDD)V", ordinal = 1), method = "travelInAir")
    private void kv2falloff$changeAirDragFormula(LivingEntity instance, double x, double ___y, double z, @Local(name = "movementY") double movementY) {
        double dragged = this.kv2falloff$getDragged(movementY);
        if (Double.isFinite(dragged)) {
            instance.setDeltaMovement(x, dragged, z);
        } else {
            instance.setDeltaMovement(x, ___y, z);
        }
    }

    // don't ask me how i have found these equations because i will go insane trying to remember how i did it.
    @Unique public double kv2falloff$getDragged(double y) {
        double t = this.getAttributeValue(KV2Falloff.TERMINAL_VELOCITY);
        if (t > kv2falloff$MINIMAL_VALUE_IN_ORDER_TO_WORK) {
            if (this.hasEffect(MobEffects.SLOW_FALLING)) t = Math.min(t, 0.5);
            double g = this.getEffectiveGravity();
            double falloff = g / (t * (t + g));
            if (!Double.isFinite(falloff)) return y;
            double v = 1. / (1. / Math.abs(y) + falloff);
            if (!Double.isFinite(v)) v = 0;
            return v * Math.signum(y);
        }
        return Double.NaN;
    }

    @WrapMethod(method = "createLivingAttributes")
    private static AttributeSupplier.Builder kv2falloff$addTerminalVelocityDefaultAttribute(Operation<AttributeSupplier.Builder> original) {
        return original.call().add(KV2Falloff.TERMINAL_VELOCITY).add(KV2Falloff.LIMIT_FALL_DAMAGE);
    }

    @WrapMethod(method = "calculateFallPower")
    private double kv2falloff$customFallDamageCalculations(double fallDistance, Operation<Double> original) {
        AttributeInstance at = this.getAttribute(KV2Falloff.LIMIT_FALL_DAMAGE);
        double value;
        // if you want to turn off fall damage, use something else than setting this attribute to 0.
        if (at != null && (value = at.getValue()) > kv2falloff$MINIMAL_VALUE_IN_ORDER_TO_WORK) return Math.min(original.call(fallDistance), value);
        return original.call(fallDistance);
    }
}