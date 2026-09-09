package com.github.leawind.thirdperson.mixin;

import com.github.leawind.thirdperson.ThirdPerson;
import com.github.leawind.thirdperson.ThirdPersonStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.ARGB;
import net.minecraft.util.TimeUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@SuppressWarnings("unused")
@Mixin(value = ModelPart.Cube.class, priority = 2000)
public class ModelPartCubeMixin {
  /*? if >=1.21 {*/
  @ModifyVariable(
      at = @At("HEAD"),
      method =
          "compile(Lcom/mojang/blaze3d/vertex/PoseStack$Pose;Lcom/mojang/blaze3d/vertex/VertexConsumer;III)V",
      index = 5,
      argsOnly = true)
  private int compile(int argb) {
    float opacity = ARGB.alpha(argb) / 255f;

    /*? if >=1.20.2 {*/
    float partialTick =
        (float) (Minecraft.getInstance().getFrameTimeNs() / TimeUtil.NANOSECONDS_PER_MILLISECOND);
    /*?} else {*/
    /*float partialTick = Minecraft.getInstance().getFrameTime();*/
    /*?}*/
    if (ThirdPerson.isAvailable()
        && ThirdPersonStatus.isRenderingInThirdPerson()
        && ThirdPersonStatus.useCameraEntityOpacity(partialTick)) {
      opacity = Math.min(opacity, ThirdPerson.ENTITY_AGENT.getSmoothOpacity(partialTick));
    }

    /*? if >=1.20.5 {*/
    return ARGB.color(ARGB.as8BitChannel(opacity), argb);
    /*?} else {*/
    /*return FastColor.ARGB32.color(
    (int) (opacity * 255.0F),
    FastColor.ARGB32.red(argb),
    FastColor.ARGB32.green(argb),
    FastColor.ARGB32.blue(argb));*/
    /*?}*/
  }
  /*?} else if >=1.20.2 {*/
  /*@ModifyVariable(at = @At("HEAD"), method = "compile", index = 8, argsOnly = true)
  public float compileOpacity(float opacity) {
    float partialTick =
        (float) (Minecraft.getInstance().getFrameTimeNs() / TimeUtil.NANOSECONDS_PER_MILLISECOND);
    if (ThirdPerson.isAvailable()
        && ThirdPersonStatus.isRenderingInThirdPerson()
        && ThirdPersonStatus.useCameraEntityOpacity(partialTick)) {
      opacity = Math.min(opacity, ThirdPerson.ENTITY_AGENT.getSmoothOpacity(partialTick));
    }
    return opacity;
  }*/
  /*?} else {*/
  /*@ModifyVariable(at = @At("HEAD"), method = "compile", index = 8, argsOnly = true)
  public float compileOpacity(float opacity) {
    float partialTick = Minecraft.getInstance().getFrameTime();
    if (ThirdPerson.isAvailable()
        && ThirdPersonStatus.isRenderingInThirdPerson()
        && ThirdPersonStatus.useCameraEntityOpacity(partialTick)) {
      opacity = Math.min(opacity, ThirdPerson.ENTITY_AGENT.getSmoothOpacity(partialTick));
    }
    return opacity;
  }*/
  /*?}*/
}
