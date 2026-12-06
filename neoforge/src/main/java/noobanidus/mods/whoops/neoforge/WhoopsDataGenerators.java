package noobanidus.mods.whoops.neoforge;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import noobanidus.mods.whoops.common.WhoopsAPI;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

@EventBusSubscriber(modid = WhoopsAPI.MODID)
public class WhoopsDataGenerators {
  @SubscribeEvent
  public static void gatherData(GatherDataEvent event) {
    if (event.includeServer()) {
      ExistingFileHelper helper = event.getExistingFileHelper();
      DataGenerator gen = event.getGenerator();
      event.getGenerator().addProvider(true, new BlockTags(gen.getPackOutput(), event.getLookupProvider(), helper));
    }
  }

  public static class BlockTags extends BlockTagsProvider {
    public BlockTags(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, @Nullable ExistingFileHelper existingFileHelper) {
      super(output, lookupProvider, WhoopsAPI.MODID, existingFileHelper);
    }

    @Override
    public String getName() {
      return "Whoops Tags";
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
      tag(WhoopsAPI.WHOOPS_BLOCKS)
          .addOptional(WhoopsAPI.rl("botania", "pure_daisy"))
          .addOptional(WhoopsAPI.rl("botania", "floating_pure_daisy"))
      // For testing porpoises
/*          .addOptional(ResourceLocation.withDefaultNamespace("torch"))*/;
    }
  }
}
