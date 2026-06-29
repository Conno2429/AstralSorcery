/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.common;

import com.google.common.collect.Lists;
import com.mojang.authlib.GameProfile;
import hellfirepvp.astralsorcery.AstralSorcery;
import hellfirepvp.astralsorcery.common.auxiliary.BlockBreakHelper;
import hellfirepvp.astralsorcery.common.auxiliary.charge.AlignmentChargeHandler;
import hellfirepvp.astralsorcery.common.auxiliary.gateway.CelestialGatewayHandler;
import hellfirepvp.astralsorcery.common.auxiliary.link.LinkHandler;
import hellfirepvp.astralsorcery.common.base.Mods;
import hellfirepvp.astralsorcery.common.base.patreon.PatreonDataManager;
import hellfirepvp.astralsorcery.common.base.patreon.manager.PatreonManager;
import hellfirepvp.astralsorcery.common.cmd.CommandAstralSorcery;
import hellfirepvp.astralsorcery.common.constellation.SkyHandler;
import hellfirepvp.astralsorcery.common.constellation.effect.ConstellationEffectRegistry;
import hellfirepvp.astralsorcery.common.constellation.mantle.MantleEffectRegistry;
import hellfirepvp.astralsorcery.common.crafting.recipe.altar.AltarRecipeTypeHandler;
import hellfirepvp.astralsorcery.common.data.config.CommonConfig;
import hellfirepvp.astralsorcery.common.data.config.ServerConfig;
import hellfirepvp.astralsorcery.common.data.config.base.BaseConfiguration;
import hellfirepvp.astralsorcery.common.data.config.base.ConfigRegistries;
import hellfirepvp.astralsorcery.common.data.config.entry.*;
import hellfirepvp.astralsorcery.common.data.config.entry.common.CommonGeneralConfig;
import hellfirepvp.astralsorcery.common.data.config.registry.*;
import hellfirepvp.astralsorcery.common.data.research.ResearchIOThread;
import hellfirepvp.astralsorcery.common.data.sync.SyncDataHolder;
// PORT (1.20.1): amulet enchantment arm not yet in build -> references stubbed below.
//import hellfirepvp.astralsorcery.common.enchantment.amulet.AmuletRandomizeHelper;
//import hellfirepvp.astralsorcery.common.enchantment.amulet.PlayerAmuletHandler;
import hellfirepvp.astralsorcery.common.event.PlayerAffectionFlags;
import hellfirepvp.astralsorcery.common.event.handler.*;
import hellfirepvp.astralsorcery.common.event.helper.*;
import hellfirepvp.astralsorcery.common.integration.IntegrationCraftTweaker;
import hellfirepvp.astralsorcery.common.integration.IntegrationCurios;
import hellfirepvp.astralsorcery.common.item.armor.ArmorMaterialImbuedLeather;
import hellfirepvp.astralsorcery.common.network.PacketChannel;
import hellfirepvp.astralsorcery.common.network.play.server.PktOpenGui;
import hellfirepvp.astralsorcery.common.perk.PerkAttributeLimiter;
import hellfirepvp.astralsorcery.common.perk.PerkCooldownHelper;
import hellfirepvp.astralsorcery.common.perk.PerkLevelManager;
import hellfirepvp.astralsorcery.common.perk.PerkTree;
import hellfirepvp.astralsorcery.common.perk.data.PerkTreeLoader;
import hellfirepvp.astralsorcery.common.perk.data.PerkTypeHandler;
import hellfirepvp.astralsorcery.common.perk.source.ModifierManager;
import hellfirepvp.astralsorcery.common.perk.tick.PerkTickHelper;
import hellfirepvp.astralsorcery.common.registry.*;
// PORT (1.20.1): InternalRegistryPrimer/PrimerEventHandler "prime-then-flush" mechanism is OBSOLETE
// (registration migrated to per-registry DeferredRegister/RegisterEvent on the mod bus) -> dropped.
//import hellfirepvp.astralsorcery.common.registry.internal.InternalRegistryPrimer;
//import hellfirepvp.astralsorcery.common.registry.internal.PrimerEventHandler;
import hellfirepvp.astralsorcery.common.starlight.network.StarlightNetworkRegistry;
import hellfirepvp.astralsorcery.common.starlight.network.StarlightTransmissionHandler;
import hellfirepvp.astralsorcery.common.starlight.network.StarlightUpdateHandler;
import hellfirepvp.astralsorcery.common.starlight.network.TransmissionChunkTracker;
import hellfirepvp.astralsorcery.common.tile.TileTreeBeacon;
import hellfirepvp.astralsorcery.common.util.BlockDropCaptureAssist;
import hellfirepvp.astralsorcery.common.util.ServerLifecycleListener;
import hellfirepvp.astralsorcery.common.util.collision.CollisionManager;
import hellfirepvp.astralsorcery.common.util.time.TimeStopController;
import hellfirepvp.observerlib.common.event.BlockChangeNotifier;
import hellfirepvp.observerlib.common.util.tick.ITickHandler;
import hellfirepvp.observerlib.common.util.tick.TickManager;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.event.lifecycle.InterModEnqueueEvent;
import net.minecraftforge.server.ServerLifecycleHooks;

