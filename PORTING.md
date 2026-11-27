# Portage NeoForge 1.21.1 vers Fabric 1.21.1

Code d'origine : branche git `1.21.1` (lecture seule). Conversion sur place dans ce clone.

## Versions utilisées

| Composant | Version |
|---|---|
| Minecraft | 1.21.1 (mappings Mojang officiels via `loom.officialMojangMappings()`) |
| Java | 21 |
| Fabric Loader | 0.20.1 |
| Fabric API | 0.116.18+1.21.1 |
| Create (Fabric) | `com.simibubi.create:create-fucked-up-1.21.1:6.0.6+e4815c1` (snapshot WIP, mvn.devos.one/snapshots) |
| Porting-Lib | 3.1.0-beta.72+1.21.1 (modules, transitive=false) |
| Ponder / Catnip (Fabric) | 1.0.69 |
| Flywheel (Fabric API, compileOnly) | 1.0.7 |
| Forge Config API Port | 21.1.6 |
| Sable Companion (Fabric) | 1.6.0, embarqué via `include()` |

**BLOQUANT : il n'existe pas de release officielle de Create Fabric pour 1.21.1.** Le build compile contre un snapshot WIP non officiel. Rien n'est validé à l'exécution.

## Correspondances appliquées par unité

- **U1 Bootstrap, registres, config, utilitaires** : `@Mod` -> `ModInitializer`; DeferredRegister -> `Registry.register` avec wrappers Supplier; onglets via `FabricItemGroup.builder()`; particules via `FabricParticleTypes.simple`; config via `NeoForgeConfigRegistry.INSTANCE.register` (Forge Config API Port); `ServerLifecycleHooks.getCurrentServer` -> serveur mémorisé; `getPersistentData` -> attachment Fabric `create_sa:persistent_data` (`util/PersistentData`, alias `util/EntityPersistentData`); `render_type` de `brass_cube.json` -> `BlockRenderLayerMap`.
- **U2 Fluides, carburant, Transfer API** : `IFluidHandlerItem`/`FluidStack` -> `CustomFluidHandlerItemStack`/`FluidAmount` (mB) + `FluidStorage.ITEM` (1 mB = 81 droplets, NBT inchangé); `getBurnTime` -> `FuelRegistry`; `ItemTossEvent` -> mixins; `TooltipContext.level()` -> `util/TooltipContextLevel`.
- **U3 Armures** : `getArmorTexture`/`getHumanoidArmorModel` -> `ArmorRenderer` Fabric (`FuelableChestplateArmorRenderer`); `getEnchantmentLevel` -> `EnchantmentHelper`; `ItemTags.create` -> `TagKey.create`.
- **U4 Outils et gadgets** : `shouldCauseReequipAnimation` -> `FabricItem.allowComponentsUpdateAnimation`; `canPerformAction` retiré (balayage via mixin); pose du lance-flammes via `CustomArmPoseItem` de Create; `@OnlyIn` -> `@Environment`; loader `neoforge:item_layers` retiré des modèles `blazing_*`.
- **U5 Entités, drones, modules, menus** : `EntityAttributeCreationEvent` -> `FabricDefaultAttributeRegistry`; menus -> `ExtendedScreenHandlerType` + `ModuleMenuData`; capability entité -> `EntityApiLookup` `create_sa:entity_item_storage`; `canDrownInFluidType` -> tag `minecraft:can_breathe_under_water`.
- **U6 Réseau, données joueur, événements serveur** : payloads enregistrés par direction (`PayloadTypeRegistry.playC2S/playS2C`), receivers Fabric (handlers sur le thread principal en Fabric API 0.116); `LivingDeathEvent` -> `ServerLivingEntityEvents.AFTER_DEATH`; connexion et changement de monde -> callbacks Fabric.
- **U7 Client (modèles, renderers, particules, écrans, touches)** : `EntityRendererRegistry`, `EntityModelLayerRegistry`, `ParticleFactoryRegistry`, `KeyBindingHelper`, `MenuScreens.register`.
- **U8 Client Create/Flywheel, item renderers, mixin client** : item renderers -> `BuiltinItemRendererRegistry`; `RenderArmEvent` -> mixin `PlayerRenderer`; `IItemDecorator` -> mixin `GuiGraphics.renderItemDecorations`; `AddLayers` -> `LivingEntityFeatureRendererRegistrationCallback`; `RenderLevelStageEvent` -> `WorldRenderEvents.AFTER_ENTITIES`; `render_type` retiré des partials.

## Mixins ajoutés (package `net.furtitwo.createstuffadditions.mixins`)

- `fuel/PlayerTossMixin`, `fuel/ServerPlayerTossMixin` : remplacent `ItemTossEvent`.
- `armor/PlayerAttackMixin`, `armor/PiglinAiMixin` : effets d'armure (attaque, or pour les piglins).
- `tools/PlayerSweepMixin`, `tools/LivingEntitySwingMixin` : balayage du drill, `onEntitySwing`.
- `client/PlayerRendererArmMixin` : remplace `RenderArmEvent`.
- `client/GuiGraphicsItemDecorationsMixin` : remplace `IItemDecorator` (barres vapeur).
- Existants conservés : `AbstractClientPlayerMixin`, `NetheriteFireImuneMixin`.

