package net.foxyas.changedaddon.entity.simple;

import net.foxyas.changedaddon.entity.api.IDynamicColors;
import net.foxyas.changedaddon.util.ColorUtil;
import net.ltxprogrammer.changed.entity.*;
import net.ltxprogrammer.changed.entity.variant.TransfurVariantInstance;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.ltxprogrammer.changed.util.Color3;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public abstract class LuminaraCrystalBeing extends ChangedEntity implements GenderedEntity, EntityColorProvider, IDynamicColors {

    private static final Color3 DARK_CRYSTAL = Color3.parseHex("#06040a");
    private static final Color3 LIGHT_CRYSTAL = Color3.parseHex("#f7d6f1");

    public LuminaraCrystalBeing(EntityType<? extends ChangedEntity> type, Level level) {
        super(type, level);
    }

    /**
     * Matches the wave in PulsingColorFunction: oscillates smoothly between 0.0 and 1.0.
     */
    public float getPulseFactor(float speed, float intensity) {
        float wave = (float) (Math.sin(this.tickCount * speed) + 1.0) / 2f;
        return Mth.clamp(wave * intensity, 0.0f, 1.0f);
    }

    protected Color3 pulseColor(Color3 baseColor, Color3 pulseTarget, float speed, float intensity) {
        float t = getPulseFactor(speed, intensity);
        return new Color3(
                Mth.lerp(t, baseColor.red(), pulseTarget.red()),
                Mth.lerp(t, baseColor.green(), pulseTarget.green()),
                Mth.lerp(t, baseColor.blue(), pulseTarget.blue())
        );
    }

    @Override
    public TransfurMode getTransfurMode() {
        return TransfurMode.NONE;
    }

    @Override
    public Color3 getTransfurColor(TransfurCause cause) {
        Color3 base = ColorUtil.lerpTFColors(this.maybeGetUnderlying(), 1, DARK_CRYSTAL, LIGHT_CRYSTAL);
        // Pulses softly toward the bright crystal tone; adjust speed/intensity to taste
        if (ProcessTransfur.getPlayerTransfurVariantSafe(getUnderlyingPlayer()).map(TransfurVariantInstance::isTransfurring).orElse(false)) {
            return base;
        }
        return pulseColor(base, LIGHT_CRYSTAL, 0.1f, 1f);
    }

    @Override
    public Color3 getBackColor() {
        return ColorUtil.lerpTFColors(this.maybeGetUnderlying(), 1, DARK_CRYSTAL, LIGHT_CRYSTAL);
    }

    @Override
    public Color3 getFrontColor() {
        return pulseColor(LIGHT_CRYSTAL, DARK_CRYSTAL, 0.1f, 1f);
    }

    @Override
    public @Nullable DynamicColorScheme getAbilityWheelColorScheme() {
        return new DynamicColorScheme(DARK_CRYSTAL, LIGHT_CRYSTAL);
    }
}