import java.io.File;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: CommonProxy
 * Created by HellFirePvP
 * Date: 19.04.2019 / 18:38
 *
 * PORT (1.20.1): the proxy monolith — terminal keystone. Migrated off 5 removed/rewritten Forge APIs
 * (registration model, ItemGroup->CreativeModeTab, DamageSource->DamageType registry, server-lifecycle
 * events, FolderName->LevelResource). Several subsystems it wires are not yet in build (patreon, mantle
 * effects, amulet enchantment arm, RegistryEntities/WorldGeneration/Perks, a few event handlers, the
 * obsolete RegistryPrimer); those calls are stubbed/commented with PORT notes and restored as each
 * subsystem lands. NOTE: AstralSorcery#getProxy() now wires `new CommonProxy()` (server) directly; the
 * lifecycle calls (initialize/attachEventHandlers) stay disabled there until the stubs are filled in.
 */
public class CommonProxy {

    public static final UUID FAKEPLAYER_UUID = UUID.fromString("b0c3097f-8391-4b4b-a89a-553ef730b13a");

    // PORT (1.20.1): the custom DamageType subsystem (DamageSourceUtil.newType + the 1.16 mutating
    // setters) is gone — DamageSource now needs a registered Holder<DamageType> + Level access, so these
    // cannot be built statically. Declared null until the DamageType registration arm lands.
    public static DamageSource DAMAGE_SOURCE_BLEED;
    public static DamageSource DAMAGE_SOURCE_STELLAR;
    public static DamageSource DAMAGE_SOURCE_REFLECT;

    // PORT (1.20.1): creative tabs are no longer `new ItemGroup(name){createIcon()}` — they are built via
    // a DeferredRegister<CreativeModeTab> (Registries.CREATIVE_MODE_TAB) and populated through
    // BuildCreativeModeTabContentsEvent. In-build items already dropped their .group(..) calls. Declared
    // null until the creative-tab registry lands (the item-seam session).
    public static CreativeModeTab ITEM_GROUP_AS;
    public static CreativeModeTab ITEM_GROUP_AS_PAPERS;
    public static CreativeModeTab ITEM_GROUP_AS_CRYSTALS;

    public static final Rarity RARITY_CELESTIAL = Rarity.create("AS_CELESTIAL", ChatFormatting.BLUE);
    public static final Rarity RARITY_ARTIFACT = Rarity.create("AS_ARTIFACT", ChatFormatting.GOLD);
    public static final Rarity RARITY_VESTIGE = Rarity.create("AS_VESTIGE", ChatFormatting.RED);

    public static final ArmorMaterial ARMOR_MATERIAL_IMBUED_LEATHER = new ArmorMaterialImbuedLeather();

    private CommonScheduler commonScheduler;
    // PORT (1.20.1): created eagerly (not in initialize()). MantleEffect (and other content built during
    // RegisterEvent, before initialize() runs at common_setup) calls getTickManager()::register in its
    // ctor, so the TickManager must already exist. Handlers it collects are wired to the bus later by
    // attachEventHandlers -> tickManager.attachListeners.
    private TickManager tickManager = new TickManager();
    private final List<ServerLifecycleListener> serverLifecycleListeners = Lists.newArrayList();

    private CommonConfig commonConfig;
    private ServerConfig serverConfig;

