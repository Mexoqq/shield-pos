package dev.shieldpos.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.shieldpos.ShieldConfig;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * renderItem() draws only the held item model; the arm is drawn separately in
 * renderArmWithItem(), so transforming here moves the shield and nothing else.
 */
@Mixin(ItemInHandRenderer.class)
public class ItemInHandRendererMixin {
    @Inject(method = "renderItem", at = @At("HEAD"))
    private void shieldpos$transform(LivingEntity entity, ItemStack stack, ItemDisplayContext ctx,
                                     PoseStack pose, SubmitNodeCollector collector, int light, CallbackInfo ci) {
        ShieldConfig.dbgItemCalls++;
        if (!stack.isEmpty() && (ctx == ItemDisplayContext.FIRST_PERSON_LEFT_HAND || ctx == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND))
            ShieldConfig.dbgLastItems = (ctx == ItemDisplayContext.FIRST_PERSON_LEFT_HAND ? "L=" : "R=") + stack.getItem();
        // vanilla shield, or any shield-like item (has the blocks_attacks component)
        if (!(stack.is(Items.SHIELD) || stack.has(DataComponents.BLOCKS_ATTACKS))) return;
        ShieldConfig.dbgShieldCalls++;
        ShieldConfig.dbgLastShieldCtx = String.valueOf(ctx);
        boolean left = ctx == ItemDisplayContext.FIRST_PERSON_LEFT_HAND;
        if (!left && ctx != ItemDisplayContext.FIRST_PERSON_RIGHT_HAND) return;

        ShieldConfig.dbgApplied++;
        ShieldConfig c = ShieldConfig.INSTANCE;
        float side = left ? -1f : 1f;                    // mirror X / Y+Z rotation for the left hand
        pose.translate(c.x * side, c.y, c.z);
        pose.mulPose(Axis.XP.rotationDegrees(c.rotX));
        pose.mulPose(Axis.YP.rotationDegrees(c.rotY * side));
        pose.mulPose(Axis.ZP.rotationDegrees(c.rotZ * side));
        pose.scale(c.scale, c.scale, c.scale);
    }
}
