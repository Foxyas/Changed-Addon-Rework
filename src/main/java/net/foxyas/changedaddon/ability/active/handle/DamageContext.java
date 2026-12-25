package net.foxyas.changedaddon.ability.active.handle;

import com.mojang.datafixers.util.Either;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public record DamageContext(@Nullable DamageSourceInstance damageSourceInstance, @Nullable Projectile projectile) {

    public DamageContext(@Nullable DamageSourceInstance damageSourceInstance) {
        this(damageSourceInstance, null);
    }

    public DamageContext(@Nullable Projectile projectile) {
        this(null, projectile);
    }

    public DamageContext ifDamageSource(Consumer<DamageSourceInstance> damageSourceInstanceConsumer) {
        if (damageSourceInstance != null) damageSourceInstanceConsumer.accept(damageSourceInstance);
        return this;
    }

    public DamageContext ifProjectile(Consumer<Projectile> projectileConsumer) {
        if (projectile != null) projectileConsumer.accept(projectile);
        return this;
    }

    public DamageContext ifBoth(BiConsumer<DamageSourceInstance, Projectile> biConsumer) {
        if (projectile != null && damageSourceInstance != null) biConsumer.accept(damageSourceInstance, projectile);
        return this;
    }

    public Optional<DamageSourceInstance> getDamage() {
        return Optional.ofNullable(damageSourceInstance);
    }

    public Optional<Projectile> getProjectile() {
        return Optional.ofNullable(projectile);
    }

    public Either<DamageSourceInstance, Projectile> asEither() {
        return damageSourceInstance != null ? Either.left(damageSourceInstance) : Either.right(projectile);
    }

    public boolean isProjectile() {
        return this.getProjectile().isPresent();
    }

    public boolean isDamageSource() {
        return this.getDamage().isPresent();
    }

    @Nullable
    public Entity resolveSourceEntity() {
        if (damageSourceInstance != null) {
            Entity direct = damageSourceInstance.getDirectEntity();
            return direct != null ? direct : damageSourceInstance.getEntity();
        }
        return projectile;
    }

    @Nullable
    public LivingEntity resolveLivingAttacker() {
        if (damageSourceInstance != null) {
            if (damageSourceInstance.getDirectEntity() instanceof LivingEntity living) return living;
            if (damageSourceInstance.getEntity() instanceof LivingEntity living) return living;
        }
        if (projectile != null && projectile.getOwner() instanceof LivingEntity living) {
            return living;
        }
        return null;
    }
}
