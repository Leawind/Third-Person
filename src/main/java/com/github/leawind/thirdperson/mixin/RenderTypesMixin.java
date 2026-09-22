package com.github.leawind.thirdperson.mixin;

import com.github.leawind.thirdperson.ThirdPerson;
import com.github.leawind.thirdperson.ThirdPersonStatus;
import com.github.leawind.thirdperson.core.EntityAgent;
import com.github.leawind.thirdperson.util.annotation.VersionSensitive;
/*? if <26.1 {*/
/*import java.util.function.Function;
import net.minecraft.util.Util;
import org.spongepowered.asm.mixin.Unique;*/
/*?}*/
import net.minecraft.client.Minecraft;
/*? if >=1.21.11 {*/
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
/*?} else {*/
/*import net.minecraft.client.renderer.RenderType;*/
/*?}*/
/*? if >=1.21.11 && <26.1 {*/
/*import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.LayeringTransform;
import net.minecraft.client.renderer.rendertype.RenderSetup;*/
/*?}*/
/*? if <1.21.5 {*/
/*import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.RenderStateShard;*/
/*?}*/
/*? if >=1.21.2 && <1.21.5 {*/
import net.minecraft.util.TriState;
/*?}*/
import net.minecraft.resources.Identifier;
import net.minecraft.util.TimeUtil;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@SuppressWarnings("unused")
@Mixin(value = RenderTypes.class, priority = 2000)
public class RenderTypesMixin /*? if <1.21.5 {*/
/*extends RenderStateShard*//*?}*/ {
  /*? if <1.21.5 {*/
  /*@Unique
  private static final Function<Identifier, RenderType> ARMOR_CUTOUT_NO_CULL_TRANSLUCENT =
      Util.memoize(
          (resourceLocation) -> {
            var compositeState =
                RenderType.CompositeState.builder()
                    .setShaderState(RENDERTYPE_ARMOR_CUTOUT_NO_CULL_SHADER)
                    .setTextureState(
                        new RenderStateShard.TextureStateShard(
                            resourceLocation, TriState.FALSE, false))
                    .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                    .setCullState(NO_CULL)
                    .setLightmapState(LIGHTMAP)
                    .setOverlayState(OVERLAY)
                    .setLayeringState(VIEW_OFFSET_Z_LAYERING)
                    .setDepthTestState(LEQUAL_DEPTH_TEST)
                    .createCompositeState(true);

            return RenderType.CompositeRenderType.create(
                "armor_cutout_no_cull",
                DefaultVertexFormat.NEW_ENTITY,
                VertexFormat.Mode.QUADS,
                1536,
                true,
                false,
                compositeState);
          });

  @SuppressWarnings("unused")
  public RenderTypesMixin(String name, Runnable setupState, Runnable clearState) {
    super(name, setupState, clearState);
  }*/
  /*?} else if <1.21.11 {*/
  /*@Unique
  private static final Function<Identifier, RenderType> ARMOR_CUTOUT_NO_CULL_TRANSLUCENT =
      Util.<Identifier, RenderType>memoize(RenderType::entityTranslucent);*/
  /*?} else if <26.1 {*/
  /*@Unique
  private static final Function<Identifier, RenderType> ARMOR_CUTOUT_NO_CULL_TRANSLUCENT =
      Util.memoize(
          identifier -> {
            RenderSetup renderSetup =
                RenderSetup.builder(RenderPipelines.ARMOR_CUTOUT_NO_CULL)
                    .withTexture("Sampler0", identifier)
                    .useLightmap()
                    .useOverlay()
                    .sortOnUpload()
                    .setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
                    .affectsCrumbling()
                    .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
                    .createRenderSetup();
            return RenderType.create("armor_cutout_no_cull_translucent", renderSetup);
          });*/
  /*?}*/

  /**
   * 对盔甲和鞘翅使用自定义的 RenderType 提供器，实现半透明效果
   *
   * <p>将 NO_TRANSPARENCY 改成了 TRANSLUCENT_TRANSPARENCY
   *
   * <p>see ModelPartCubeMixin#compile(float)
   *
   * <p>
   *
   * @see EntityAgent#getSmoothOpacity(float)
   */
  @VersionSensitive
  @Inject(
      method = "armorCutoutNoCull",
      at =
          @At(
              value = "HEAD",
              target = "Ljava/util/function/Function;apply(Ljava/lang/Object;)Ljava/lang/Object;"),
      cancellable = true)
  private static void setTransparencyState(
      Identifier resourceLocation, @NotNull CallbackInfoReturnable<RenderType> ci) {
    // 靴子阶段 Sheets.<clinit> 会调用 armorCutoutNoCull，此时 Minecraft 实例还不存在，
    // 必须先判断模组可用性，再读取实例上的 partialTick
    if (!ThirdPerson.isAvailable() || !ThirdPersonStatus.isRenderingInThirdPerson()) {
      return;
    }
    /*? if >=1.20.2 {*/
    var partialTick =
        (float)
            (Minecraft.getInstance().getFrameTimeNs()
                / TimeUtil.NANOSECONDS_PER_MILLISECOND);
    /*?} else {*/
    /*var partialTick = Minecraft.getInstance().getFrameTime();*/
    /*?}*/
    if (ThirdPersonStatus.useCameraEntityOpacity(partialTick)) {
      /*? if >=26.3 {*/
      // 26.3 移除了 RenderTypes.armorTranslucent，改用最接近的等价物
      ci.setReturnValue(RenderTypes.entityTranslucent(resourceLocation));
      /*?} else if >=26.1 {*/
      /*ci.setReturnValue(RenderTypes.armorTranslucent(resourceLocation));*/
      /*?} else {*/
      /*ci.setReturnValue(ARMOR_CUTOUT_NO_CULL_TRANSLUCENT.apply(resourceLocation));*/
      /*?}*/
      ci.cancel();
    }
  }
}