    public void initialize() {
        this.commonScheduler = new CommonScheduler();

        RegistryData.init();
        //RegistryMaterials.init(); // PORT (1.20.1): obsolete — net.minecraft Material class removed; consumers are Properties-only.
        RegistryGameRules.init();
        // PORT (1.20.1): RegistryStructureTypes now registers via RegisterEvent (AstralSorcery bootstrap);
        // calling init() here at common_setup would hit the frozen structure-type registry.
        //RegistryStructureTypes.init();
        PacketChannel.registerPackets();
        RegistryIngredientTypes.init();
        RegistryAdvancements.init();
        AltarRecipeTypeHandler.init();
        PerkTypeHandler.init();
        ModifierManager.init();
        // PORT (1.20.1): RegistryConstellations now registers via RegisterEvent (AstralSorcery bootstrap);
        // its init() is idempotent so this is harmless, but the registration belongs on the mod bus.
        //RegistryConstellations.init();
        // PORT (1.20.1): RegistryResearch.init() is now safe — all item + tile-backed block holders it
        // dereferences are registered via RegisterEvent (RegistryItems/RegistryBlocks), which fires
        // before this initialize() runs at common-setup time. (initialize() itself is still gated at
        // the call site in AstralSorcery#<init> until the CommonProxy stubs are resolved.)
        RegistryResearch.init();
        // PORT (1.20.1): in 1.16 this ran from PrimerEventHandler#registerRemainingData after the property
        // RegisterEvent. The RegistryPrimer flow is gone, so the call was dropped — leaving the
        // CrystalPropertiesAS.Sources.* holders (SOURCE_COLLECTOR_CRYSTAL etc.) null. That NPEs in
        // PropertyConstellation's isSource() the moment a crystal tooltip renders. Properties are
        // registered at RegisterEvent (before this common_setup), so initDefaultAttributes() is safe here.
        RegistryCrystalProperties.initDefaultAttributes();
        //RegistryArgumentTypes.init(); // PORT (1.20.1): migrated to RegistryArgumentTypes.register(modEventBus).

        this.attachTickListeners(tickManager::register);

        this.serverLifecycleListeners.add(ResearchIOThread.getInstance());
        this.serverLifecycleListeners.add(ServerLifecycleListener.wrap(EventHandlerCache::onServerStart, EventHandlerCache::onServerStop));
        this.serverLifecycleListeners.add(ServerLifecycleListener.wrap(CelestialGatewayHandler.INSTANCE::onServerStart, CelestialGatewayHandler.INSTANCE::onServerStop));
        this.serverLifecycleListeners.add(ServerLifecycleListener.start(PerkTree.PERK_TREE::setupServerPerkTree));
        this.serverLifecycleListeners.add(ServerLifecycleListener.start(PerkLevelManager::loadPerkLevels));
        this.serverLifecycleListeners.add(ServerLifecycleListener.stop(BlockBreakHelper::clearServerCache));
        this.serverLifecycleListeners.add(ServerLifecycleListener.stop(TileTreeBeacon.TreeWatcher::clearServerCache));
        this.serverLifecycleListeners.add(ServerLifecycleListener.stop(PlayerAffectionFlags::clearServerCache));

        SyncDataHolder.initialize();
    }

    // PORT (1.20.1): config registration must happen at mod construction (called from AstralSorcery#<init>),
    // NOT from initialize() at common_setup. Forge loads CLIENT/COMMON configs before common_setup, so a
    // late ModContainer#addConfig leaves the client config permanently unloaded (ConfigValue#get then throws
    // "Cannot get config value before config is loaded"). Only static .CONFIG holders are touched here, so
    // this is safe before RegisterEvent; SERVER configs load on world-load, so registering them here is fine.
    public void setupConfiguration() {
        // PORT (1.20.1): config defaults (e.g. WeightedPerkAttributeRegistry's PerkAttributeEntry list)
        // dereference perk-attribute-type / constellation holders during serialization. Those bind to their
        // registries at RegisterEvent (later), but their holder OBJECTS can be created eagerly here — both
        // init()s are idempotent and defer the actual registry binding — so the holders are non-null when
        // the config spec serializes its defaults at construction time.
        RegistryPerkAttributeTypes.init();
        RegistryConstellations.init();

        this.commonConfig = new CommonConfig();
        this.serverConfig = new ServerConfig();

        this.initializeConfigurations();
        ConfigRegistries.getRegistries().buildDataRegistries(this.serverConfig);

        this.commonConfig.buildConfiguration();
        this.serverConfig.buildConfiguration();
    }

    public void attachLifecycle(IEventBus modEventBus) {
        modEventBus.addListener(this::onCommonSetup);
        modEventBus.addListener(this::onEnqueueIMC);
        modEventBus.addListener(BaseConfiguration::refreshConfiguration);

        modEventBus.addListener(RegistryRegistries::buildRegistries);
        //modEventBus.addListener(RegistryEntities::initAttributes); // PORT: RegistryEntities out of build.
    }

