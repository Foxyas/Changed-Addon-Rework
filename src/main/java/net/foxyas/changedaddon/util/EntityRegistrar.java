package net.foxyas.changedaddon.util;

import com.mojang.datafixers.util.Pair;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.network.PlayMessages;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Registers entity types and remembers everything else the mod needs to know about them
 * (attributes, loot, latex / accessory flags, custom groups), so none of that has to be
 * maintained as a separate hand-written list.
 *
 * <pre>{@code
 * RegistryObject<EntityType<WolfyEntity>> WOLFY =
 *         registrar.latex("wolfy", WolfyEntity.class, WolfyEntity::new)
 *                 .clientFactory(WolfyEntity::new)
 *                 .fireImmune()
 *                 .attributes(WolfyEntity::createAttributes)
 *                 .register();
 * }</pre>
 *
 * Defaults: {@link MobCategory#MONSTER}, size 0.7 x 1.93, tracking range 64, update interval 3,
 * can use accessories.
 */
public final class EntityRegistrar {

    private final DeferredRegister<EntityType<?>> registry;

    private final List<Supplier<EntityType<?>>> latexEntities = new ArrayList<>();
    private final List<Supplier<EntityType<?>>> accessoryEntities = new ArrayList<>();
    private final List<Pair<Supplier<EntityType<?>>, Supplier<LootTable.Builder>>> lootEntries = new ArrayList<>();
    private final List<Pair<Supplier<EntityType<? extends LivingEntity>>, Supplier<AttributeSupplier.Builder>>> attributeEntries = new ArrayList<>();
    private final Map<String, List<Supplier<EntityType<?>>>> groups = new HashMap<>();

    public EntityRegistrar(DeferredRegister<EntityType<?>> registry) {
        this.registry = registry;
    }

    // ------------------------------------------------------------------ entry points ------------------------------------------------------------------ //

    /**
     * Starts a latex entity. The {@code type} token only exists so Java can infer {@code T}
     * (constructor references are overloaded, so it can't infer it from them alone).
     */
    public <T extends LivingEntity> Entry<T> latex(String name, Class<T> type, EntityType.EntityFactory<T> factory) {
        return new Entry<>(this, name, factory, true);
    }

    /** Starts a non-latex ("organic") entity. See {@link #latex}. */
    public <T extends LivingEntity> Entry<T> organic(String name, Class<T> type, EntityType.EntityFactory<T> factory) {
        return new Entry<>(this, name, factory, false);
    }

    public <T extends LivingEntity> Entry<T> latex(String name, EntityType.EntityFactory<T> factory) {
        return new Entry<>(this, name, factory, true);
    }

    /** Starts a non-latex ("organic") entity. See {@link #latex}. */
    public <T extends LivingEntity> Entry<T> organic(String name, EntityType.EntityFactory<T> factory) {
        return new Entry<>(this, name, factory, false);
    }

    /** Registers a plain entity (projectiles etc.) that needs none of the tracking done for Changed entities. */
    public <T extends Entity> RegistryObject<EntityType<T>> simple(String name, EntityType.Builder<T> builder) {
        return registry.register(name, () -> builder.build(name));
    }

    // ------------------------------------------------------------------ queries ------------------------------------------------------------------ //

    /** Live view of every entity registered through {@link #latex}. */
    public List<Supplier<EntityType<?>>> latexEntities() {
        return Collections.unmodifiableList(latexEntities);
    }

    /** Live view of every entity (latex or organic) that can use accessories. */
    public List<Supplier<EntityType<?>>> accessoryEntities() {
        return Collections.unmodifiableList(accessoryEntities);
    }

    /** Live view of every entity registered with a loot table, paired with its loot builder. */
    public List<Pair<Supplier<EntityType<?>>, Supplier<LootTable.Builder>>> lootEntries() {
        return Collections.unmodifiableList(lootEntries);
    }

    /** Live view of every entity registered with attributes, paired with its attribute builder. */
    public List<Pair<Supplier<EntityType<? extends LivingEntity>>, Supplier<AttributeSupplier.Builder>>> attributeEntries() {
        return Collections.unmodifiableList(attributeEntries);
    }

    /** Resolved entity types of a group, in registration order. Returns a new, mutable list. */
    public @NotNull List<EntityType<?>> group(String name) {
        List<EntityType<?>> result = new ArrayList<>();
        for (Supplier<EntityType<?>> supplier : groups.getOrDefault(name, List.of())) {
            result.add(supplier.get());
        }
        return result;
    }

    /** Resolves the suppliers into a new list sorted by registry path. */
    public static @NotNull List<EntityType<?>> resolveSorted(Collection<? extends Supplier<? extends EntityType<?>>> suppliers) {
        List<EntityType<?>> result = new ArrayList<>(suppliers.size());
        for (Supplier<? extends EntityType<?>> supplier : suppliers) {
            result.add(supplier.get());
        }
        result.sort(Comparator.comparing((EntityType<?> type) -> Objects.requireNonNull(ForgeRegistries.ENTITY_TYPES.getKey(type)).getPath()));
        return result;
    }

    // ------------------------------------------------------------------ attributes ------------------------------------------------------------------ //

    /** Call from the {@link EntityAttributeCreationEvent} handler. Registers every attribute set declared via {@link Entry#attributes}. */
    public void registerAttributes(EntityAttributeCreationEvent event) {
        for (Pair<Supplier<EntityType<? extends LivingEntity>>, Supplier<AttributeSupplier.Builder>> entry : attributeEntries) {
            EntityType<? extends LivingEntity> type = entry.getFirst().get();
            if (!DefaultAttributes.hasSupplier(type)) {
                event.put(type, entry.getSecond().get().build());
            }
        }
    }

    // ------------------------------------------------------------------ builder ------------------------------------------------------------------ //

    public static final class Entry<T extends LivingEntity> {
        private final EntityRegistrar owner;
        private final String name;
        private final EntityType.EntityFactory<T> factory;
        private final boolean latex;

        private BiFunction<PlayMessages.SpawnEntity, Level, T> clientFactory;
        private MobCategory category = MobCategory.MONSTER;
        private float width = 0.7f;
        private float height = 1.93f;
        // null = don't call the setter, i.e. keep the vanilla default
        private Integer trackingRange = 64;
        private Integer updateInterval = 3;
        private Integer clientTrackingRange;
        private boolean velocityUpdates;
        private boolean fireImmune;
        private boolean accessories = true;
        private Supplier<LootTable.Builder> loot;
        private Supplier<AttributeSupplier.Builder> attributes;
        private final Set<String> groupNames = new LinkedHashSet<>();
        private final List<Consumer<EntityType.Builder<T>>> customizers = new ArrayList<>();

        private Entry(EntityRegistrar owner, String name, EntityType.EntityFactory<T> factory, boolean latex) {
            this.owner = owner;
            this.name = name;
            this.factory = factory;
            this.latex = latex;
        }

        /** Forge's custom client spawn factory (usually the {@code (PlayMessages.SpawnEntity, Level)} constructor). */
        public Entry<T> clientFactory(BiFunction<PlayMessages.SpawnEntity, Level, T> clientFactory) {
            this.clientFactory = clientFactory;
            return this;
        }

        public Entry<T> category(MobCategory category) {
            this.category = category;
            return this;
        }

        public Entry<T> size(float width, float height) {
            this.width = width;
            this.height = height;
            return this;
        }

        public Entry<T> trackingRange(int range) {
            this.trackingRange = range;
            return this;
        }

        public Entry<T> updateInterval(int interval) {
            this.updateInterval = interval;
            return this;
        }

        /** Drops the default 64 / 3 tracking so vanilla's defaults apply. Can be combined with {@link #trackingRange} afterwards. */
        public Entry<T> vanillaTracking() {
            this.trackingRange = null;
            this.updateInterval = null;
            return this;
        }

        public Entry<T> clientTracking(int range) {
            this.clientTrackingRange = range;
            return this;
        }

        public Entry<T> velocityUpdates() {
            this.velocityUpdates = true;
            return this;
        }

        public Entry<T> fireImmune() {
            this.fireImmune = true;
            return this;
        }

        /** Excludes the entity from the accessory-capable list. */
        public Entry<T> noAccessories() {
            this.accessories = false;
            return this;
        }

        public Entry<T> loot(Supplier<LootTable.Builder> loot) {
            this.loot = loot;
            return this;
        }

        public Entry<T> attributes(Supplier<AttributeSupplier.Builder> attributes) {
            this.attributes = attributes;
            return this;
        }

        /** Adds the entity to named groups, readable later through {@link EntityRegistrar#group(String)}. */
        public Entry<T> group(String... names) {
            Collections.addAll(this.groupNames, names);
            return this;
        }

        /** Escape hatch for anything the fluent API doesn't cover. */
        public Entry<T> configure(Consumer<EntityType.Builder<T>> customizer) {
            this.customizers.add(customizer);
            return this;
        }

        public RegistryObject<EntityType<T>> register() {
            RegistryObject<EntityType<T>> object = owner.registry.register(name, () -> createBuilder().build(name));

            if (latex) owner.latexEntities.add(object::get);
            if (accessories) owner.accessoryEntities.add(object::get);
            if (loot != null) owner.lootEntries.add(Pair.of(object::get, loot));
            if (attributes != null) owner.attributeEntries.add(Pair.of(object::get, attributes));
            for (String group : groupNames) {
                owner.groups.computeIfAbsent(group, key -> new ArrayList<>()).add(object::get);
            }
            return object;
        }

        private EntityType.Builder<T> createBuilder() {
            EntityType.Builder<T> builder = EntityType.Builder.of(factory, category).sized(width, height);
            if (trackingRange != null) builder.setTrackingRange(trackingRange);
            if (updateInterval != null) builder.setUpdateInterval(updateInterval);
            if (clientTrackingRange != null) builder.clientTrackingRange(clientTrackingRange);
            if (velocityUpdates) builder.setShouldReceiveVelocityUpdates(true);
            if (fireImmune) builder.fireImmune();
            if (clientFactory != null) builder.setCustomClientFactory(clientFactory);
            customizers.forEach(customizer -> customizer.accept(builder));
            return builder;
        }
    }
}