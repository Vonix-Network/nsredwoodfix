package network.vonix.nsredwoodfix.mixin;

import java.util.List;
import java.util.Set;
import network.vonix.nsredwoodfix.NSRedwoodFixSupport;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/**
 * Applies the redwood branch guard only to the Nature's Spirit 2.3.x builds whose
 * {@code RedwoodBranchTreeDecorator.place} shape was inspected.
 *
 * <p>The guard is a HEAD injection that skips branch decoration when the tree's log or leaf list is
 * empty. It changes no blocks and no tree shape. On an absent or unrecognised Nature's Spirit build
 * the mixin is not applied, so this companion cannot become a new crash source.
 *
 * <p>All state lives in {@code NSRedwoodFixSupport}, which sits outside this mixin package because
 * Mixin forbids an outside class from referencing one inside it.
 */
public final class NSRedwoodFixMixinPlugin implements IMixinConfigPlugin {

    private static volatile boolean decided = false;

    @Override
    public void onLoad(String mixinPackage) {
        NSRedwoodFixSupport.decide();
        decided = true;
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (!decided) {
            NSRedwoodFixSupport.decide();
            decided = true;
        }
        if (!NSRedwoodFixSupport.guardActive()) {
            NSRedwoodFixSupport.warnSkipOnce();
            return false;
        }
        return true;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName,
                         IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName,
                          IMixinInfo mixinInfo) {
    }
}
