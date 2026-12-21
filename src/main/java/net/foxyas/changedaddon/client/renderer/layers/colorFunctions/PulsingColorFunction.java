package net.foxyas.changedaddon.client.renderer.layers.colorFunctions;

import net.foxyas.changedaddon.entity.simple.LuminaraCrystalBeing;
import net.ltxprogrammer.changed.client.RenderColorData;
import net.ltxprogrammer.changed.client.RenderColorFunction;
import net.ltxprogrammer.changed.entity.BasicPlayerInfo;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.util.Color3;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public class PulsingColorFunction<T extends ChangedEntity> implements RenderColorFunction<T> {

    private final RenderColorFunction<T> defaultFunction;

    public PulsingColorFunction(RenderColorFunction<T> defaultFunction) {
        this.defaultFunction = defaultFunction;
    }

    public static <T extends ChangedEntity> PulsingColorFunction<T> fromRenderColorFunction(RenderColorFunction<T> colorFunction) {
        return new PulsingColorFunction<>(colorFunction);
    }

    @Override
    public @Nullable RenderColorData getColor(T t, BasicPlayerInfo basicPlayerInfo) {
        RenderColorData defaultFunctionColor = defaultFunction.getColor(t, basicPlayerInfo);
        if (defaultFunctionColor == null) return null;
        Color3 color = defaultFunctionColor.getColor();
        int ageInTicks = t.tickCount;
        float pulseFactor = t instanceof LuminaraCrystalBeing luminaraCrystalBeing ? luminaraCrystalBeing.getPulseFactor(0.1f, 1f) :
                (float) (Math.sin(ageInTicks * 0.1f) + 1) / 2;

        float intensity = 1f;
        float pulse = pulseFactor * intensity;
        float red = color.red(); //- pulse;
        float green = color.green(); //- pulse;
        float blue = color.blue(); //- pulse;
        float alpha = defaultFunctionColor.getAlpha() - pulse;

        Color3 color3 = new Color3(red, green, blue);
        RenderColorData colorData = new RenderColorData() {
            @Override
            public Color3 getColor() {
                return color3;
            }

            @Override
            public float getAlpha() {
                return alpha;
            }

            @Override
            public RenderType getRenderType(ResourceLocation resourceLocation) {
                return RenderType.entityTranslucentEmissive(resourceLocation);
            }
        };
        return colorData;
    }

    @Override
    public RenderColorData apply(T entity, BasicPlayerInfo bpi) {
        return RenderColorFunction.super.apply(entity, bpi);
    }

    @Override
    public Optional<RenderColorData> getColorSafe(T entity, BasicPlayerInfo bpi) {
        return RenderColorFunction.super.getColorSafe(entity, bpi);
    }
}
