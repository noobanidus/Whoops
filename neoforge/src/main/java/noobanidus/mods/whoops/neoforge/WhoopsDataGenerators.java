package noobanidus.mods.whoops.neoforge;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.KeyTagProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import noobanidus.mods.whoops.common.WhoopsAPI;

import java.util.concurrent.CompletableFuture;

@EventBusSubscriber(modid = WhoopsAPI.MODID)
public class WhoopsDataGenerators {
  @SubscribeEvent
  public static void gatherData(GatherDataEvent.Client event) {
    DataGenerator gen = event.getGenerator();
    event.getGenerator().addProvider(true, new BlockTags(gen.getPackOutput(), event.getLookupProvider()));
  }

  public static class BlockTags extends KeyTagProvider<Block> {
    public BlockTags(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
      super(output, Registries.BLOCK, lookupProvider, WhoopsAPI.MODID);
    }

    @Override
    public String getName() {
      return "Whoops Tags";
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
      tag(WhoopsAPI.WHOOPS_BLOCKS)
          .addOptional(ResourceKey.create(Registries.BLOCK, WhoopsAPI.rl("botania", "pure_daisy")))
          .addOptional(ResourceKey.create(Registries.BLOCK, WhoopsAPI.rl("botania", "floating_pure_daisy")))
      // For testing porpoises
/*                .addOptional(ResourceKey.create(Registries.BLOCK, Identifier.withDefaultNamespace("torch")))*/;
    }
  }
}
