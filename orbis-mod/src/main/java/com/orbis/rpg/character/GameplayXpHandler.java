package com.orbis.rpg.character;

import com.orbis.rpg.attribute.OrbisAttributes;
import com.orbis.rpg.config.OrbisServerConfig;
import com.orbis.rpg.quest.QuestService;
import com.orbis.rpg.summon.OrbisSummonEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;

public final class GameplayXpHandler {
    private static final String WARRIOR_ID = "orbis:warrior";
    private static final String ARCHER_ID = "orbis:archer";
    private static final String MAGE_ID = "orbis:mage";
    private static final String SUMMONER_ID = "orbis:summoner";

    private GameplayXpHandler() {
    }

    public static void register(IEventBus gameEventBus) {
        gameEventBus.addListener(GameplayXpHandler::onLivingDamagePre);
        gameEventBus.addListener(GameplayXpHandler::onLivingDeath);
    }

    private static void onLivingDamagePre(LivingDamageEvent.Pre event) {
        if (event.getEntity().level().isClientSide()) {
            return;
        }
        if (event.getSource().is(DamageTypeTags.IS_PROJECTILE)
                && event.getSource().getEntity() instanceof Player attacker) {
            double bonusRangedDamage = attacker.getAttributeValue(OrbisAttributes.RANGED_DAMAGE);
            if (bonusRangedDamage > 0.0D) {
                event.setNewDamage((float) (event.getNewDamage() + bonusRangedDamage));
            }
        }
    }

    private static void onLivingDeath(LivingDeathEvent event) {
        LivingEntity victim = event.getEntity();
        if (victim.level().isClientSide() || victim instanceof Player) {
            return;
        }
        double xpPerHp = OrbisServerConfig.INSTANCE.killXpPerMaxHealth.get();
        if (xpPerHp <= 0.0D) {
            return;
        }

        if (event.getSource().getEntity() instanceof OrbisSummonEntity summon
                && summon.getOwner() instanceof ServerPlayer owner) {
            double originMultiplier = CharacterService.getOriginXpMultiplier(owner);
            long generalXp = Math.max(5L, Math.round(victim.getMaxHealth() * xpPerHp * originMultiplier));
            CharacterService.grantGeneralXp(owner, generalXp);

            long classXp = Math.max(2L, Math.round(generalXp * OrbisServerConfig.INSTANCE.classXpShareRatio.get()));
            CharacterData ownerData = CharacterService.get(owner);
            if (ownerData.hasClass(SUMMONER_ID)) {
                CharacterService.grantClassXp(owner, SUMMONER_ID, classXp);
            } else if (ownerData.hasClass(MAGE_ID)) {
                CharacterService.grantClassXp(owner, MAGE_ID, classXp);
            }
            QuestService.onMobKilled(owner, victim.getType());
            return;
        }

        if (!(event.getSource().getEntity() instanceof ServerPlayer killer)) {
            return;
        }

        double originMultiplier = CharacterService.getOriginXpMultiplier(killer);
        long generalXp = Math.max(5L, Math.round(victim.getMaxHealth() * xpPerHp * originMultiplier));
        CharacterService.grantGeneralXp(killer, generalXp);

        long classXp = Math.max(2L, Math.round(generalXp * OrbisServerConfig.INSTANCE.classXpShareRatio.get()));
        CharacterData data = CharacterService.get(killer);

        if ("indirectMagic".equals(event.getSource().getMsgId()) || event.getSource().is(DamageTypeTags.WITCH_RESISTANT_TO)) {
            if (data.hasClass(MAGE_ID)) {
                CharacterService.grantClassXp(killer, MAGE_ID, classXp);
            }
        } else if (event.getSource().is(DamageTypeTags.IS_PROJECTILE)) {
            if (data.hasClass(ARCHER_ID)) {
                CharacterService.grantClassXp(killer, ARCHER_ID, classXp);
            }
        } else if (event.getSource().getDirectEntity() == killer) {
            if (data.hasClass(WARRIOR_ID)) {
                CharacterService.grantClassXp(killer, WARRIOR_ID, classXp);
            }
        }
        QuestService.onMobKilled(killer, victim.getType());
    }
}
