/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.client;

import hellfirepvp.astralsorcery.AstralSorcery;
import hellfirepvp.astralsorcery.client.data.config.ClientConfig;
import hellfirepvp.astralsorcery.client.data.config.entry.RenderingConfig;
import hellfirepvp.astralsorcery.client.effect.handler.EffectUpdater;
import hellfirepvp.astralsorcery.client.event.*;
import hellfirepvp.astralsorcery.client.event.effect.EffectRenderEventHandler;
import hellfirepvp.astralsorcery.client.event.effect.LightbeamRenderHelper;
import hellfirepvp.astralsorcery.client.registry.RegistryKeyBindings;
import hellfirepvp.astralsorcery.client.render.entity.layer.StarryLayerRenderer;
import hellfirepvp.astralsorcery.client.resource.AssetPreLoader;
import hellfirepvp.astralsorcery.client.screen.journal.ScreenJournal;
import hellfirepvp.astralsorcery.client.screen.journal.ScreenJournalConstellationOverview;
import hellfirepvp.astralsorcery.client.screen.journal.ScreenJournalPerkTree;
import hellfirepvp.astralsorcery.client.screen.journal.ScreenJournalProgression;
import hellfirepvp.astralsorcery.client.screen.journal.bookmark.BookmarkProvider;
import hellfirepvp.astralsorcery.client.util.AreaOfInfluencePreview;
import hellfirepvp.astralsorcery.client.util.ColorizationHelper;
import hellfirepvp.astralsorcery.client.util.MouseUtil;
import hellfirepvp.astralsorcery.client.util.camera.CameraEventHelper;
import hellfirepvp.astralsorcery.client.util.camera.ClientCameraManager;
import hellfirepvp.astralsorcery.client.util.draw.RenderInfo;
import hellfirepvp.astralsorcery.client.util.word.RandomWordGenerator;
import hellfirepvp.astralsorcery.common.CommonProxy;
import hellfirepvp.astralsorcery.common.GuiType;
import hellfirepvp.astralsorcery.common.base.patreon.manager.PatreonManagerClient;
import hellfirepvp.astralsorcery.common.data.research.ResearchHelper;
import hellfirepvp.astralsorcery.common.perk.AbstractPerk;
import hellfirepvp.astralsorcery.common.perk.PerkTree;
import hellfirepvp.astralsorcery.common.perk.tree.PerkTreePoint;
import hellfirepvp.astralsorcery.common.registry.*;
import hellfirepvp.observerlib.common.util.tick.ITickHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

import java.util.function.Consumer;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: ClientProxy
 * Created by HellFirePvP
 * Date: 19.04.2019 / 18:38
 *
 * PORT (1.20.1): client entrypoint. The 1.16 onClientSetup did all client registration inline off the
 * (since-removed) ClientRegistry/render-manager APIs. In 1.20.1 these are mod-bus events:
 *  - entity/tile renderers -> {@link EntityRenderersEvent.RegisterRenderers}
 *  - block/item colours     -> RegisterColorHandlersEvent.Block/.Item
 *  - key mappings           -> RegisterKeyMappingsEvent
 *  - player render layers   -> {@link EntityRenderersEvent.AddLayers} (getSkin replaces getSkinMap)
 * Only the non-thread-safe one-shot setup (menu screens, render layers per block/fluid, item properties)
 * stays in FMLClientSetupEvent#enqueueWork. Reload listeners register via the ReloadableResourceManager
 * (ISelectiveResourceReloadListener + SelectiveReloadStateHandler/VanillaResourceType were removed, so the
 * language-gated perk-text-cache clear is now a plain ResourceManagerReloadListener that always clears).
 * The sky hooks moved to RenderLevelStageEvent (onRenderLevelStage) + ViewportEvent.ComputeFogColor (onFog).
 */
public class ClientProxy extends CommonProxy {

    private ClientScheduler clientScheduler;

    private ClientConfig clientConfig;

    @Override
    public void initialize() {
        this.clientScheduler = new ClientScheduler();

        super.initialize();

        this.addTomeBookmarks();
        RandomWordGenerator.init();
    }

    @Override
    public void setupConfiguration() {
        // PORT (1.20.1): client config built at construction (see CommonProxy#setupConfiguration) so Forge
        // loads it before common_setup; otherwise RenderingConfig stays unloaded and reads throw at render time.
        this.clientConfig = new ClientConfig();
        super.setupConfiguration();
        this.clientConfig.buildConfiguration();
    }

