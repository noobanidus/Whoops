package noobanidus.mods.whoops.common;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.DirectionalPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.List;

public class WhoopsAPI {
  public static final String MODID = "whoops";

  public static final TagKey<Block> WHOOPS_BLOCKS = TagKey.create(Registries.BLOCK, WhoopsAPI.rl("whoops_blocks"));

  public final static Logger LOG = LogManager.getLogger(MODID);

  private static final double MARGIN = 0.05;

  private static final int[][] OFFSETS = {
      {-1, -1}, {-1, 0}, {-1, 1},
      {0, -1}, {0, 1},
      {1, -1}, {1, 0}, {1, 1}
  };

  public static ResourceLocation rl(String path) {
    return rl(MODID, path);
  }

  public static ResourceLocation rl(String namespace, String path) {
    return ResourceLocation.fromNamespaceAndPath(namespace, path);
  }

  public static InteractionResult onRightClick(InteractionHand curHand, Player player, BlockPos pos, Level level, BlockHitResult hitResult) {
    if (curHand != InteractionHand.MAIN_HAND) {
      return InteractionResult.PASS;
    }

    if (player.isCrouching() || player.isSpectator()) {
      return InteractionResult.PASS;
    }

    ItemStack item = player.getItemInHand(curHand);
    if (item.isEmpty() || !(item.getItem() instanceof BlockItem iBlock)) {
      return InteractionResult.PASS;
    }

    BlockState curStateAt = level.getBlockState(pos);
    if (!curStateAt.is(WhoopsAPI.WHOOPS_BLOCKS)) {
      return InteractionResult.PASS;
    }

    BlockState state = iBlock.getBlock().defaultBlockState();
    Vec3 eye = player.getEyePosition();

    BlockPos chosen = null;
    boolean potentialEntityObstruction = false;
    List<BlockPos> otherPotentials = new ArrayList<>();

    for (int[] offset : OFFSETS) {
      BlockPos potential = pos.offset(offset[0], 0, offset[1]);

      if (!state.canSurvive(level, potential)) {
        continue;
      }

      if (!level.isEmptyBlock(potential) && !level.getBlockState(potential)
          .canBeReplaced(new DirectionalPlaceContext(level, potential, Direction.DOWN, item, Direction.DOWN))) {
        continue;
      }

      if (!level.isUnobstructed(state, potential, CollisionContext.empty())) {
        potentialEntityObstruction = true;
        continue;
      }

      // Claude came up with this one. It means that this potential position is less likely to directly block line of sight of the pure daisy and thus prevent easy clicking 8 times to place a ring.
      boolean pastX = offset[0] == 0 || (offset[0] > 0 ? eye.x > pos.getX() + 1 - MARGIN : eye.x < pos.getX() + MARGIN);
      boolean pastZ = offset[1] == 0 || (offset[1] > 0 ? eye.z > pos.getZ() + 1 - MARGIN : eye.z < pos.getZ() + MARGIN);

      if (!(pastX && pastZ)) {
        chosen = potential;
        break;
      }

      otherPotentials.add(potential);
    }

    if (chosen == null && !otherPotentials.isEmpty()) {
      Vec3 hit = hitResult.getLocation();
      VoxelShape shape = curStateAt.getShape(level, pos);
      Vec3 centre = shape.isEmpty() ? Vec3.atCenterOf(pos) : shape.bounds().move(pos).getCenter();

      chosen = otherPotentials.get(0);

      for (BlockPos candidate : otherPotentials) {
        AABB box = new AABB(candidate).inflate(MARGIN);
        if (box.clip(eye, hit).isEmpty() && box.clip(eye, centre).isEmpty()) {
          chosen = candidate;
          break;
        }
      }
    }

    if (chosen != null) {
      if (!level.isClientSide()) {
        iBlock.place(new DirectionalPlaceContext(level, chosen, Direction.DOWN, item, Direction.DOWN));
      }
      return InteractionResult.SUCCESS;
/*      event.setCanceled(true);
      event.setCancellationResult(InteractionResult.SUCCESS);*/
    } else if (potentialEntityObstruction) {
      return InteractionResult.FAIL;
/*      event.setCanceled(true);
      event.setCancellationResult(InteractionResult.FAIL);*/
    } else {
      return InteractionResult.PASS;
    }
  }
}
