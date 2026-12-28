package com.github.leawind.thirdperson.platform.forge;

/*? if forge {*/
/*import com.github.leawind.thirdperson.ThirdPerson;
import com.github.leawind.thirdperson.ThirdPersonConstants;
import com.github.leawind.thirdperson.ThirdPersonKeys;
import com.github.leawind.thirdperson.ThirdPersonResources;
import dev.architectury.event.events.client.ClientLifecycleEvent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;

@SuppressWarnings("unused")
@Mod(ThirdPersonConstants.MOD_ID)
public final class ThirdPersonForge {
  public ThirdPersonForge() {
    if (FMLEnvironment.dist != Dist.CLIENT) {
      return;
    }
    ClientLifecycleEvent.CLIENT_STARTED.register(ThirdPerson::init);
  }

  @Mod.EventBusSubscriber(
      modid = ThirdPersonConstants.MOD_ID,
      value = Dist.CLIENT,
      bus = Mod.EventBusSubscriber.Bus.MOD)
  public static class EventHandler {

    @SubscribeEvent
    public static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
      ThirdPersonKeys.register(event::register);
    }

    @SubscribeEvent
    public static void onRegisterClientReloadListeners(RegisterClientReloadListenersEvent event) {
      event.registerReloadListener(ThirdPersonResources.itemPredicateManager);
    }
  }
}
*//*? }*/
