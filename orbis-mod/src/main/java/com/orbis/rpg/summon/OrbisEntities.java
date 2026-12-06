package com.orbis.rpg.summon;

import com.orbis.rpg.OrbisMod;
import com.orbis.rpg.mob.entity.ArchonBossEntity;
import com.orbis.rpg.mob.entity.RunicGolemEntity;
import com.orbis.rpg.mob.entity.ShadowStalkerEntity;
import com.orbis.rpg.summon.entity.ArcaneWispEntity;
import com.orbis.rpg.summon.entity.IronSentinelEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class OrbisEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(Registries.ENTITY_TYPE, OrbisMod.MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<ArcaneWispEntity>> ARCANE_WISP =
            ENTITY_TYPES.register("arcane_wisp", () ->
                    EntityType.Builder.of(ArcaneWispEntity::new, MobCategory.CREATURE)
                            .sized(0.5F, 0.6F)
                            .build("arcane_wisp")
            );

    public static final DeferredHolder<EntityType<?>, EntityType<IronSentinelEntity>> IRON_SENTINEL =
            ENTITY_TYPES.register("iron_sentinel", () ->
                    EntityType.Builder.of(IronSentinelEntity::new, MobCategory.CREATURE)
                            .sized(0.9F, 1.6F)
                            .build("iron_sentinel")
            );

    public static final DeferredHolder<EntityType<?>, EntityType<ShadowStalkerEntity>> SHADOW_STALKER =
            ENTITY_TYPES.register("shadow_stalker", () ->
                    EntityType.Builder.of(ShadowStalkerEntity::new, MobCategory.MONSTER)
                            .sized(0.65F, 1.85F)
                            .build("shadow_stalker")
            );

    public static final DeferredHolder<EntityType<?>, EntityType<RunicGolemEntity>> RUNIC_GOLEM =
            ENTITY_TYPES.register("runic_golem", () ->
                    EntityType.Builder.of(RunicGolemEntity::new, MobCategory.MONSTER)
                            .sized(1.0F, 1.9F)
                            .build("runic_golem")
            );

    public static final DeferredHolder<EntityType<?>, EntityType<ArchonBossEntity>> ARCHON_BOSS =
            ENTITY_TYPES.register("archon_boss", () ->
                    EntityType.Builder.of(ArchonBossEntity::new, MobCategory.MONSTER)
                            .sized(1.1F, 2.5F)
                            .build("archon_boss")
            );

    private OrbisEntities() {
    }

    public static void register(IEventBus modEventBus) {
        ENTITY_TYPES.register(modEventBus);
        modEventBus.addListener(OrbisEntities::onEntityAttributeCreation);
        modEventBus.addListener(OrbisEntities::onRegisterSpawnPlacements);
    }

    private static void onEntityAttributeCreation(EntityAttributeCreationEvent event) {
        event.put(ARCANE_WISP.get(), ArcaneWispEntity.createAttributes().build());
        event.put(IRON_SENTINEL.get(), IronSentinelEntity.createAttributes().build());
        event.put(SHADOW_STALKER.get(), ShadowStalkerEntity.createAttributes().build());
        event.put(RUNIC_GOLEM.get(), RunicGolemEntity.createAttributes().build());
        event.put(ARCHON_BOSS.get(), ArchonBossEntity.createAttributes().build());
    }

    private static void onRegisterSpawnPlacements(RegisterSpawnPlacementsEvent event) {
        event.register(
                SHADOW_STALKER.get(),
                SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Monster::checkMonsterSpawnRules,
                RegisterSpawnPlacementsEvent.Operation.REPLACE
        );
        event.register(
                RUNIC_GOLEM.get(),
                SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                RunicGolemEntity::checkCaveSpawnRules,
                RegisterSpawnPlacementsEvent.Operation.REPLACE
        );
    }
}
