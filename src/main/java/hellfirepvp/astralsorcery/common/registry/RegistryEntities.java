/*******************************************************************************
 * HellFirePvP / Astral Sorcery 2022
 *
 * All rights reserved.
 * The source code is available on github: https://github.com/HellFirePvP/AstralSorcery
 * For further details, see the License file there.
 ******************************************************************************/

package hellfirepvp.astralsorcery.common.registry;

import hellfirepvp.astralsorcery.AstralSorcery;
import hellfirepvp.astralsorcery.client.render.entity.RenderEntityEmpty;
import hellfirepvp.astralsorcery.client.render.entity.RenderEntityGrapplingHook;
import hellfirepvp.astralsorcery.client.render.entity.RenderEntityItemHighlighted;
import hellfirepvp.astralsorcery.client.render.entity.RenderEntitySpectralTool;
import hellfirepvp.astralsorcery.common.entity.EntityFlare;
import hellfirepvp.astralsorcery.common.entity.EntityIlluminationSpark;
import hellfirepvp.astralsorcery.common.entity.EntityNocturnalSpark;
import hellfirepvp.astralsorcery.common.entity.EntitySpectralTool;
import hellfirepvp.astralsorcery.common.entity.item.EntityCrystal;
import hellfirepvp.astralsorcery.common.entity.item.EntityItemExplosionResistant;
import hellfirepvp.astralsorcery.common.entity.item.EntityItemHighlighted;
import hellfirepvp.astralsorcery.common.entity.technical.EntityGrapplingHook;
import hellfirepvp.astralsorcery.common.entity.technical.EntityObservatoryHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegisterEvent;

import static hellfirepvp.astralsorcery.common.lib.EntityTypesAS.*;

/**
 * This class is part of the Astral Sorcery Mod
 * The complete source code for this mod can be found on github.
 * Class: RegistryEntities
 * Created by HellFirePvP
 * Date: 17.08.2019 / 08:47
 */
public class RegistryEntities {

    private RegistryEntities() {}

