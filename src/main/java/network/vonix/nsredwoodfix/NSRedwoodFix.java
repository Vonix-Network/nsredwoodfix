package network.vonix.nsredwoodfix;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Compatibility patch for Nature's Spirit 2.3.x redwood branch decoration.
 *
 * <p>The actual patch is the server-safe mixin in {@code RedwoodBranchTreeDecoratorMixin}. This
 * entrypoint intentionally registers no blocks, items, entities, payloads, commands, or gameplay
 * events.
 */
@Mod(NSRedwoodFix.MODID)
public final class NSRedwoodFix {

    public static final String MODID = "nsredwoodfix";
    private static final Logger LOGGER = LoggerFactory.getLogger(MODID);

    public NSRedwoodFix(IEventBus modBus, ModContainer container) {
        // Report only what the mixin plugin actually decided, so a server without Nature's
        // Spirit never logs a claim that a guard is protecting it.
        if (NSRedwoodFixSupport.guardActive()) {
            LOGGER.info("[{}] active: redwood branch decoration is skipped only when a tree has no leaf positions", MODID);
        } else {
            LOGGER.info("[{}] inactive: no supported Nature's Spirit build present, nothing is patched", MODID);
        }
    }
}
