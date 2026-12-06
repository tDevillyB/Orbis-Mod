package com.orbis.rpg.character;

import com.orbis.rpg.OrbisMod;
import com.orbis.rpg.quest.QuestData;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public final class OrbisAttachments {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, OrbisMod.MOD_ID);

    public static final Supplier<AttachmentType<CharacterData>> CHARACTER_DATA =
            ATTACHMENT_TYPES.register(
                    "character_data",
                    () -> AttachmentType.builder(CharacterData::createDefault)
                            .serialize(CharacterData.CODEC)
                            .copyOnDeath()
                            .build()
            );

    public static final Supplier<AttachmentType<QuestData>> QUEST_DATA =
            ATTACHMENT_TYPES.register(
                    "quest_data",
                    () -> AttachmentType.builder(QuestData::createDefault)
                            .serialize(QuestData.CODEC)
                            .copyOnDeath()
                            .build()
            );

    private OrbisAttachments() {
    }

    public static void register(IEventBus modEventBus) {
        ATTACHMENT_TYPES.register(modEventBus);
    }
}
