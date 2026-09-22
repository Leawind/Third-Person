package com.github.leawind.thirdperson.mixin;

import com.github.leawind.thirdperson.ThirdPerson;
import com.github.leawind.thirdperson.ThirdPersonStatus;
import com.github.leawind.thirdperson.api.base.GameEvents;
import com.github.leawind.thirdperson.api.client.event.ThirdPersonCameraSetupEvent;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.Camera;
/*? if <26.1 {*/
/*import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;*/
/*?}*/
/*? if <1.21.11 {*/
/*import net.minecraft.world.level.BlockGetter;*/
/*?}*/
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@SuppressWarnings("unused")
@Mixin(value = Camera.class, priority = 2000)
public class CameraMixin {
  /**
   * alignWithEntity 方法中第三人称下移动相机之前
   *
   * <p>alignWithEntity 方法位于真正渲染画面之前。
   *
   * <p>GameRenderer#render -> Camera#update -> Camera#alignWithEntity
   */
  @Inject(
      /*? if >=26.1 {*/
      method = "alignWithEntity",
      /*?} else {*/
      /*method = "setup",*/
      /*?}*/
      at = {
        /*? if >=1.21.5 {*/
        @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/Camera;move(FFF)V",
            ordinal = 0,
            shift = At.Shift.BEFORE),
        @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/Camera;move(FFF)V",
            ordinal = 1,
            shift = At.Shift.BEFORE)
        /*?} else if >=1.21 {*/
        /*@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/Camera;move(FFF)V",
            shift = At.Shift.BEFORE)*/
        /*?} else {*/
        /*@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/Camera;move(DDD)V",
            shift = At.Shift.BEFORE)*/
        /*?}*/
      },
      cancellable = true)
  /*? if >=26.1 {*/
  private void preMoveCamera(float partialTickTime, CallbackInfo ci) {
  /*?} else if >=1.21.11 {*/
  /*private void preMoveCamera(
      Level level,
      Entity entity,
      boolean detached,
      boolean mirror,
      float partialTickTime,
      CallbackInfo ci) {*/
  /*?} else {*/
  /*private void preMoveCamera(
      BlockGetter level,
      Entity entity,
      boolean detached,
      boolean mirror,
      float partialTickTime,
      CallbackInfo ci) {*/
  /*?}*/
    if (GameEvents.thirdPersonCameraSetup != null) {
      var event = new ThirdPersonCameraSetupEvent(partialTickTime);
      GameEvents.thirdPersonCameraSetup.accept(event);
      if (event.set()) {
        var camera = (Camera) (Object) this;
        ((CameraInvoker) camera).invokeSetPosition(event.pos);
        ((CameraInvoker) camera).invokeSetRotation(event.yRot, event.xRot);
        ci.cancel();
      }
    }
  }

  /*? if >=26.1 {*/
  @ModifyReturnValue(method = "calculateFov", at = @At(value = "RETURN", ordinal = 1))
  private float modifyFov(float fov) {
    if (!((Camera) (Object) this).isPanoramicMode()
        && ThirdPerson.isAvailable()
        && ThirdPersonStatus.isRenderingInThirdPerson()) {
      fov /= (float) ThirdPerson.CAMERA_AGENT.getSmoothFovDivisor();
    }
    return fov;
  }
  /*?}*/
}
