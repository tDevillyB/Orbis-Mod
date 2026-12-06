package com.orbis.rpg.summon;

import com.orbis.rpg.attribute.OrbisAttributes;
import com.orbis.rpg.network.OrbisNetwork;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class SummonManager {
    private static final Map<UUID, List<UUID>> ACTIVE_SUMMONS = new HashMap<>();

    private SummonManager() {
    }

    public static void trackExistingSummon(UUID ownerUuid, UUID summonUuid) {
        List<UUID> list = ACTIVE_SUMMONS.computeIfAbsent(ownerUuid, id -> new ArrayList<>());
        if (!list.contains(summonUuid)) {
            list.add(summonUuid);
        }
    }

    public static int getMaxSummons(ServerPlayer player) {
        return Math.max(0, (int) Math.floor(player.getAttributeValue(OrbisAttributes.MAX_SUMMONS)));
    }

    public static <T extends OrbisSummonEntity> boolean spawnSummon(
            ServerPlayer owner,
            EntityType<T> entityType,
            int lifetimeTicks
    ) {
        int maxSummons = getMaxSummons(owner);
        if (maxSummons <= 0) {
            owner.displayClientMessage(Component.translatable("message.orbis.summon.no_slots"), true);
            return false;
        }

        List<OrbisSummonEntity> alive = collectAliveSummons(owner);
        while (alive.size() >= maxSummons && !alive.isEmpty()) {
            OrbisSummonEntity oldest = alive.removeFirst();
            if (oldest.level() instanceof ServerLevel oldLevel) {
                oldest.despawnWithEffect(oldLevel);
            } else {
                oldest.discard();
            }
        }

        ServerLevel level = owner.serverLevel();
        T summon = entityType.create(level);
        if (summon == null) {
            return false;
        }

        double angle = owner.getRandom().nextDouble() * Math.PI * 2.0D;
        double spawnX = owner.getX() + Math.cos(angle) * 1.6D;
        double spawnY = owner.getY() + 0.1D;
        double spawnZ = owner.getZ() + Math.sin(angle) * 1.6D;

        summon.moveTo(spawnX, spawnY, spawnZ, owner.getYRot(), 0.0F);
        summon.setOwnerUUID(owner.getUUID());
        summon.setBonusSummonDamage((float) owner.getAttributeValue(OrbisAttributes.SUMMON_DAMAGE));
        summon.setRemainingLifeTicks(lifetimeTicks);

        level.addFreshEntity(summon);
        ACTIVE_SUMMONS.computeIfAbsent(owner.getUUID(), id -> new ArrayList<>()).add(summon.getUUID());

        level.sendParticles(ParticleTypes.ENCHANT, spawnX, spawnY + 0.5D, spawnZ, 16, 0.3D, 0.4D, 0.3D, 0.1D);
        level.playSound(null, spawnX, spawnY, spawnZ, SoundEvents.EVOKER_CAST_SPELL, SoundSource.PLAYERS, 0.9F, 1.2F);
        syncCount(owner);
        return true;
    }

    public static int dismissAll(ServerPlayer owner) {
        List<OrbisSummonEntity> alive = collectAliveSummons(owner);
        int count = alive.size();
        for (OrbisSummonEntity summon : alive) {
            if (summon.level() instanceof ServerLevel level) {
                summon.despawnWithEffect(level);
            } else {
                summon.discard();
            }
        }
        ACTIVE_SUMMONS.remove(owner.getUUID());
        syncCount(owner);
        return count;
    }

    public static void syncCount(ServerPlayer owner) {
        int count = collectAliveSummons(owner).size();
        OrbisNetwork.sendSummonsSync(owner, count);
    }

    public static void clearTracking(UUID ownerUuid) {
        ACTIVE_SUMMONS.remove(ownerUuid);
    }

    private static List<OrbisSummonEntity> collectAliveSummons(ServerPlayer owner) {
        List<UUID> uuids = ACTIVE_SUMMONS.computeIfAbsent(owner.getUUID(), id -> new ArrayList<>());
        List<OrbisSummonEntity> result = new ArrayList<>();
        MinecraftServer server = owner.getServer();
        if (server == null) {
            return result;
        }

        Iterator<UUID> iterator = uuids.iterator();
        while (iterator.hasNext()) {
            UUID summonUuid = iterator.next();
            OrbisSummonEntity found = findSummonAcrossLevels(server, summonUuid);
            if (found != null && found.isAlive() && owner.getUUID().equals(found.getOwnerUUID())) {
                result.add(found);
            } else {
                iterator.remove();
            }
        }
        return result;
    }

    private static OrbisSummonEntity findSummonAcrossLevels(MinecraftServer server, UUID summonUuid) {
        for (ServerLevel level : server.getAllLevels()) {
            Entity entity = level.getEntity(summonUuid);
            if (entity instanceof OrbisSummonEntity summon) {
                return summon;
            }
        }
        return null;
    }
}
