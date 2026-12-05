# Shield Position (Fabric, Minecraft 1.21.11)

Moves **only the shield** in first person. The arm/hand is not touched.

- `/shieldpos` opens an editor (move X/Y/Z, rotate X/Y/Z, scale) - changes show live while holding a shield.
- `/shieldpos set x|y|z|rotx|roty|rotz|scale <value>` and `/shieldpos reset` also work.
- Saved to `config/shieldpos.json`. Works for main hand and off hand (X and rotations mirror for the left hand).

## Build
Push to GitHub: the **build** workflow (Actions tab) compiles the jar and uploads it as an artifact.
Locally: Java 21 + Gradle -> `gradle build`, jar in `build/libs/`.

> Status: written against 1.21.11 Mojang mappings but not compiled/tested by the author's tool.
> If the build fails, the likely spots are the `renderItem` signature in `ItemInHandRendererMixin`
> and the Loom/Fabric version numbers in `gradle.properties`.
