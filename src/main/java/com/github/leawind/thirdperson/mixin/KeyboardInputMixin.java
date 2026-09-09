package com.github.leawind.thirdperson.mixin;

import com.github.leawind.thirdperson.api.base.GameEvents;
import com.github.leawind.thirdperson.api.client.event.CalculateMoveImpulseEvent;
/*? if >=1.21.5 {*/
import com.llamalad7.mixinextras.sugar.Local;
/*?}*/
import net.minecraft.client.player.KeyboardInput;
import org.apache.logging.log4j.util.PerformanceSensitive;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
/*? if >=1.21.5 {*/
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
/*?} else {*/
/*import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;*/
/*?}*/

@SuppressWarnings("unused")
@Mixin(value = KeyboardInput.class, priority = 2000)
public class KeyboardInputMixin {
  /** 注入到tick的末尾，重新计算 leftImpulse 和 forwardImpulse 的值 */
  /*? if >=1.21.5 {*/
  @ModifyArgs(
      method = "tick",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/Vec2;<init>(FF)V"))
  @PerformanceSensitive
  private void postTick(
      Args args, @Local(ordinal = 0) float forwardImpulse, @Local(ordinal = 1) float leftImpulse) {
    var that = ((KeyboardInput) (Object) this);
    if (GameEvents.calculateMoveImpulse != null) {
      var event = new CalculateMoveImpulseEvent(that);

      event.forwardImpulse = forwardImpulse;
      event.leftImpulse = leftImpulse;

      GameEvents.calculateMoveImpulse.accept(event);

      args.setAll(event.leftImpulse, event.forwardImpulse);
    }
  }
  /*?} else if <1.21.2 {*/
  /*@Inject(method = "tick", at = @At(value = "TAIL"))
  @PerformanceSensitive
  private void postTick(boolean multiplyImpulse, float impulseMultiplier, CallbackInfo ci) {
    var that = ((KeyboardInput) (Object) this);
    if (GameEvents.calculateMoveImpulse != null) {
      var event = new CalculateMoveImpulseEvent(that);

      event.forwardImpulse = that.forwardImpulse;
      event.leftImpulse = that.leftImpulse;

      GameEvents.calculateMoveImpulse.accept(event);

      that.forwardImpulse = event.forwardImpulse;
      that.leftImpulse = event.leftImpulse;
    }
  }*/
  /*?} else {*/
  /*@Inject(method = "tick", at = @At(value = "TAIL"))
  @PerformanceSensitive
  private void postTick(CallbackInfo ci) {
    var that = ((KeyboardInput) (Object) this);
    if (GameEvents.calculateMoveImpulse != null) {
      var event = new CalculateMoveImpulseEvent(that);

      event.forwardImpulse = that.forwardImpulse;
      event.leftImpulse = that.leftImpulse;

      GameEvents.calculateMoveImpulse.accept(event);

      that.forwardImpulse = event.forwardImpulse;
      that.leftImpulse = event.leftImpulse;
    }
  }*/
  /*?}*/
}
