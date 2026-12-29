package com.github.leawind.thirdperson.mixin;

import com.github.leawind.thirdperson.ThirdPerson;
import com.github.leawind.thirdperson.ThirdPersonStatus;
import com.github.leawind.thirdperson.api.base.GameEvents;
import com.github.leawind.thirdperson.api.client.event.RenderTickStartEvent;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
/*? if <1.21.11 {*/
/*import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.function.Predicate;
import net.minecraft.client.Camera;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;*/
/*?}*/
import com.mojang.blaze3d.vertex.PoseStack;
/*? if >=1.20.5 {*/
import net.minecraft.client.DeltaTracker;
/*?}*/
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
/*? if >=26.1 {*/
import net.minecraft.client.renderer.state.level.CameraRenderState;
/*?}*/
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * {@link GameRenderer#pick(float)} 的作用是更新{@link Minecraft#hitResult}和{@link
 * Minecraft#crosshairPickEntity}
 *
 * <p>在原版中它有两处调用：
 *
 * <p>1. 在{@link Minecraft#tick()}开头，tick 完 chatListener 和 gui 之后调用
 *
 * <p>2. 在{@link GameRenderer#renderLevel}的开头，更新完相机实体后调用
 *
 * <p>GameRenderer#pick会先调用{@link Entity#pick}探测方块，再通过{@link
 * ProjectileUtil#getEntityHitResult}探测实体，然后计算最终探测结果
 *
 * <p>当探测结果为空时，它会通过 {@link BlockHitResult#miss(Vec3, Direction, BlockPos)} 创建一个表示结果为空的
 * BlockHitResult 对象，此时会根据玩家的朝向计算 Direction 参数。
 */
@Mixin(value = GameRenderer.class, priority = 2000)
public abstract class GameRendererMixin {

  /*? if <1.21.11 {*/
  /*@Shadow @Final Minecraft minecraft;
  @Shadow @Final private Camera mainCamera;

  @WrapOperation(
      // Bare name: GameRenderer#pick parameter lists differ between 1.20.1 and 1.21.4
      //? if >=1.21 {
      /^method = "pick(Lnet/minecraft/world/entity/Entity;DDF)Lnet/minecraft/world/phys/HitResult;",^/
      //?} else {
      /^method = "pick",^/
      //?}
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/world/entity/projectile/ProjectileUtil;getEntityHitResult(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/AABB;"
                      + "Ljava/util/function/Predicate;D)Lnet/minecraft/world/phys/EntityHitResult;"))
  private EntityHitResult wrapEntityHit(
      Entity receiver,
      Vec3 pickFrom,
      Vec3 pickTo,
      AABB aabb,
      Predicate<Entity> predicate,
      double pickRangeSqr,
      Operation<EntityHitResult> original) {
    if (ThirdPerson.isAvailable() && ThirdPersonStatus.isRenderingInThirdPerson()) {
      if (receiver == minecraft.getCameraEntity()) {
        pickTo = ThirdPerson.CAMERA_AGENT.getHitResult().getLocation();
        if (ThirdPersonStatus.shouldPickFromCamera()) {
          // 从相机到准星处
          pickFrom = mainCamera.position();
          var pickVector = pickFrom.vectorTo(pickTo).normalize().scale(1e-4);
          pickTo = pickTo.add(pickVector);
        } else {
          // 从玩家眼睛到准星处
          // 限制距离为 pickRange
          var pickRange = Math.sqrt(pickRangeSqr);
          var pickVector = pickFrom.vectorTo(pickTo).normalize().scale(pickRange);
          pickTo = pickFrom.add(pickVector);
        }
        aabb = new AABB(pickFrom, pickTo).inflate(1.0);
        pickRangeSqr = pickFrom.distanceToSqr(pickTo);
      }
    }
    return original.call(receiver, pickFrom, pickTo, aabb, predicate, pickRangeSqr);
  }*/
  /*?}*/

  /*? if <1.21.2 {*/
  /*@ModifyReturnValue(method = "getFov", at = @At(value = "RETURN", ordinal = 1))
  private double modifyFov(double fov) {
    if (!((GameRenderer) (Object) this).isPanoramicMode()
        && ThirdPerson.isAvailable()
        && ThirdPersonStatus.isRenderingInThirdPerson()) {
      fov /= ThirdPerson.CAMERA_AGENT.getSmoothFovDivisor();
    }
    return fov;
  }*/
  /*?} else if <26.1 {*/
  /*@ModifyReturnValue(method = "getFov", at = @At(value = "RETURN", ordinal = 1))
  private float modifyFov(float fov) {
    if (!((GameRenderer) (Object) this).isPanoramicMode()
        && ThirdPerson.isAvailable()
        && ThirdPersonStatus.isRenderingInThirdPerson()) {
      fov /= (float) ThirdPerson.CAMERA_AGENT.getSmoothFovDivisor();
    }
    return fov;
  }*/
  /*?}*/

  /** 渲染tick前 */
  /*? if >=26.2 {*/
  @Inject(method = "update", at = @At("HEAD"))
  private void preRender(DeltaTracker deltaTracker, CallbackInfo ci) {
    if (GameEvents.renderTickStart != null) {
      GameEvents.renderTickStart.accept(
          new RenderTickStartEvent(deltaTracker.getGameTimeDeltaPartialTick(false)));
    }
  }
  /*?} else if >=1.20.5 {*/
  /*@Inject(method = "render", at = @At("HEAD"))
  private void preRender(DeltaTracker deltaTracker, boolean doRenderLevel, CallbackInfo ci) {
    if (GameEvents.renderTickStart != null) {
      GameEvents.renderTickStart.accept(
          new RenderTickStartEvent(deltaTracker.getGameTimeDeltaPartialTick(false)));
    }
  }*/
  /*?} else {*/
  /*@Inject(method = "render", at = @At("HEAD"))
  private void preRender(
      float partialTick, long finishNanoTime, boolean renderLevel, CallbackInfo ci) {
    if (GameEvents.renderTickStart != null) {
      GameEvents.renderTickStart.accept(new RenderTickStartEvent(partialTick));
    }
  }*/
  /*?}*/

  /** 禁用第三人称视角摇晃 */
  @Inject(method = "bobView", at = @At("HEAD"), cancellable = true)
  /*? if >=26.1 {*/
  private void cancelBobView(CameraRenderState cameraState, PoseStack poseStack, CallbackInfo ci) {
  /*?} else {*/
  /*private void cancelBobView(PoseStack poseStack, float partialTick, CallbackInfo ci) {*/
  /*?}*/
    if (ThirdPerson.isAvailable()
        && ThirdPersonStatus.isRenderingInThirdPerson()
        && ThirdPerson.getConfig().disable_third_person_bob_view) {
      ci.cancel();
    }
  }
}
