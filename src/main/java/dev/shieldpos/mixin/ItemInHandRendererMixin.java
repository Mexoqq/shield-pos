package dev.shieldpos.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.shieldpos.ShieldConfig;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Wraps renderArmWithItem: push at the start, move/rotate/scale if the stack is a shield, pop at the end.
 * Rotation and scale happen around the spot where the item normally sits, so it turns/grows in place.
 */
@Mixin(ItemInHandRenderer.class)
public class ItemInHandRendererMixin {
    @Inject(method = "renderArmWithItem", at = @At("HEAD"))
    private void shieldpos$push(AbstractClientPlayer player, float tickDelta, float pitch, InteractionHand hand,
                                float swing, ItemStack stack, float equip, PoseStack pose,
                                SubmitNodeCollector collector, int light, CallbackInfo ci) {
        pose.pushPose();
        if (!(stack.is(Items.SHIELD) || stack.has(DataComponents.BLOCKS_ATTACKS))) return;

        boolean right = (hand == InteractionHand.MAIN_HAND) == (player.getMainArm() == HumanoidArm.RIGHT);
        boolean blocking = ShieldConfig.previewBlock || (player.isUsingItem() && player.getUsedItemHand() == hand);
        ShieldConfig.T t = blocking ? ShieldConfig.INSTANCE.block : ShieldConfig.INSTANCE.hold;
        float side = right ? 1f : -1f;

        pose.translate(t.x * side, t.y, t.z);
        pose.translate(side * 0.56f, -0.52f, -0.72f);               // pivot = vanilla item position
        pose.mulPose(Axis.XP.rotationDegrees(t.rotX));
        pose.mulPose(Axis.YP.rotationDegrees(t.rotY * side));
        pose.mulPose(Axis.ZP.rotationDegrees(t.rotZ * side));
        pose.scale(t.scale, t.scale, t.scale);
        pose.translate(-side * 0.56f, 0.52f, 0.72f);
    }

    @Inject(method = "renderArmWithItem", at = @At("RETURN"))
    private void shieldpos$pop(AbstractClientPlayer player, float tickDelta, float pitch, InteractionHand hand,
                               float swing, ItemStack stack, float equip, PoseStack pose,
                               SubmitNodeCollector collector, int light, CallbackInfo ci) {
        pose.popPose();
    }
}