## Dépendances ajoutées

Fabric API, Forge Config API Port, Create Fabric (snapshot), Porting-Lib (modules), Ponder-Fabric, Flywheel Fabric API (compileOnly), Sable Companion Fabric (embarqué via `include`).

## État du build

- Premier build : succès, 0 erreur.
- Build final (`./gradlew build --console=plain`, JDK 21) : succès, 0 erreur.
- Aucun test en jeu effectué.

## Liste exhaustive des `// PORT-TODO` (grep)

1. `client/renderer/entity/BrassCubeRRenderer.java:19` : état de texture lu via `EntityPersistentData`, non synchronisé (comme NeoForge).
2. `client/renderer/entity/BrassDroneRenderer.java:19` : idem.
3. `client/renderer/entity/DrillModuleRenderer.java:19` : idem.
4. `client/renderer/entity/FanModuleRenderer.java:19` : idem.
5. `entity/LiftedBlockEntity.java:210` : attribut `NeoForgeMod.SWIM_SPEED` supprimé, sans équivalent.
6. `entity/ModuleItemStorage.java:17` : lookup d'inventaire d'entité propre au mod, aucun mod tiers ne l'interroge.
7. `fuel/FuelRefuel.java:23` : temps de combustion par pile et data map `furnace_fuels` perdus (`FuelRegistry` par item).
8. `item/armor/FuelableChestplateItem.java:131` : **périmé**, l'`ArmorRenderer` est déjà enregistré par `ClientEvents.registerArmorRenderers()`; à remplacer par un `// PORT:`.
9. `item/FlamethrowerItem.java:65` : pose arc perdue pour les mobs (joueurs seulement).
10. `item/PortableDrillItem.java:108` : requêtes `ItemAbility` des mods tiers perdues.
11. `util/PersistentData.java:23` : données `NeoForgeData` des mondes NeoForge non migrées.
12. `world/inventory/VaultModuleGUIMenu.java:60` : branche « menu lié à un objet tenu » non portée (code mort).

Points approximatifs non marqués dans le code : modèles `blazing_*` sans couche émissive (JSON, commentaire impossible); tag de réparation `forge:ingots/brass` conservé (probablement `c:ingots/brass`, à confirmer).

## Écarts de parité restants (revue)

- U1 : `CreateSaMod.addNetworkMessage` + `CreateSaClientNetworking` sont du code mort (risque de double enregistrement si réutilisés). `workQueue` vidée au `SERVER_STOPPED` (non documenté). Des `mods.toml`/`neoforge.mods.toml` étaient signalés (absents de `src/main/resources/META-INF` au moment de cette rédaction).
- U2 : `FuelRefuel.giveToPlayer` passe par `placeItemBackInInventory` (pas de son, excédent via `player.drop`, réentrance dans `PlayerTossMixin`). Burn time partiel. `CreativeFillingTankItem.appendHoverText` appelle `Screen.hasShiftDown()` sans garde d'environnement (risque `NoClassDefFoundError` sur serveur dédié).
- U3 / U8 : PORT-TODO périmé sur `FuelableChestplateItem.getArmorTexture`.
- U4 : animation de ré-équipement jouée en quittant le Block Picker / Grapplin Whisk; pose arc des mobs; `canPerformAction`.
- U5 : `EntityModuleContainer` n'impose pas la limite de 1 sur les slots d'armure (visible seulement via le lookup); lookup d'entité non standard; `SWIM_SPEED`; menu lié à un objet; données `NeoForgeData` non migrées.
- U6 : `DevPlayerDrops` se déclenche après les drops vanilla (`AFTER_DEATH`), et plus du tout si la mort est annulée.
- U7 : textures drone/cube dépendantes de données non synchronisées (parité NeoForge).
- U8 : `PlayerRendererArmMixin` ignore le paramètre `player` et a perdu la priorité `LOWEST`.

## Tests manuels à faire en jeu

`runClient` :
- Onglet créatif : contenu et ordre complets.
- Jetpacks et exosquelettes : rendu porté (modèle, texture animée andesite, couche dos), bras en première personne, vol (touche), portée (+/-), carburant.
- Réservoirs et gadgets : remplissage avec tuyaux/spouts/item drains Create, barres vapeur en inventaire, tooltips, versement par lancer (Q et drop depuis l'inventaire).
- Block Picker, Grapplin Whisk (chaîne), Portable Drill (minage, balayage), lance-flammes (pose, projectiles), outils blazing.
- Drones, cube, modules (drill, fan, magnet, vault) : spawn, menus, inventaires, textures d'état.
- Particules, config `create-stuff-additions.toml`.

`runServer` :
- Démarrage du serveur dédié sans crash (classes client), connexion d'un client, synchro `saved_data_sync`, mort du joueur dev (drop).
