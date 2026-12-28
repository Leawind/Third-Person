package com.github.leawind.thirdperson.platform.neoforge;

/*? if neoforge && >=1.21.4 {*/
/*import com.github.leawind.thirdperson.ThirdPerson;
import com.github.leawind.thirdperson.ThirdPersonConstants;
import com.github.leawind.thirdperson.ThirdPersonKeys;
import com.github.leawind.thirdperson.ThirdPersonResources;
import dev.architectury.event.events.client.ClientLifecycleEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.AddClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;

@SuppressWarnings("unused")
@Mod(value = ThirdPersonConstants.MOD_ID, dist = net.neoforged.api.distmarker.Dist.CLIENT)
public final class ThirdPersonNeoForgeClient {
  public ThirdPersonNeoForgeClient(IEventBus modBus) {
    ClientLifecycleEvent.CLIENT_STARTED.register(ThirdPerson::init);
    // RegisterKeyMappingsEvent and AddClientReloadListenersEvent are mod-bus events;
    // subscribing on the game bus is rejected by NeoForge, and deferring until
    // CLIENT_STARTED misses both initial resource reload and key mapping registration.
    modBus.addListener(ThirdPersonNeoForgeClient::onRegisterKeyMappings);
    modBus.addListener(ThirdPersonNeoForgeClient::onAddClientReloadListeners);
  }

  private static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
    ThirdPersonKeys.register(event::register);
  }

  private static void onAddClientReloadListeners(AddClientReloadListenersEvent event) {
    event.addListener(
        ThirdPersonResources.ITEM_PREDICATE_MANAGER_ID,
        ThirdPersonResources.itemPredicateManager);
  }
}*/
/*?}*/

/*? if neoforge && >=1.20.5 && <1.21.4 {*/
/*import com.github.leawind.thirdperson.ThirdPerson;
import com.github.leawind.thirdperson.ThirdPersonConstants;
import com.github.leawind.thirdperson.ThirdPersonKeys;
import com.github.leawind.thirdperson.ThirdPersonResources;
import dev.architectury.event.events.client.ClientLifecycleEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;

@SuppressWarnings("unused")
@Mod(value = ThirdPersonConstants.MOD_ID, dist = net.neoforged.api.distmarker.Dist.CLIENT)
public final class ThirdPersonNeoForgeClient {
  public ThirdPersonNeoForgeClient(IEventBus modBus) {
    ClientLifecycleEvent.CLIENT_STARTED.register(ThirdPerson::init);
    modBus.addListener(ThirdPersonNeoForgeClient::onRegisterKeyMappings);
    modBus.addListener(ThirdPersonNeoForgeClient::onRegisterClientReloadListeners);
  }

  private static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
    ThirdPersonKeys.register(event::register);
  }

  private static void onRegisterClientReloadListeners(RegisterClientReloadListenersEvent event) {
    event.registerReloadListener(ThirdPersonResources.itemPredicateManager);
  }
}*/
/*?}*/

/*? if neoforge && <1.20.5 {*/
/*import com.github.leawind.thirdperson.ThirdPerson;
import com.github.leawind.thirdperson.ThirdPersonConstants;
import com.github.leawind.thirdperson.ThirdPersonKeys;
import com.github.leawind.thirdperson.ThirdPersonResources;
import dev.architectury.event.events.client.ClientLifecycleEvent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;

@SuppressWarnings("unused")
@Mod(value = ThirdPersonConstants.MOD_ID)
public final class ThirdPersonNeoForgeClient {
  public ThirdPersonNeoForgeClient(IEventBus modBus) {
    if (FMLEnvironment.dist != Dist.CLIENT) {
      return;
    }
    ClientLifecycleEvent.CLIENT_STARTED.register(ThirdPerson::init);
    modBus.addListener(ThirdPersonNeoForgeClient::onRegisterKeyMappings);
    modBus.addListener(ThirdPersonNeoForgeClient::onRegisterClientReloadListeners);
  }

  private static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
    ThirdPersonKeys.register(event::register);
  }

  private static void onRegisterClientReloadListeners(RegisterClientReloadListenersEvent event) {
    event.registerReloadListener(ThirdPersonResources.itemPredicateManager);
  }
}*/
/*?}*/
