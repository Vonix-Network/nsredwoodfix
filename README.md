# Nature's Spirit Redwood Branch Guard

Standalone, server-safe NeoForge 1.21.1 companion patch for a world-generation crash in
**Nature's Spirit 2.3.2-1.21.1**.

- Mod id: `nsredwoodfix`
- Artifact: `nsredwoodfix-1.21.1-1.0.0.jar`
- Host mod (optional dependency, never bundled): Nature's Spirit `2.3.2-1.21.1`
  (`ec2b901b6707f2d0c56341135855302b74ccf5b095804fbcd17f7e42d24b7de7`)

## Why this exists

`net.hibiscus.naturespirit.world.tree_decorator.RedwoodBranchTreeDecorator.place` indexes both of the
tree context's position lists without checking them:

```java
List<BlockPos> list = generator.logs();
List<BlockPos> list2 = generator.leaves();
list.stream().filter((pos) ->
        pos.getY() < list2.get(0).getY() - 2 && pos.getY() > list.get(0).getY() + 2)
    .forEach(...);
```

Vanilla `TreeFeature.place` accepts a tree when **either** the log list or the leaf list is
non-empty:

```java
if (!ok || (logs.isEmpty() && leaves.isEmpty())) {
    return false;
}
```

So a tree whose trunk placed but whose foliage found no free position reaches the decorator with an
empty `leaves()` list, and `list2.get(0)` throws:

```
java.lang.IndexOutOfBoundsException: Index (0) is greater than or equal to list size (0)
    at it.unimi.dsi.fastutil.objects.ObjectArrayList.get(ObjectArrayList.java:381)
    at ...RedwoodBranchTreeDecorator.lambda$place$3(RedwoodBranchTreeDecorator.java:39)
```

Infinite Dimensions makes this reproducible at scale: it picks a Nature's Spirit redwood as a
biome's default tree and restricts placement to a single surface block, so trunk-only trees are
common. The exception surfaces as `ReportedException: Feature placement` on the chunk source main
thread and takes the whole server down.

## Patch behaviour

`RedwoodBranchTreeDecoratorMixin` is a single `@Inject` at `HEAD` of `place`. When either
`context.logs()` or `context.leaves()` is empty it cancels branch decoration for that one tree and
returns normally.

- The trunk and any foliage that did place are untouched — the decorator never placed them.
- Redwoods with normal foliage keep their branches; the guard does not change probability,
  providers, blocks, biomes, or tree shape.
- No other decorator, feature, or vanilla class is patched.

## Fail-safe requirements (all verified)

| Requirement | Implementation |
|---|---|
| Must not crash when Nature's Spirit is absent | `nsredwoodfix.mixins.json` has `"required": false` and `injectors.defaultRequire = 0`; the mixin targets the class by name, so there is nothing to resolve |
| Must not crash on an unexpected Nature's Spirit version | `NSRedwoodFixMixinPlugin` accepts only `2.3.x`; anything else logs one WARN and applies nothing |
| Must not hard-fail on load | No refmap, no `@Shadow`, no access transformer; the callback takes only vanilla types |
| Server and client | `side = "BOTH"` for the dependency; the patch is server-side worldgen and does nothing on a client |
| Client with the server | `displayTest = "IGNORE_ALL_VERSION"` — a client never needs the jar |
| Honest logging | The entrypoint logs `active` only when the plugin actually allowed the mixin; otherwise `inactive` |

Mixin package ownership is gated at build time: `verifyMixinPackageOwnership` fails the build if any
class outside `network.vonix.nsredwoodfix.mixin` references that package, because Mixin refuses such
a reference at class-load time (runtime-only failure).

## Build

Point `ns_jar` in `gradle.properties` at your inspected copy of `natures_spirit-2.3.2-1.21.1.jar`
(the build pins its SHA-256, so a different build is refused, not silently accepted):

```bash
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64
export PATH="$JAVA_HOME/bin:$PATH"
./gradlew clean build --no-daemon
```

`verifyNaturesSpiritPin` refuses to build against any jar whose name or SHA-256 differs from the
inspected `natures_spirit-2.3.2-1.21.1.jar`, so the artifact cannot silently drift onto a different
host build.

## Install on a server

1. Stop the server; make a verified backup of `world/` and `mods/`.
2. Copy `nsredwoodfix-1.21.1-1.0.0.jar` into `mods/`. Keep Nature's Spirit installed and unmodified.
3. Start the server and confirm the log contains:

   `[nsredwoodfix] Nature's Spirit 2.3.2-1.21.1 accepted; redwood branch guard enabled.`

   and then `[nsredwoodfix] active: redwood branch decoration is skipped only when a tree has no leaf positions`.

If Nature's Spirit is absent or outside `2.3.x`, the log says `inactive: no supported Nature's
Spirit build present, nothing is patched` and no class is transformed.

## Verification evidence

Deterministic decorator-level probe (a separate throwaway `nsredwoodprobe` mod that contains no
fix) constructs the real `TreeDecorator.Context` twice and calls the real decorator:

| Run | `EMPTY_LEAVES` | `NORMAL_BRANCH_BLOCKS` |
|---|---|---|
| baseline (no guard) | `threw=true  java.lang.IndexOutOfBoundsException: Index (0) is greater than or equal to list size (0)` | `15` |
| patched (guard applied) | `threw=false` | `15` |

The packaged mixin application line was read from a real dedicated-server boot:

```
Mixing RedwoodBranchTreeDecoratorMixin from nsredwoodfix.mixins.json into
    net.hibiscus.naturespirit.world.tree_decorator.RedwoodBranchTreeDecorator
```

## Not fixed here

- **No upstream release fixes this.** Team-Hibiscus/NaturesSpirit `1.21.1` head `bbab06a`
  (2026-11-09) declares `mod_version=2.3.3-1.21.1`, but `RedwoodBranchTreeDecorator.java` is
  unchanged from the 2.3.2 build and no 2.3.3 file is published on Modrinth. Re-check on the next
  release; if upstream adds the guard, drop this jar rather than keeping it.
- **No Nature's Spirit config toggle** disables redwood generation or this decorator specifically;
  `[biome] has_redwood_forest` only controls whether the two redwood biomes register.
- This jar does not change Infinite Dimensions' tree selection. Chunks that already failed to
  generate will generate normally on next load once the guard is present.

## License

LGPL-3.0-or-later. Nature's Spirit is All Rights Reserved and is never bundled, shaded, or
redistributed here.
