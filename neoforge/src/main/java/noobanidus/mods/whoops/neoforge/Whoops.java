package noobanidus.mods.whoops.neoforge;

import net.minecraft.world.InteractionResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import noobanidus.mods.whoops.common.WhoopsAPI;

@Mod(WhoopsAPI.MODID)
@EventBusSubscriber(modid = WhoopsAPI.MODID)
public class Whoops {
  public Whoops() {
  }

  @SubscribeEvent
  public static void onDaisyRightClick(PlayerInteractEvent.RightClickBlock event) {
    if (event.getUseBlock() == TriState.FALSE || event.getUseItem() == TriState.FALSE) {
      return;
    }

    if (event.getEntity() instanceof FakePlayer) {
      return;
    }

    var result = WhoopsAPI.onRightClick(event.getHand(), event.getEntity(), event.getPos(), event.getLevel(), event.getHitVec());

    if (result == InteractionResult.SUCCESS) {
      event.setCanceled(true);
      event.setCancellationResult(InteractionResult.SUCCESS);
    } else if (result == InteractionResult.FAIL) {
      event.setCanceled(true);
      event.setCancellationResult(InteractionResult.FAIL);
    }
  }
}