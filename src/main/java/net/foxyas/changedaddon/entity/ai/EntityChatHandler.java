package net.foxyas.changedaddon.entity.ai;

import net.foxyas.changedaddon.entity.api.ISpeakableEntity;
import net.minecraft.Util;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;

import java.util.*;

public class EntityChatHandler<T extends PathfinderMob & ISpeakableEntity> {
    protected final T entity;
    protected final Map<String, Component> availableChats = new LinkedHashMap<>();
    protected final List<String> remainingChatKeys = new ArrayList<>();
    protected final Map<String, Boolean> spokenChats = new HashMap<>(); // Map tracking which IDs have been said
    protected final boolean shuffleList;

    /**
     * @param entity      The entity implementing PathfinderMob and ISpeakableEntity
     * @param chatsMap    A map linking unique String IDs to their respective Components
     * @param shuffleList Whether to shuffle the dialogue pool
     */
    public EntityChatHandler(T entity, Map<String, Component> chatsMap, boolean shuffleList) {
        this.entity = entity;
        this.shuffleList = shuffleList;
        this.availableChats.putAll(chatsMap);

        // Initialize and shuffle initial keys
        this.remainingChatKeys.addAll(availableChats.keySet());
        if (this.shuffleList && !remainingChatKeys.isEmpty()) {
            List<String> shuffled = Util.toShuffledList(remainingChatKeys.stream(), entity.getRandom());
            remainingChatKeys.clear();
            remainingChatKeys.addAll(shuffled);
        }
    }

    /**
     * Retrieves the next unique chat ID (String), refilling and reshuffling
     * automatically if the queue is empty, and saves it to the spoken map.
     *
     * @return The next chat ID string, or an empty string if unavailable.
     */
    public String getNextID(boolean simulate) {
        if (availableChats.isEmpty()) {
            return "";
        }

        // If all chats have been said, refill and reshuffle
        if (remainingChatKeys.isEmpty()) {
            remainingChatKeys.addAll(availableChats.keySet());
            if (shuffleList) {
                List<String> shuffled = Util.toShuffledList(remainingChatKeys.stream(), entity.getRandom());
                remainingChatKeys.clear();
                remainingChatKeys.addAll(shuffled);
            }
        }

        // Pop the first key from the randomized list
        String chosenKey = remainingChatKeys.remove(0);

        // Save/record this ID into our spoken map tracker
        if (!simulate) spokenChats.put(chosenKey, true);

        return chosenKey;
    }

    /**
     * Attempts to trigger the next chat line by fetching the next ID
     * and having the entity speak it.
     *
     * @return true if the entity successfully spoke, false otherwise.
     */
    public boolean triggerNextChat() {
        if (!entity.canSpeak() || availableChats.isEmpty()) {
            return false;
        }

        String nextId = getNextID(false);
        if (nextId.isEmpty()) {
            return false;
        }

        Component chatToSay = availableChats.get(nextId);
        if (chatToSay != null) {
            LivingEntity target = entity.getTarget();
            return entity.speak(chatToSay, target);
        }

        return false;
    }

    /**
     * Checks if a specific chat ID has already been spoken/used.
     */
    public boolean hasBeenSaid(String id) {
        return spokenChats.containsKey(id);
    }

    public Map<String, Component> getAvailableChats() {
        return availableChats;
    }

    public List<String> getRemainingChatKeys() {
        return remainingChatKeys;
    }

    /**
     * Gets the map tracking all spoken chat IDs.
     */
    public Map<String, Boolean> getSpokenChats() {
        return spokenChats;
    }
}