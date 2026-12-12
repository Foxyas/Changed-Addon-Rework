package net.foxyas.changedaddon.datagen;

import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagBuilder;
import net.minecraft.tags.TagEntry;
import net.minecraft.tags.TagKey;

/**
 * Mixin for any {@code TagsProvider<T>} (blocks, items, entities, transfur variants...) that gives it
 * {@link #hasEntry} and a duplicate-safe {@link #unique} appender.
 *
 * <pre>{@code
 * public class MyTagsProvider extends TagsProvider<Foo> implements UniqueTagProvider<Foo> {
 *     @Override
 *     public TagBuilder rawBuilder(TagKey<Foo> tag) {
 *         return getOrCreateRawBuilder(tag); // the only thing you have to write
 *     }
 *
 *     @Override
 *     protected void addTags(HolderLookup.Provider provider) {
 *         unique(MY_TAG).add(FOO_A, FOO_B).addTag(OTHER_TAG);
 *     }
 * }
 * }</pre>
 *
 * It talks to the provider's own {@link TagBuilder}, so it works with every provider type
 * (they all extend {@code TagsProvider}) and doesn't need the protected {@code TagAppender} class.
 */
public interface UniqueTagProvider<T> {

    /** Delegate to {@code TagsProvider#getOrCreateRawBuilder}. */
    TagBuilder rawBuilder(TagKey<T> tag);

    /**
     * Does the tag being generated already contain this element? TagEntry has no equals() and build() returns a copy,
     * so entries are compared through toString(): {@code ns:id}, {@code #ns:id} for tags, trailing {@code ?} when optional.
     * <p>
     * Creates the tag's builder if it doesn't exist yet, so call it right before adding to that tag.
     */
    default boolean hasEntry(TagKey<T> tag, ResourceLocation elementId) {
        return containsEntry(rawBuilder(tag), elementId.toString());
    }

    /** Does the tag being generated already reference {@code other} as a nested {@code #tag}? */
    default boolean hasTagEntry(TagKey<T> tag, TagKey<T> other) {
        return containsEntry(rawBuilder(tag), "#" + other.location());
    }

    /** Same chaining as {@code tag(...)}, but anything the tag already has is skipped. Nothing is created until something is added. */
    default Appender<T> unique(TagKey<T> tag) {
        return new Appender<>(this, tag);
    }

    private static boolean containsEntry(TagBuilder builder, String entry) {
        for (TagEntry existing : builder.build()) {
            String text = existing.toString();
            if (text.equals(entry) || text.equals(entry + "?")) return true;
        }
        return false;
    }

    final class Appender<T> {
        private final UniqueTagProvider<T> provider;
        private final TagKey<T> tag;

        private Appender(UniqueTagProvider<T> provider, TagKey<T> tag) {
            this.provider = provider;
            this.tag = tag;
        }

        @SafeVarargs
        public final Appender<T> add(ResourceKey<T>... keys) {
            for (ResourceKey<T> key : keys) {
                addId(key.location());
            }
            return this;
        }

        /** For providers where you only have the registry name (e.g. {@code ForgeRegistries.BLOCKS.getKey(block)}). */
        public Appender<T> addId(ResourceLocation... ids) {
            for (ResourceLocation id : ids) {
                if (!provider.hasEntry(tag, id)) {
                    provider.rawBuilder(tag).addElement(id);
                }
            }
            return this;
        }

        public Appender<T> addTag(TagKey<T> other) {
            if (!provider.hasTagEntry(tag, other)) {
                provider.rawBuilder(tag).addTag(other.location());
            }
            return this;
        }

        @SafeVarargs
        public final Appender<T> addTags(TagKey<T>... others) {
            for (TagKey<T> other : others) {
                addTag(other);
            }
            return this;
        }
    }
}