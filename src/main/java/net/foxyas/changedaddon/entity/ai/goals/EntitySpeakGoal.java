package net.foxyas.changedaddon.entity.ai.goals;

import net.foxyas.changedaddon.entity.api.ISpeakableEntity;
import net.minecraft.Util;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.*;

public class EntitySpeakGoal<T extends PathfinderMob & ISpeakableEntity> extends Goal {
    protected final T entity;
    protected final Map<String, Component> availableChats = new LinkedHashMap<>();
    protected final List<String> remainingChatKeys = new ArrayList<>();
    protected final boolean shuffleList;

    private final int interval;
    private double baseChance;
    private double chanceMul = 1;
    private int cooldown;
    private final String nbtKey; // Unique NBT prefix in case you have multiple speech goals

    /**
     * @param entity       The entity implementing LivingEntity and ISpeakableEntity
     * @param chatsMap     A map linking unique String IDs to their respective Components (e.g., "chat_1" -> Component.translatable(...))
     * @param interval     Ticks between each check
     * @param baseChance       Probability to speak when interval is reached
     * @param nbtKey Unique save tag identifier for this specific goal instance
     */
    public EntitySpeakGoal(T entity, Map<String, Component> chatsMap, int interval, double baseChance, boolean shuffleList, String nbtKey) {
        this.entity = entity;
        this.shuffleList = shuffleList;
        this.availableChats.putAll(chatsMap);
        this.interval = interval;
        this.baseChance = baseChance;
        this.nbtKey = nbtKey;
        
        // Initialize remaining keys if empty
        this.remainingChatKeys.addAll(availableChats.keySet());
        
        this.setFlags(EnumSet.noneOf(Goal.Flag.class));
    }

    @Override
    public boolean canUse() {
        if (!entity.canSpeak() || availableChats.isEmpty()) {
            return false;
        }

        if (cooldown > 0) {
            cooldown--;
            return false;
        }

        if (entity.getRandom().nextDouble() > getChance()) {
            cooldown = interval;
            return false;
        }

        return true;
    }

    @Override
    public boolean canContinueToUse() {
        return false;
    }

    @Override
    public void start() {
        super.start();

        // If all chats have been said, refill and reshuffle
        if (remainingChatKeys.isEmpty()) {
            remainingChatKeys.addAll(availableChats.keySet());
            if (shuffleList) Util.toShuffledList(remainingChatKeys.stream(), entity.getRandom());
        }

        // Pop the first key from the randomized list
        String chosenKey = remainingChatKeys.remove(0);
        Component chatToSay = availableChats.get(chosenKey);

        if (chatToSay != null) {
            LivingEntity target = entity.getTarget();
            entity.speak(chatToSay, target);
        }

        cooldown = interval;
    }

    public void setChanceMul(double chanceMul) {
        this.chanceMul = chanceMul;
    }

    public double getChanceMul() {
        return chanceMul;
    }

    public void setBaseChance(double chance) {
        this.baseChance = chance;
    }

    public double getBaseChance() {
        return baseChance;
    }

    public double getChance() {
        return baseChance * this.chanceMul;
    }

    /**
     * Call this inside your entity's addAdditionalSaveData(CompoundTag tag) method
     */
    public void saveData(CompoundTag tag) {
        CompoundTag goalTag = new CompoundTag();
        goalTag.putInt("Cooldown", cooldown);

        ListTag listTag = new ListTag();
        for (String key : remainingChatKeys) {
            listTag.add(StringTag.valueOf(key));
        }
        goalTag.put("RemainingChats", listTag);

        tag.put(nbtKey, goalTag);
    }

    /**
     * Call this inside your entity's readAdditionalSaveData(CompoundTag tag) method
     */
    public void loadData(CompoundTag tag) {
        String tagName = nbtKey;
        if (tag.contains(tagName, Tag.TAG_COMPOUND)) {
            CompoundTag goalTag = tag.getCompound(tagName);
            this.cooldown = goalTag.getInt("Cooldown");

            this.remainingChatKeys.clear();
            ListTag listTag = goalTag.getList("RemainingChats", Tag.TAG_STRING);
            for (int i = 0; i < listTag.size(); i++) {
                String key = listTag.getString(i);
                // Ensure the loaded key still exists in available chats
                if (availableChats.containsKey(key)) {
                    this.remainingChatKeys.add(key);
                }
            }
        }
        
        // Safety fallback if NBT was empty or invalid
        if (remainingChatKeys.isEmpty()) {
            remainingChatKeys.addAll(availableChats.keySet());
            if (shuffleList) Util.toShuffledList(remainingChatKeys.stream(), entity.getRandom());
        }
    }
}