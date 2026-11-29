# Changelog

## [1.2.8] - 2026-11-29

### Fixed
- Suppressed noisy startup warnings for built-in material JSONs that are not shipped in the jar.
- External head/rod material JSONs are now read as UTF-8.
- Unknown trait IDs no longer leak raw translation keys into tooltips.
- Golden Tome no longer duplicates itself when combined with unsupported enchanted books.
- Anvil renames are preserved when using either tome.
- Heavy arrow trait no longer applies its speed penalty twice.

### Changed
- Custom material names fall back to the material ID when no translation exists.
- Golden Tome enchantment whitelist now follows the config option.
- Removed unused legacy diamond anvil assets and dead code.

## [1.0.0] - 2023-09-15

### Added
- This is a default template changelog that follows the [KeepAChangelog Convention](https://keepachangelog.com/en/1.1.0/)