    // PORT (1.20.1): EntityType.Builder.create->of, EntityClassification->MobCategory,
    // disableSummoning->noSummon, immuneToFire->fireImmune, setUpdateInterval->updateInterval,
    // setTrackingRange->clientTrackingRange, size->sized. setRegistryName + RegistryPrimer ->
    // RegisterEvent on ENTITY_TYPES. Client renderer binding moved from the removed
    // RenderingRegistry to EntityRenderersEvent.RegisterRenderers.
    private static RegisterEvent.RegisterHelper<EntityType<?>> activeHelper;

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(RegistryEntities::onRegister);
    }

    private static void onRegister(RegisterEvent event) {
        event.register(ForgeRegistries.Keys.ENTITY_TYPES, helper -> {
            activeHelper = helper;
            try {
                init();
            } finally {
                activeHelper = null;
            }
        });
    }

    public static void init() {
        NOCTURNAL_SPARK = register("nocturnal_spark",
                EntityType.Builder.of(EntityNocturnalSpark.factory(), MobCategory.MISC)
                        .noSummon()
                        .fireImmune()
                        .updateInterval(1)
                        .setShouldReceiveVelocityUpdates(true)
                        .clientTrackingRange(32)
                        .setCustomClientFactory((spawnEntity, world) -> new EntityNocturnalSpark(NOCTURNAL_SPARK, world))
                        .sized(0.1F, 0.1F));
        ILLUMINATION_SPARK = register("illumination_spark",
                EntityType.Builder.of(EntityIlluminationSpark.factory(), MobCategory.MISC)
                        .noSummon()
                        .fireImmune()
                        .updateInterval(1)
                        .setShouldReceiveVelocityUpdates(true)
                        .clientTrackingRange(32)
                        .setCustomClientFactory((spawnEntity, world) -> new EntityIlluminationSpark(ILLUMINATION_SPARK, world))
                        .sized(0.1F, 0.1F));
        FLARE = register("flare",
                EntityType.Builder.of(EntityFlare.factory(), MobCategory.MISC)
                        .fireImmune()
                        .updateInterval(1)
                        .setShouldReceiveVelocityUpdates(true)
                        .clientTrackingRange(64)
                        .setCustomClientFactory((spawnEntity, world) -> new EntityFlare(world))
                        .sized(0.4F, 0.4F));
        SPECTRAL_TOOL = register("spectral_tool",
                EntityType.Builder.of(EntitySpectralTool.factory(), MobCategory.MISC)
                        .noSummon()
                        .fireImmune()
                        .updateInterval(1)
                        .setShouldReceiveVelocityUpdates(true)
                        .clientTrackingRange(32)
                        .setCustomClientFactory((spawnEntity, world) -> new EntitySpectralTool(world))
                        .sized(0.6F, 0.8F));

        ITEM_HIGHLIGHT = register("item_highlighted",
                EntityType.Builder.of(EntityItemHighlighted.factoryHighlighted(), MobCategory.MISC)
                        .noSummon()
                        .updateInterval(1)
                        .setShouldReceiveVelocityUpdates(true)
                        .clientTrackingRange(16)
                        .setCustomClientFactory((spawnEntity, world) -> new EntityItemHighlighted(ITEM_HIGHLIGHT, world))
                        .sized(0.25F, 0.25F));
        ITEM_EXPLOSION_RESISTANT = register("item_explosion_resistant",
                EntityType.Builder.of(EntityItemExplosionResistant.factoryExplosionResistant(), MobCategory.MISC)
                        .noSummon()
                        .updateInterval(1)
                        .setShouldReceiveVelocityUpdates(true)
                        .clientTrackingRange(16)
                        .setCustomClientFactory((spawnEntity, world) -> new EntityItemExplosionResistant(ITEM_EXPLOSION_RESISTANT, world))
                        .sized(0.25F, 0.25F));
        ITEM_CRYSTAL = register("item_crystal",
                EntityType.Builder.of(EntityCrystal.factoryCrystal(), MobCategory.MISC)
                        .noSummon()
                        .updateInterval(1)
                        .setShouldReceiveVelocityUpdates(true)
                        .clientTrackingRange(16)
                        .setCustomClientFactory((spawnEntity, world) -> new EntityCrystal(ITEM_CRYSTAL, world))
                        .sized(0.5F, 0.5F));
        // PORT (1.20.1): EntityStarmetal + its ITEM_STARMETAL_INGOT holder are not yet in the build
        // (ItemStarmetalIngot arm still OUT). Re-add this registration + the renderer line once they land.
        /*
        ITEM_STARMETAL_INGOT = register("item_starmetal",
                EntityType.Builder.of(EntityStarmetal.factoryStarmetalIngot(), MobCategory.MISC)
                        .noSummon()
                        .updateInterval(1)
                        .setShouldReceiveVelocityUpdates(true)
                        .clientTrackingRange(16)
                        .setCustomClientFactory((spawnEntity, world) -> new EntityStarmetal(ITEM_STARMETAL_INGOT, world))
                        .sized(0.5F, 0.5F));
        */
        OBSERVATORY_HELPER = register("observatory_helper",
                EntityType.Builder.of(EntityObservatoryHelper.factory(), MobCategory.MISC)
                        .noSummon()
                        .updateInterval(1)
                        .fireImmune()
                        .setShouldReceiveVelocityUpdates(true)
                        .clientTrackingRange(64)
                        .setCustomClientFactory((spawnEntity, world) -> new EntityObservatoryHelper(world))
                        .sized(0, 0));
        GRAPPLING_HOOK = register("grappling_hook",
                EntityType.Builder.of(EntityGrapplingHook.factory(), MobCategory.MISC)
                        .noSummon()
                        .updateInterval(1)
                        .fireImmune()
                        .setShouldReceiveVelocityUpdates(true)
                        .clientTrackingRange(64)
                        .setCustomClientFactory((spawnEntity, world) -> new EntityGrapplingHook(world))
                        .sized(0.1F, 0.1F));
    }

    public static void initAttributes(EntityAttributeCreationEvent event) {
        event.put(FLARE, EntityFlare.createAttributes().build());
        event.put(SPECTRAL_TOOL, EntitySpectralTool.createAttributes().build());
    }

    @OnlyIn(Dist.CLIENT)
    public static void initClient(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(NOCTURNAL_SPARK, new RenderEntityEmpty.Factory());
        event.registerEntityRenderer(ILLUMINATION_SPARK, new RenderEntityEmpty.Factory());
        event.registerEntityRenderer(FLARE, new RenderEntityEmpty.Factory());
        event.registerEntityRenderer(SPECTRAL_TOOL, new RenderEntitySpectralTool.Factory());

        event.registerEntityRenderer(ITEM_HIGHLIGHT, new RenderEntityItemHighlighted.Factory());
        event.registerEntityRenderer(ITEM_EXPLOSION_RESISTANT, new RenderEntityItemHighlighted.Factory());
        event.registerEntityRenderer(ITEM_CRYSTAL, new RenderEntityItemHighlighted.Factory());
        // PORT (1.20.1): ITEM_STARMETAL_INGOT renderer (ItemEntityRenderer::new) deferred with EntityStarmetal.

        event.registerEntityRenderer(OBSERVATORY_HELPER, new RenderEntityEmpty.Factory());
        event.registerEntityRenderer(GRAPPLING_HOOK, new RenderEntityGrapplingHook.Factory());
    }

    private static <E extends Entity> EntityType<E> register(String name, EntityType.Builder<E> typeBuilder) {
        ResourceLocation key = AstralSorcery.key(name);
        EntityType<E> type = typeBuilder.build(key.toString());
        activeHelper.register(key, type);
        return type;
    }
}