    public void attachEventHandlers(IEventBus eventBus) {
        eventBus.addListener(this::onRegisterCommands);
        eventBus.addListener(this::onServerStop);
        eventBus.addListener(this::onServerStopping);
        eventBus.addListener(this::onServerStarting);
        eventBus.addListener(this::onServerStarted);
        eventBus.addListener(this::onRegisterReloadListeners);

        EventHandlerInteract.attachListeners(eventBus);
        EventHandlerCache.attachListeners(eventBus);
        EventHandlerBlockStorage.attachListeners(eventBus);
        //EventHandlerMisc.attachListeners(eventBus); // PORT: out of build.
        EventHelperSpawnDeny.attachListeners(eventBus);
        EventHelperInvulnerability.attachListeners(eventBus);
        EventHelperEntityFreeze.attachListeners(eventBus);
        EventHelperDamageCancelling.attachListeners(eventBus);
        PerkAttributeLimiter.attachListeners(eventBus);

        // PORT (1.20.1): biome feature/structure injection is now data-driven (Forge biome_modifier JSON +
        // datapack structure sets, see RegistryWorldGeneration + AstralWorldGenProvider) — no BiomeLoadingEvent.

        //eventBus.addListener(PlayerAmuletHandler::onEnchantmentAdd); // PORT: amulet arm out of build.
        eventBus.addListener(BlockDropCaptureAssist.INSTANCE::onDrop);
        eventBus.addListener(CelestialGatewayHandler.INSTANCE::onWorldInit);
        eventBus.addListener(EventPriority.LOW, TileTreeBeacon.TreeWatcher::onGrow);

        tickManager.attachListeners(eventBus);
        TransmissionChunkTracker.INSTANCE.attachListeners(eventBus);

        BlockChangeNotifier.addListener(new EventHandlerAutoLink()); // ObserverLib MixinLevelChunk fires onBlockChange server-side

        Mods.CRAFTTWEAKER.executeIfPresent(() -> () -> IntegrationCraftTweaker.attachListeners(eventBus));
    }

    public void attachTickListeners(Consumer<ITickHandler> registrar) {
        registrar.accept(this.commonScheduler);
        registrar.accept(StarlightTransmissionHandler.getInstance());
        registrar.accept(StarlightUpdateHandler.getInstance());
        registrar.accept(SyncDataHolder.getTickInstance());
        registrar.accept(LinkHandler.getInstance());
        registrar.accept(SkyHandler.getInstance());
        //registrar.accept(PlayerAmuletHandler.INSTANCE); // PORT: amulet arm out of build.
        registrar.accept(PerkTickHelper.INSTANCE);
        registrar.accept(PatreonManager.INSTANCE);
        registrar.accept(TimeStopController.INSTANCE);
        registrar.accept(AlignmentChargeHandler.INSTANCE);
        registrar.accept(ModifierManager.INSTANCE);
        registrar.accept(EventHelperEnchantmentTick.INSTANCE);

        EventHelperTemporaryFlight.attachTickListener(registrar);
        EventHelperSpawnDeny.attachTickListener(registrar);
        EventHelperInvulnerability.attachTickListener(registrar);
        EventHelperEntityFreeze.attachTickListener(registrar);
        PerkCooldownHelper.attachTickListeners(registrar);
        PlayerAffectionFlags.attachTickListeners(registrar);
    }

    protected void initializeConfigurations() {
        ConfigRegistries.getRegistries().addDataRegistry(FluidRarityRegistry.INSTANCE);
        ConfigRegistries.getRegistries().addDataRegistry(TechnicalEntityRegistry.INSTANCE);
        ConfigRegistries.getRegistries().addDataRegistry(TileAccelerationBlacklistRegistry.INSTANCE);
        ConfigRegistries.getRegistries().addDataRegistry(AmuletEnchantmentRegistry.INSTANCE);
        ConfigRegistries.getRegistries().addDataRegistry(WeightedPerkAttributeRegistry.INSTANCE);
        ConfigRegistries.getRegistries().addDataRegistry(OreItemRarityRegistry.VOID_TRASH_REWARD);
        ConfigRegistries.getRegistries().addDataRegistry(OreBlockRarityRegistry.STONE_ENRICHMENT);
        ConfigRegistries.getRegistries().addDataRegistry(OreBlockRarityRegistry.MINERALIS_RITUAL);
        ConfigRegistries.getRegistries().addDataRegistry(EntityTransmutationRegistry.INSTANCE);

        ToolsConfig.CONFIG.newSubSection(WandsConfig.CONFIG);
        MachineryConfig.CONFIG.newSubSection(TileTreeBeacon.Config.CONFIG);

        this.serverConfig.addConfigEntry(GeneralConfig.CONFIG);
        this.serverConfig.addConfigEntry(ToolsConfig.CONFIG);
        this.serverConfig.addConfigEntry(EntityConfig.CONFIG);
        this.serverConfig.addConfigEntry(CraftingConfig.CONFIG);
        this.serverConfig.addConfigEntry(LightNetworkConfig.CONFIG);
        this.serverConfig.addConfigEntry(LogConfig.CONFIG);
        this.serverConfig.addConfigEntry(PerkConfig.CONFIG);
        //this.serverConfig.addConfigEntry(AmuletRandomizeHelper.CONFIG); // PORT: amulet arm out of build.
        this.serverConfig.addConfigEntry(MachineryConfig.CONFIG);

        RegistryPerks.initConfig(PerkConfig.CONFIG::newSubSection);

        this.commonConfig.addConfigEntry(CommonGeneralConfig.CONFIG);
        this.commonConfig.addConfigEntry(WorldGenConfig.CONFIG);

        // PORT (1.20.1): per-feature worldgen toggles/spacing are no longer ForgeConfigSpec entries; spacing
        // lives in the datapack structure_set JSON and targeting in biome tags (overridable via datapack).

        ConstellationEffectRegistry.addConfigEntries(this.serverConfig);
        MantleEffectRegistry.addConfigEntries(this.serverConfig);
    }

