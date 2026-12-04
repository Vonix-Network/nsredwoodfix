# Changelog

All notable changes to this project are documented here. Format follows Keep a Changelog; this
project uses semantic versioning.

## [Unreleased]

### Added

- Tag-triggered GitHub Actions release workflow (`.github/workflows/release.yml`): builds the jar on JDK 21 and publishes the GitHub release with SHA-256 checksums. No code changes.

### Fixed

- Gradle wrapper network timeout raised from 10s to 120s: the default 10s timeout aborts the Gradle distribution download on slow connections, which failed the first v1.0.0 release build.
Builds no longer require a local server-pack path: the pinned host jar is downloaded from Modrinth and hash-verified when no local jar is provided, so GitHub Actions can build the release. The local jar override still wins when present.


## [1.0.0] - 2026-11-23

### Added

- `RedwoodBranchTreeDecoratorMixin`: a single `@Inject` at `HEAD` of
  `RedwoodBranchTreeDecorator#place` that cancels branch decoration when the tree context's log or
  leaf position list is empty, instead of letting `leaves().get(0)` throw
  `IndexOutOfBoundsException` during feature placement.
- `NSRedwoodFixMixinPlugin`: applies the guard only when `natures_spirit` `2.3.x` is the loaded
  build; otherwise logs one WARN and leaves Nature's Spirit untouched.
- `NSRedwoodFixSupport`: non-mixin support state, kept outside the mixin package because Mixin
  forbids an outside class from referencing a declared mixin package.
- `verifyNaturesSpiritPin` build task: refuses to compile against any jar whose filename or SHA-256
  differs from the inspected `natures_spirit-2.3.2-1.21.1.jar`.
- `verifyMixinPackageOwnership` build task: fails the build if a class outside the mixin package
  references it (a runtime-only failure otherwise).

### Behaviour

- Trunk and already-placed foliage are unchanged; only branch decoration is skipped, and only for
  trees that have no leaf positions.
- Redwoods with normal foliage still receive branches at the configured probability.
- Verification: deterministic decorator probe returns `EMPTY_LEAVES threw=true` on the baseline and
  `threw=false` with `NORMAL_BRANCH_BLOCKS=15` in both runs; packaged server boot logs the
  `Mixing ... into net.hibiscus.naturespirit.world.tree_decorator.RedwoodBranchTreeDecorator` line.

### Compatibility

- Minecraft `1.21.1`, NeoForge `21.1.267` (declared `[21.1.267,21.1.268)`).
- Nature's Spirit `2.3.x` optional; the guard is inert outside that line.
- Nothing is deployed or published by this release record.
