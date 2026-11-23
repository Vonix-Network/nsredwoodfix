package network.vonix.nsredwoodfix.mixin;

import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Skips redwood branch decoration when the tree has no leaf positions.
 *
 * <p>Vanilla {@code TreeFeature.place} accepts a tree when <em>either</em> logs or leaves were placed
 * ({@code if (!ok || (logs.isEmpty() && leaves.isEmpty())) return false;}). Nature's Spirit's
 * {@code RedwoodBranchTreeDecorator.place} then assumes both lists are non-empty and calls
 * {@code leaves().get(0)} inside the stream predicate. A tree whose trunk placed but whose foliage
 * was fully obstructed therefore throws {@code IndexOutOfBoundsException: Index (0) is greater than
 * or equal to list size (0)} during feature placement.
 *
 * <p>This guard returns before that assumption when either list is empty. It does not alter any
 * block, tree shape, or biome; normal Nature's Spirit redwoods always have leaf positions and keep
 * their branches.
 */
@Mixin(targets = "net.hibiscus.naturespirit.world.tree_decorator.RedwoodBranchTreeDecorator", remap = false)
public abstract class RedwoodBranchTreeDecoratorMixin {

    @Inject(method = "place", at = @At("HEAD"), cancellable = true, remap = false)
    private void nsredwoodfix$skipWhenAnchorListsEmpty(TreeDecorator.Context context, CallbackInfo ci) {
        if (context.logs().isEmpty() || context.leaves().isEmpty()) {
            ci.cancel();
        }
    }
}