    // PORT (1.20.1): client reload listeners must register via this mod-bus event (fired on the main
    // thread before the initial resource reload). The old approach — casting Minecraft#getResourceManager
    // to ReloadableResourceManager and calling registerReloadListener from initialize() — ran on the
    // parallel common_setup thread and raced the main thread's first createReload (ConcurrentModification).
    // AssetLibrary's listener stays dropped (ISelectiveResourceReloadListener + VanillaResourceType
    // removed); re-add when a 1.20.1 reload hook for it lands. See AssetLibrary's PORT note.
    private void onRegisterClientReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener(AssetPreLoader.INSTANCE);
        event.registerReloadListener(ColorizationHelper.onReload());
        event.registerReloadListener((ResourceManagerReloadListener) resourceManager ->
                PerkTree.PERK_TREE.getPerkPoints(LogicalSide.CLIENT).stream()
                        .map(PerkTreePoint::getPerk)
                        .forEach(AbstractPerk::clearClientTextCaches));
    }

    @Override
    protected void initializeConfigurations() {
        super.initializeConfigurations();

        this.clientConfig.addConfigEntry(RenderingConfig.CONFIG);
    }

    @Override
    public void attachLifecycle(IEventBus modEventBus) {
        super.attachLifecycle(modEventBus);

        // PORT (1.20.1): key mappings are built up-front (at construction) so the watched set is populated
        // before RegisterKeyMappingsEvent fires regardless of mod-bus event ordering.
        RegistryKeyBindings.init();

        modEventBus.addListener(RegistryItems::registerColors);
        modEventBus.addListener(RegistryBlocks::registerColors);
        modEventBus.addListener(RegistryKeyBindings::onRegisterKeyMappings);
        modEventBus.addListener(RegistryEntities::initClient);
        // PORT (1.20.1): RegistryTileEntities.initClient is still gated (its block-entity RenderX renderers
        // are out of build) — re-add this listener once the tile-render subsystem lands.
        //modEventBus.addListener(RegistryTileEntities::initClient);
        modEventBus.addListener(this::onAddLayers);
        modEventBus.addListener(this::onRegisterClientReloadListeners);
        modEventBus.addListener(this::onClientSetup);
    }

    @Override
    public void attachEventHandlers(IEventBus eventBus) {
        super.attachEventHandlers(eventBus);

        EffectRenderEventHandler.getInstance().attachEventListeners(eventBus);
        AlignmentChargeRenderer.INSTANCE.attachEventListeners(eventBus);
        PerkExperienceRenderer.INSTANCE.attachEventListeners(eventBus);
        ItemHeldEffectRenderer.INSTANCE.attachEventListeners(eventBus);
        OverlayRenderer.INSTANCE.attachEventListeners(eventBus);

        CameraEventHelper.attachEventListeners(eventBus);
        MouseUtil.attachEventListeners(eventBus);
        GatewayInteractionHandler.attachEventListeners(eventBus);

        eventBus.addListener(EventPriority.LOWEST, SkyRenderEventHandler::onRenderLevelStage);
        eventBus.addListener(EventPriority.LOWEST, SkyRenderEventHandler::onFog);
    }

    @Override
    public void attachTickListeners(Consumer<ITickHandler> registrar) {
        super.attachTickListeners(registrar);

        registrar.accept(this.clientScheduler);
        registrar.accept(RenderInfo.getInstance());
        registrar.accept(EffectUpdater.getInstance());
        registrar.accept(PatreonManagerClient.INSTANCE);
        registrar.accept(ClientCameraManager.INSTANCE);
        registrar.accept(TimeStopEffectHandler.INSTANCE);
        registrar.accept(AlignmentChargeRenderer.INSTANCE);
        registrar.accept(PerkExperienceRenderer.INSTANCE);
        registrar.accept(AreaOfInfluencePreview.INSTANCE);

        LightbeamRenderHelper.attachTickListener(registrar);
        EffectRenderEventHandler.getInstance().attachTickListeners(registrar);
    }

    @Override
    public void scheduleClientside(Runnable r, int tickDelay) {
        this.clientScheduler.addRunnable(r, tickDelay);
    }

    @Override
    public void openGuiClient(GuiType type, CompoundTag data) {
        Screen toOpen = type.deserialize(data);
        if (toOpen != null) {
            Minecraft.getInstance().setScreen(toOpen);
        }
    }

    @Override
    public void openGui(Player player, GuiType type, Object... data) {
        if (player instanceof AbstractClientPlayer) {
            openGuiClient(type, type.serializeArguments(data));
            return;
        }
        super.openGui(player, type, data);
    }

    private void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            RegistryContainerTypes.initClient();
            RegistryBlockRenderTypes.initBlocks();
            RegistryBlockRenderTypes.initFluids();
            // PORT (1.20.1): RegistryItems.registerItemProperties is still gated (its tile-backed blocks /
            // not-yet-ported items are out of build) — re-add once those land.
            //RegistryItems.registerItemProperties();
        });
    }

    // PORT (1.20.1): replaces the old onClientSetup getSkinMap()/addLayer block. getSkin(name) returns the
    // PlayerRenderer for that skin model; the StarryLayerRenderer is attached here at AddLayers time.
    private void onAddLayers(EntityRenderersEvent.AddLayers event) {
        PlayerRenderer slim = event.getSkin("slim");
        if (slim != null) {
            slim.addLayer(new StarryLayerRenderer<>(slim, true));
        }
        PlayerRenderer normal = event.getSkin("default");
        if (normal != null) {
            normal.addLayer(new StarryLayerRenderer<>(normal, false));
        }
    }

    private void addTomeBookmarks() {
        ScreenJournal.addBookmark(new BookmarkProvider("screen.astralsorcery.tome.progression", 10,
                ScreenJournalProgression::getJournalInstance,
                () -> true));
        ScreenJournal.addBookmark(new BookmarkProvider("screen.astralsorcery.tome.constellations", 20,
                ScreenJournalConstellationOverview::getConstellationScreen,
                () -> !ResearchHelper.getClientProgress().getSeenConstellations().isEmpty()));
        ScreenJournal.addBookmark(new BookmarkProvider("screen.astralsorcery.tome.perks", 30,
                ScreenJournalPerkTree::new,
                () -> ResearchHelper.getClientProgress().isAttuned()));
    }

}
