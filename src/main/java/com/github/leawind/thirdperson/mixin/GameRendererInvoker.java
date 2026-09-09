package com.github.leawind.thirdperson.mixin;

import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@SuppressWarnings("unused")
@Mixin(GameRenderer.class)
public interface GameRendererInvoker {
  /*? if <1.21.2 {*/
  /*@Invoker("getFov")
  double invokeGetFov(Camera camera, float partialTick, boolean considerUserOption);*/
  /*?} else if <26.1 {*/
  /*@Invoker("getFov")
  float invokeGetFov(Camera camera, float partialTick, boolean considerUserOption);*/
  /*?}*/
}
