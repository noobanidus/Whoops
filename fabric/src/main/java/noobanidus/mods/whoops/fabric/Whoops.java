package noobanidus.mods.whoops.fabric;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.world.InteractionResult;
import noobanidus.mods.whoops.common.WhoopsAPI;

public class Whoops implements ModInitializer {
  @Override
  public void onInitialize() {
    UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
      if (player instanceof FakePlayer) {
        return InteractionResult.PASS;
      }

      return WhoopsAPI.onRightClick(hand, player, hitResult.getBlockPos(), world, hitResult);
    });
  }
}
