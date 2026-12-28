package com.github.leawind.thirdperson.util;

import com.github.leawind.thirdperson.ThirdPerson;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.github.leawind.thirdperson.lib.inventory.event.EventEmitter;
import java.util.Collection;
import java.util.HashSet;
import java.util.Optional;
import java.util.function.Predicate;
/*? if >=26.4 {*/
import net.minecraft.commands.ParseContext;
import net.minecraft.commands.arguments.ValidationWrapper;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.world.flag.FeatureFlagSet;
/*?} else {*/
/*import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.Commands;*/
/*?}*/
import net.minecraft.commands.arguments.item.ItemPredicateArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class ItemPredicateUtil {

  /** 用来解析物品谓词，语法和命令中的物品谓词参数相同（例如 {@code /clear } 命令） */
  /*? if >=26.4 {*/
  private static @Nullable ParseContext PARSE_CONTEXT = null;
  /*?} else {*/
  /*private static @Nullable ItemPredicateArgument ITEM_PREDICATE_ARGUMENT = null;*/
  /*?}*/

  public static final EventEmitter<Void> ON_INITIALIZED = new EventEmitter<>();

  /*? if >=26.4 {*/
  /** 使用客户端世界的注册表与特性集初始化物品谓词解析上下文。 */
  public static void init(RegistryAccess registryAccess, FeatureFlagSet enabledFeatures) {
    PARSE_CONTEXT =
        new ParseContext.Simple(
            PermissionSet.NO_PERMISSIONS,
            registryAccess.filterFeatures(enabledFeatures),
            enabledFeatures,
            ValidationWrapper.Provider.IMMEDIATE);
    ON_INITIALIZED.emit();
  }
  /*?} else {*/
  /*public static void init(CommandBuildContext context) {
    ITEM_PREDICATE_ARGUMENT = ItemPredicateArgument.itemPredicate(context);
    ON_INITIALIZED.emit();
  }*/
  /*?}*/

  public static boolean isInitialized() {
    /*? if >=26.4 {*/
    return PARSE_CONTEXT != null;
    /*?} else {*/
    /*return ITEM_PREDICATE_ARGUMENT != null;*/
    /*?}*/
  }

  /**
   * 使用 {@link ItemPredicateArgument} 解析物品谓词
   *
   * @param pattern 物品谓词表达式，语法和命令中的物品谓词参数相同（例如 {@code /clear } 命令）
   * @return 物品谓词
   * @throws IllegalStateException 还未初始化
   * @throws CommandSyntaxException 语法错误
   */
  public static Predicate<ItemStack> parse(String pattern)
      throws IllegalStateException, CommandSyntaxException {
    /*? if >=26.4 {*/
    if (PARSE_CONTEXT == null) {
      throw new IllegalStateException(
          "ItemPredicateArgument parse context has not been initialized yet.");
    }
    return ItemPredicateArgument.INSTANCE.parse(new StringReader(pattern), PARSE_CONTEXT);
    /*?} else {*/
    /*if (ITEM_PREDICATE_ARGUMENT == null) {
      throw new IllegalStateException("ItemPredicateArgument has not been initialized yet.");
    }
    return ITEM_PREDICATE_ARGUMENT.parse(new StringReader(pattern));*/
    /*?}*/
  }

  /**
   * 解析所有物品谓词表达式，跳过语法错误的，返回物品谓词集合
   *
   * @throws IllegalStateException {@link #ITEM_PREDICATE_ARGUMENT} 还未初始化
   */
  public static Collection<Predicate<ItemStack>> parseAll(@NotNull Iterable<String> patterns)
      throws IllegalStateException {
    var set = new HashSet<Predicate<ItemStack>>();
    for (var pattern : patterns) {
      try {
        set.add(parse(pattern));
      } catch (CommandSyntaxException e) {
        ThirdPerson.LOGGER.error(
            "Skip invalid item pattern: {}, because {}", pattern, e.getMessage());
      }
    }
    return set;
  }

  public static @NotNull Optional<Component> supplyError(String pattern) {
    try {
      parse(pattern);
      return Optional.empty();
    } catch (IllegalStateException e) {
      return Optional.empty();
    } catch (CommandSyntaxException e) {
      return Optional.of(Component.literal(e.getMessage()));
    }
  }

  @SafeVarargs
  public static boolean anyMatches(
      @NotNull ItemStack itemStack, Iterable<Predicate<ItemStack>> @NotNull ... predicatesList) {
    if (itemStack.isEmpty()) {
      return false;
    }
    for (var predicates : predicatesList) {
      for (var predicate : predicates) {
        if (predicate.test(itemStack)) {
          return true;
        }
      }
    }
    return false;
  }
}
