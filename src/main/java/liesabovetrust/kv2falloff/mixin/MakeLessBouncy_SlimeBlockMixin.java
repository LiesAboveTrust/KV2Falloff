package liesabovetrust.kv2falloff.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import liesabovetrust.kv2falloff.KV2Falloff;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.level.block.SlimeBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SlimeBlock.class)
public abstract class MakeLessBouncy_SlimeBlockMixin {

    // I know that it is fun to bounce on a block for eternity, but really?
    // if you set the terminal velocity to... idk... 100,
    // you will bounce on a slime block for a long, long, long time.
    @ModifyExpressionValue(method = "bounceUp", at = @At(value = "CONSTANT", args = "doubleValue=1.0"))
    private double kv2falloff$makeBouncyBlocksLessBouncy(double original, @Local(name = "entity", argsOnly = true) Entity entity) {
        if (entity instanceof LivingEntity living) {
            AttributeInstance tv = living.getAttribute(KV2Falloff.TERMINAL_VELOCITY);
            if (tv != null && tv.getValue() > 2) {
                return original * .95;
            }
        }
        return original;
    }
}