    public TickManager getTickManager() {
        return tickManager;
    }

    // Utils

    public FakePlayer getASFakePlayerServer(ServerLevel world) {
        return FakePlayerFactory.get(world, new GameProfile(FAKEPLAYER_UUID, "AS-FakePlayer"));
    }

    public File getASServerDataDirectory() {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) {
            return null;
        }

        File asDataDir = server.getWorldPath(new LevelResource(AstralSorcery.MODID)).toFile();
        if (!asDataDir.exists()) {
            asDataDir.mkdirs();
        }
        return asDataDir;
    }

    public void scheduleClientside(Runnable r, int tickDelay) {}

    public void scheduleClientside(Runnable r) {
        this.scheduleClientside(r, 0);
    }

    public void scheduleDelayed(Runnable r, int tickDelay) {
        this.commonScheduler.addRunnable(r, tickDelay);
    }

    public void scheduleDelayed(Runnable r) {
        this.scheduleDelayed(r, 0);
    }

    // GUI stuff

    public void openGuiClient(GuiType type, CompoundTag data) {
        //No-Op
    }

    public void openGui(Player player, GuiType type, Object... data) {
        if (player instanceof ServerPlayer && !(player instanceof FakePlayer)) {
            PktOpenGui pkt = new PktOpenGui(type, type.serializeArguments(data));
            PacketChannel.CHANNEL.sendToPlayer(player, pkt);
        }
    }

    // Mod events

    private void onCommonSetup(FMLCommonSetupEvent event) {
        // PORT (1.20.1): initialize() + attachEventHandlers() run here, not in AstralSorcery#<init>:
        // initialize() dereferences registry holders that are only populated at RegisterEvent (after the
        // mod constructor). attachEventHandlers() needs the tickManager that initialize() creates, so it
        // must follow. Both run once (onCommonSetup fires once).
        this.initialize();
        this.attachEventHandlers(MinecraftForge.EVENT_BUS);

        RegistryCapabilities.init(MinecraftForge.EVENT_BUS);
        StarlightNetworkRegistry.setupRegistry();
        CollisionManager.init();

        PatreonDataManager.loadPatreonEffects();

        // PORT (1.20.1): structures register through the datapack structure/structure_set registries (datagen),
        // not DimensionStructuresSettings mutation at common_setup. The code-owned types register on the mod bus
        // (RegistryWorldGeneration#register, wired in AstralSorcery bootstrap).
    }

    private void onRegisterCommands(RegisterCommandsEvent event) {
        CommandAstralSorcery.register(event.getDispatcher());
    }

    private void onEnqueueIMC(InterModEnqueueEvent event) {
        Mods.CURIOS.executeIfPresent(() -> IntegrationCurios::initIMC);
    }

    // Generic events

    private void onRegisterReloadListeners(AddReloadListenerEvent event) {
        event.addListener(PerkTreeLoader.INSTANCE);
    }

    private void onServerStarted(ServerStartedEvent event) {
        this.serverLifecycleListeners.forEach(ServerLifecycleListener::onServerStart);
    }

    private void onServerStarting(ServerStartingEvent event) {

    }

    private void onServerStopping(ServerStoppingEvent event) {
        this.serverLifecycleListeners.forEach(ServerLifecycleListener::onServerStop);
    }

    private void onServerStop(ServerStoppedEvent event) {
    }
}
