package net.foxyas.changedaddon.datagen.builders;

import net.minecraft.advancements.Advancement;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

public class AdvancementRequirementsBuilder {

    private final List<String[]> groups = new ArrayList<>();

    public static AdvancementRequirementsBuilder create() {
        return new AdvancementRequirementsBuilder();
    }

    /**
     * Adds a single required criterion (AND).
     * Counts as +1 toward the advancement UI's maxNumber.
     */
    public AdvancementRequirementsBuilder require(String criterion) {
        this.groups.add(new String[]{criterion});
        return this;
    }

    /**
     * Adds each criterion as its own separate requirement (A AND B AND C...).
     * Each criterion counts as +1 toward the advancement UI's maxNumber.
     */
    public AdvancementRequirementsBuilder requireAll(String... criteria) {
        for (String criterion : criteria) {
            require(criterion);
        }
        return this;
    }

    /**
     * Adds each criterion in the collection as its own separate requirement (A AND B AND C...).
     */
    public AdvancementRequirementsBuilder requireAll(Collection<String> criteria) {
        for (String criterion : criteria) {
            require(criterion);
        }
        return this;
    }

    /**
     * Adds an OR group where ANY ONE of the given criteria satisfies this step (A OR B OR C...).
     * The entire group counts as +1 toward the advancement UI's maxNumber.
     */
    public AdvancementRequirementsBuilder requireAnyOf(String... criteria) {
        if (criteria.length == 0) {
            throw new IllegalArgumentException("OR requirement group cannot be empty");
        }
        this.groups.add(Arrays.copyOf(criteria, criteria.length));
        return this;
    }

    /**
     * Adds an OR group from a collection where ANY ONE criterion satisfies this step.
     */
    public AdvancementRequirementsBuilder requireAnyOf(Collection<String> criteria) {
        if (criteria.isEmpty()) {
            throw new IllegalArgumentException("OR requirement group cannot be empty");
        }
        this.groups.add(criteria.toArray(new String[0]));
        return this;
    }

    /**
     * Convenience helper for sequential numbered criteria like "step_1" .. "step_10".
     */
    public AdvancementRequirementsBuilder requireSequence(String prefix, int startInclusive, int endInclusive) {
        for (int i = startInclusive; i <= endInclusive; i++) {
            require(prefix + i);
        }
        return this;
    }

    public String[][] build() {
        return this.groups.toArray(new String[0][]);
    }

    public Advancement.Builder applyTo(Advancement.Builder builder) {
        return builder.requirements(build());
    }
}