# Cweb Placement – Minecraft 26.3 (Fabric, client-side)

Rewrite of cwebplacement 1.0.0 (1.21.11) for 26.3 using Mojang names.
Config file (`config/cwebplacement.json`) and keybind (K) are unchanged.

## Build
Needs JDK 25.
1. Generate a blank project at https://fabricmc.net/develop/template/ (Minecraft 26.3)
   and copy its `gradlew`, `gradlew.bat` and `gradle/` folder into this directory.
   (Alternatively use a system Gradle 9.x.)
2. Make sure `gradle.properties` versions match the template's.
3. Run `./gradlew build`  ->  jar in `build/libs/cwebplacement-1.0.1.jar` (not the -sources one).
4. Drop it in `.minecraft/mods` with Fabric Loader >= 0.19.5 and Fabric API.

## Known unverified spots (UNTESTED - written without a compiler)
If the build or game complains, these are the likeliest culprits:
- Fabric API class `KeyMappingHelper` (package `...keymapping.v1`) in KeyBindings.java
- `KeyMapping.Category.register(...)` and `Identifier.fromNamespaceAndPath` in KeyBindings.java
- Mixin targets: `interactAt`, `useItem`, `addCooldown(ItemStack,int)`, `getDestroySpeed`, `entityInside`
- `StringWidget.alignCenter()` in ConfigScreen.java
- The original allowed several blocks besides cobweb for through-entity placement; only cobweb is included.

## Build without installing anything (GitHub)
Push this folder to a new GitHub repo -> Actions tab -> "build" -> download the
`cwebplacement-jar` artifact (use the jar without `-sources`).
