package com.orbis.rpg.ritual.block;

import com.orbis.rpg.character.CharacterData;
import com.orbis.rpg.character.CharacterService;
import com.orbis.rpg.quest.QuestService;
import com.orbis.rpg.registry.OrbisRegistries;
import com.orbis.rpg.ritual.OrbisBlockEntities;
import com.orbis.rpg.ritual.RitualRecipeDefinition;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class RitualAltarBlockEntity extends BlockEntity {
    public static final int PEDESTAL_SCAN_RADIUS = 3;

    private ItemStack storedItem = ItemStack.EMPTY;
    private boolean active = false;
    private ResourceLocation activeRecipeId = null;
    private int progressTicks = 0;
    private int totalTicks = 100;
    private UUID casterUuid = null;
    private final List<BlockPos> linkedPedestals = new ArrayList<>();

    public RitualAltarBlockEntity(BlockPos pos, BlockState state) {
        super(OrbisBlockEntities.RITUAL_ALTAR.get(), pos, state);
    }

    public ItemStack getStoredItem() {
        return storedItem;
    }

    public void setStoredItem(ItemStack stack) {
        this.storedItem = stack.isEmpty() ? ItemStack.EMPTY : stack.copyWithCount(1);
        sync();
    }

    public ItemStack takeStoredItem() {
        ItemStack removed = this.storedItem.copy();
        this.storedItem = ItemStack.EMPTY;
        sync();
        return removed;
    }

    public boolean isActive() {
        return active;
    }

    public int getProgressTicks() {
        return progressTicks;
    }

    public int getTotalTicks() {
        return totalTicks;
    }

    public float getProgressRatio() {
        return totalTicks <= 0 ? 0.0F : Math.min(1.0F, (float) progressTicks / (float) totalTicks);
    }

    public boolean tryStartRitual(ServerPlayer player) {
        if (!(this.level instanceof ServerLevel serverLevel)) {
            return false;
        }
        if (this.active) {
            int pct = Math.round(getProgressRatio() * 100.0F);
            player.displayClientMessage(Component.translatable("message.orbis.ritual.in_progress", pct), true);
            return false;
        }
        if (this.storedItem.isEmpty()) {
            player.displayClientMessage(Component.translatable("message.orbis.ritual.empty_altar"), true);
            return false;
        }

        List<RitualPedestalBlockEntity> pedestals = findNearbyLoadedPedestals(serverLevel);
        Optional<MatchedRitual> matchOpt = findMatchingRecipe(serverLevel, pedestals);
        if (matchOpt.isEmpty()) {
            player.displayClientMessage(Component.translatable("message.orbis.ritual.no_recipe"), true);
            serverLevel.playSound(null, this.worldPosition, SoundEvents.NOTE_BLOCK_BASS.value(), SoundSource.BLOCKS, 0.8F, 0.7F);
            return false;
        }

        MatchedRitual match = matchOpt.get();
        RitualRecipeDefinition recipe = match.recipe();

        CharacterData data = CharacterService.get(player);
        if (!data.characterCreated()) {
            player.displayClientMessage(Component.translatable("message.orbis.ritual.no_character"), true);
            return false;
        }

        if (!recipe.requiredClassId().isEmpty() && recipe.requiredClassLevel() > 0) {
            boolean meetsClass = false;
            for (String classOption : recipe.requiredClassId().split("\\|")) {
                if (data.getClassLevel(classOption.trim()) >= recipe.requiredClassLevel()) {
                    meetsClass = true;
                    break;
                }
            }
            if (!meetsClass) {
                player.displayClientMessage(
                        Component.translatable("message.orbis.ritual.locked", recipe.requiredClassLevel()),
                        true
                );
                return false;
            }
        }

        if (recipe.manaCost() > 0.0D && data.currentMana() < recipe.manaCost()) {
            player.displayClientMessage(
                    Component.translatable("message.orbis.ritual.no_mana", Math.round(recipe.manaCost())),
                    true
            );
            return false;
        }

        if (recipe.manaCost() > 0.0D) {
            CharacterService.setCurrentMana(player, data.currentMana() - recipe.manaCost());
        }

        this.active = true;
        this.activeRecipeId = match.recipeId();
        this.progressTicks = 0;
        this.totalTicks = recipe.durationTicks();
        this.casterUuid = player.getUUID();
        this.linkedPedestals.clear();
        for (RitualPedestalBlockEntity p : match.usedPedestals()) {
            this.linkedPedestals.add(p.getBlockPos().immutable());
        }

        serverLevel.playSound(null, this.worldPosition, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 0.9F, 1.2F);
        player.displayClientMessage(
                Component.translatable("message.orbis.ritual.started", Component.translatable(recipe.nameKey())),
                true
        );
        sync();
        return true;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, RitualAltarBlockEntity altar) {
        if (!(level instanceof ServerLevel serverLevel) || !altar.active) {
            return;
        }

        if (altar.activeRecipeId == null) {
            altar.cancelRitual(serverLevel);
            return;
        }

        Registry<RitualRecipeDefinition> registry =
                serverLevel.registryAccess().registryOrThrow(OrbisRegistries.RITUAL_REGISTRY_KEY);
        RitualRecipeDefinition recipe = registry.get(altar.activeRecipeId);
        if (recipe == null || altar.storedItem.isEmpty()) {
            altar.cancelRitual(serverLevel);
            return;
        }

        if (altar.progressTicks % 10 == 0 && !altar.verifyLinkedPedestals(serverLevel)) {
            altar.cancelRitual(serverLevel);
            return;
        }

        if (altar.progressTicks % 2 == 0) {
            spawnRitualParticles(serverLevel, pos, altar);
        }

        altar.progressTicks++;
        if (altar.progressTicks >= altar.totalTicks) {
            altar.completeRitual(serverLevel, recipe);
        } else if (altar.progressTicks % 10 == 0) {
            altar.setChanged();
        }
    }

    private boolean verifyLinkedPedestals(ServerLevel serverLevel) {
        for (BlockPos pedestalPos : linkedPedestals) {
            if (!(serverLevel.getBlockEntity(pedestalPos) instanceof RitualPedestalBlockEntity pedestal)
                    || pedestal.getStoredItem().isEmpty()) {
                return false;
            }
        }
        return true;
    }

    private void cancelRitual(ServerLevel serverLevel) {
        this.active = false;
        this.activeRecipeId = null;
        this.progressTicks = 0;
        this.linkedPedestals.clear();
        serverLevel.sendParticles(
                ParticleTypes.SMOKE,
                this.worldPosition.getX() + 0.5D,
                this.worldPosition.getY() + 1.1D,
                this.worldPosition.getZ() + 0.5D,
                12,
                0.25D,
                0.25D,
                0.25D,
                0.02D
        );
        serverLevel.playSound(null, this.worldPosition, SoundEvents.BEACON_DEACTIVATE, SoundSource.BLOCKS, 0.8F, 0.8F);
        sync();
    }

    private void completeRitual(ServerLevel serverLevel, RitualRecipeDefinition recipe) {
        for (BlockPos pedestalPos : linkedPedestals) {
            if (serverLevel.getBlockEntity(pedestalPos) instanceof RitualPedestalBlockEntity pedestal) {
                pedestal.setStoredItem(ItemStack.EMPTY);
            }
        }

        Item resultItem = BuiltInRegistries.ITEM.get(recipe.resultItem());
        ItemStack output = new ItemStack(resultItem, Math.min(resultItem.getDefaultMaxStackSize(), recipe.resultCount()));
        this.storedItem = output;

        int remainingExtra = recipe.resultCount() - output.getCount();
        if (remainingExtra > 0) {
            Containers.dropItemStack(
                    serverLevel,
                    this.worldPosition.getX() + 0.5D,
                    this.worldPosition.getY() + 1.2D,
                    this.worldPosition.getZ() + 0.5D,
                    new ItemStack(resultItem, remainingExtra)
            );
        }

        if (this.casterUuid != null && serverLevel.getServer() != null) {
            ServerPlayer caster = serverLevel.getServer().getPlayerList().getPlayer(this.casterUuid);
            if (caster != null) {
                if (recipe.xpRewardGeneral() > 0L) {
                    CharacterService.grantGeneralXp(caster, recipe.xpRewardGeneral());
                }
                if (!recipe.xpRewardClassId().isEmpty() && recipe.xpRewardClassAmount() > 0L) {
                    CharacterData casterData = CharacterService.get(caster);
                    for (String classOption : recipe.xpRewardClassId().split("\\|")) {
                        String trimmed = classOption.trim();
                        if (casterData.hasClass(trimmed)) {
                            CharacterService.grantClassXp(caster, trimmed, recipe.xpRewardClassAmount());
                            break;
                        }
                    }
                }
                caster.displayClientMessage(
                        Component.translatable("message.orbis.ritual.completed", output.getHoverName()),
                        true
                );
                QuestService.onRitualCompleted(caster, recipe.resultItem());
            }
        }

        this.active = false;
        this.activeRecipeId = null;
        this.progressTicks = 0;
        this.casterUuid = null;
        this.linkedPedestals.clear();

        serverLevel.sendParticles(
                ParticleTypes.END_ROD,
                this.worldPosition.getX() + 0.5D,
                this.worldPosition.getY() + 1.25D,
                this.worldPosition.getZ() + 0.5D,
                28,
                0.35D,
                0.45D,
                0.35D,
                0.08D
        );
        serverLevel.playSound(null, this.worldPosition, SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.BLOCKS, 1.0F, 1.05F);
        sync();
    }

    private static void spawnRitualParticles(ServerLevel serverLevel, BlockPos pos, RitualAltarBlockEntity altar) {
        Vec3 altarTop = new Vec3(pos.getX() + 0.5D, pos.getY() + 1.2D, pos.getZ() + 0.5D);
        double angle = (altar.progressTicks * 0.25D);
        double radius = 0.85D * (1.0D - altar.getProgressRatio() * 0.5D);
        serverLevel.sendParticles(
                ParticleTypes.WITCH,
                altarTop.x + Math.cos(angle) * radius,
                altarTop.y,
                altarTop.z + Math.sin(angle) * radius,
                1,
                0.02D,
                0.02D,
                0.02D,
                0.0D
        );

        for (BlockPos pedestalPos : altar.linkedPedestals) {
            Vec3 start = new Vec3(pedestalPos.getX() + 0.5D, pedestalPos.getY() + 1.15D, pedestalPos.getZ() + 0.5D);
            double t = (altar.progressTicks % 20) / 20.0D;
            Vec3 p = start.lerp(altarTop, t);
            serverLevel.sendParticles(ParticleTypes.ENCHANT, p.x, p.y, p.z, 1, 0.03D, 0.03D, 0.03D, 0.0D);
        }
    }

    private List<RitualPedestalBlockEntity> findNearbyLoadedPedestals(ServerLevel level) {
        List<RitualPedestalBlockEntity> result = new ArrayList<>();
        BlockPos min = this.worldPosition.offset(-PEDESTAL_SCAN_RADIUS, -1, -PEDESTAL_SCAN_RADIUS);
        BlockPos max = this.worldPosition.offset(PEDESTAL_SCAN_RADIUS, 1, PEDESTAL_SCAN_RADIUS);
        for (BlockPos check : BlockPos.betweenClosed(min, max)) {
            if (check.equals(this.worldPosition)) {
                continue;
            }
            if (level.getBlockEntity(check) instanceof RitualPedestalBlockEntity pedestal
                    && !pedestal.getStoredItem().isEmpty()) {
                result.add(pedestal);
            }
        }
        return result;
    }

    private Optional<MatchedRitual> findMatchingRecipe(ServerLevel level, List<RitualPedestalBlockEntity> pedestals) {
        ResourceLocation centerId = BuiltInRegistries.ITEM.getKey(this.storedItem.getItem());
        Registry<RitualRecipeDefinition> registry =
                level.registryAccess().registryOrThrow(OrbisRegistries.RITUAL_REGISTRY_KEY);

        for (var entry : registry.entrySet()) {
            RitualRecipeDefinition recipe = entry.getValue();
            if (!recipe.centerItem().equals(centerId)) {
                continue;
            }
            List<RitualPedestalBlockEntity> matched = matchPedestals(recipe.pedestalItems(), pedestals);
            if (matched != null) {
                return Optional.of(new MatchedRitual(entry.getKey().location(), recipe, matched));
            }
        }
        return Optional.empty();
    }

    private static List<RitualPedestalBlockEntity> matchPedestals(
            List<ResourceLocation> requiredItems,
            List<RitualPedestalBlockEntity> availablePedestals
    ) {
        if (requiredItems.size() != availablePedestals.size()) {
            return null;
        }
        Map<ResourceLocation, Integer> neededCounts = new HashMap<>();
        for (ResourceLocation req : requiredItems) {
            neededCounts.merge(req, 1, Integer::sum);
        }

        List<RitualPedestalBlockEntity> used = new ArrayList<>();
        for (RitualPedestalBlockEntity pedestal : availablePedestals) {
            ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(pedestal.getStoredItem().getItem());
            int remaining = neededCounts.getOrDefault(itemId, 0);
            if (remaining <= 0) {
                return null;
            }
            neededCounts.put(itemId, remaining - 1);
            used.add(pedestal);
        }
        return used;
    }

    public void sync() {
        setChanged();
        if (this.level != null && !this.level.isClientSide()) {
            BlockState state = getBlockState();
            this.level.sendBlockUpdated(this.worldPosition, state, state, Block.UPDATE_ALL);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (!storedItem.isEmpty()) {
            tag.put("StoredItem", storedItem.save(registries));
        }
        tag.putBoolean("Active", active);
        tag.putInt("ProgressTicks", progressTicks);
        tag.putInt("TotalTicks", totalTicks);
        if (activeRecipeId != null) {
            tag.putString("ActiveRecipe", activeRecipeId.toString());
        }
        if (casterUuid != null) {
            tag.putUUID("CasterUuid", casterUuid);
        }
        long[] packedPositions = linkedPedestals.stream().mapToLong(BlockPos::asLong).toArray();
        tag.putLongArray("LinkedPedestals", packedPositions);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("StoredItem", Tag.TAG_COMPOUND)) {
            this.storedItem = ItemStack.parseOptional(registries, tag.getCompound("StoredItem"));
        } else {
            this.storedItem = ItemStack.EMPTY;
        }
        this.active = tag.getBoolean("Active");
        this.progressTicks = tag.getInt("ProgressTicks");
        this.totalTicks = Math.max(20, tag.getInt("TotalTicks"));
        this.activeRecipeId = tag.contains("ActiveRecipe", Tag.TAG_STRING)
                ? ResourceLocation.tryParse(tag.getString("ActiveRecipe"))
                : null;
        this.casterUuid = tag.hasUUID("CasterUuid") ? tag.getUUID("CasterUuid") : null;
        this.linkedPedestals.clear();
        if (tag.contains("LinkedPedestals", Tag.TAG_LONG_ARRAY)) {
            for (long packed : tag.getLongArray("LinkedPedestals")) {
                this.linkedPedestals.add(BlockPos.of(packed));
            }
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        if (!storedItem.isEmpty()) {
            tag.put("StoredItem", storedItem.save(registries));
        }
        tag.putBoolean("Active", active);
        tag.putInt("ProgressTicks", progressTicks);
        tag.putInt("TotalTicks", totalTicks);
        return tag;
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    private record MatchedRitual(
            ResourceLocation recipeId,
            RitualRecipeDefinition recipe,
            List<RitualPedestalBlockEntity> usedPedestals
    ) {
    }
}
