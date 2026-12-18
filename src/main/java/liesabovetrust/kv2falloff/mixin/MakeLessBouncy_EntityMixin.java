package liesabovetrust.kv2falloff.mixin;

import liesabovetrust.kv2falloff.KV2Falloff;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class MakeLessBouncy_EntityMixin {

    // I know that it is fun to bounce on a block for eternity, but really?
    // if you set the terminal velocity to... idk... 100,
    // you will bounce on a slime block for a long, long, long time.
    @Inject(method = "getBlockBounciness", at = @At("RETURN"), cancellable = true)
    private void kv2falloff$makeBouncyBlocksLessBouncy(Block onBlock, CallbackInfoReturnable<Double> cir) {
        if ((Object) this instanceof LivingEntity living) {
            AttributeInstance tv = living.getAttribute(KV2Falloff.TERMINAL_VELOCITY);
            if (tv.getValue() > 2) {
                Double og = cir.getReturnValue();
                if (og != null) cir.setReturnValue(og * .95);
            }
        }
    }
}
