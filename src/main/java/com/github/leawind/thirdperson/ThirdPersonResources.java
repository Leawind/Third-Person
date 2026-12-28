package com.github.leawind.thirdperson;

import com.github.leawind.thirdperson.resources.ItemPredicateManager;
import dev.architectury.registry.ReloadListenerRegistry;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;

/** 自定义资源包 */
public final class ThirdPersonResources {
  public static final ItemPredicateManager itemPredicateManager = new ItemPredicateManager();

  public static final Identifier ITEM_PREDICATE_MANAGER_ID =
      /*? if >=1.20.5 {*/
      Identifier.fromNamespaceAndPath(ThirdPersonConstants.MOD_ID, ItemPredicateManager.ID);
      /*?} else {*/
      /*new net.minecraft.resources.ResourceLocation(
          ThirdPersonConstants.MOD_ID, ItemPredicateManager.ID);*/
      /*?}*/

  public static void register() {
    ReloadListenerRegistry.register(
        PackType.CLIENT_RESOURCES,
        ThirdPersonResources.itemPredicateManager,
        ITEM_PREDICATE_MANAGER_ID);
  }
}
