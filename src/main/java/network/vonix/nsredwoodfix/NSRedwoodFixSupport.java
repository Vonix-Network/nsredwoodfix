package network.vonix.nsredwoodfix;

import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Shared, non-mixin support state for the redwood branch guard.
 *
 * <p>Deliberately lives outside {@code network.vonix.nsredwoodfix.mixin}: Mixin refuses to let a
 * class outside a declared mixin package reference a class inside it, so the plugin and the mod
 * entrypoint both talk to this class instead of to each other.
 */
public final class NSRedwoodFixSupport {

    /** Nature's Spirit line whose {@code RedwoodBranchTreeDecorator.place} shape was inspected. */
    private static final String SUPPORTED_PREFIX = "2.3.";

    private static final Logger LOG = LoggerFactory.getLogger("nsredwoodfix/mixin");

    private static volatile boolean active = false;
    private static volatile boolean warned = false;

    private NSRedwoodFixSupport() {
    }

    /** Resolves the loaded Nature's Spirit version, or {@code null} when it is absent. */
    public static String detectNaturesSpiritVersion() {
        try {
            var modFile = net.neoforged.fml.loading.FMLLoader.getLoadingModList()
                    .getModFileById("natures_spirit");
            return modFile == null ? null : modFile.versionString();
        } catch (Throwable t) {
            // Loading list not ready this early: do not guess.
            return null;
        }
    }

    /** Decides once, during mixin config load, whether the guard may apply. */
    public static synchronized boolean decide() {
        String version = detectNaturesSpiritVersion();
        if (version == null) {
            LOG.info("[nsredwoodfix] Nature's Spirit not present; redwood branch guard has nothing to patch.");
            return false;
        }
        if (!version.toLowerCase(Locale.ROOT).startsWith(SUPPORTED_PREFIX)) {
            warnOnce("Nature's Spirit " + version + " is not a 2.3.x build; the redwood branch guard is "
                    + "skipped and Nature's Spirit is left unchanged.");
            return false;
        }
        active = true;
        LOG.info("[nsredwoodfix] Nature's Spirit {} accepted; redwood branch guard enabled.", version);
        return true;
    }

    /** True when the guard was allowed to apply. */
    public static boolean guardActive() {
        return active;
    }

    public static void warnSkipOnce() {
        if (!warned && detectNaturesSpiritVersion() != null) {
            warnOnce("redwood branch guard not applied (unrecognised Nature's Spirit build); "
                    + "Nature's Spirit is left unchanged.");
        }
    }

    private static void warnOnce(String message) {
        if (!warned) {
            warned = true;
            LOG.warn("[nsredwoodfix] {}", message);
        }
    }
}
