package net.foxyas.changedaddon.client.renderer.layers.colorFunctions;

import net.foxyas.changedaddon.client.renderer.renderTypes.ChangedAddonRenderTypes;
import net.foxyas.changedaddon.entity.advanced.LuminaraFlowerBeastEntity;
import net.ltxprogrammer.changed.client.RenderColorData;
import net.ltxprogrammer.changed.client.RenderColorFunction;
import net.ltxprogrammer.changed.entity.BasicPlayerInfo;
import net.ltxprogrammer.changed.util.Color3;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public class LuminaraCosmicColorFunction<T extends LuminaraFlowerBeastEntity> implements RenderColorFunction<T> {

    private final RenderColorFunction<T> defaultFunction;

    public LuminaraCosmicColorFunction(RenderColorFunction<T> defaultFunction) {
        this.defaultFunction = defaultFunction;
    }

    public static <T extends LuminaraFlowerBeastEntity> LuminaraCosmicColorFunction<T> fromRenderColorFunction(RenderColorFunction<T> RenderColorFunction) {
        return new LuminaraCosmicColorFunction<>(RenderColorFunction);
    }

    @Override
    public @Nullable RenderColorData getColor(T t, BasicPlayerInfo basicPlayerInfo) {
        if (!t.hasCosmicWings()) return defaultFunction.getColor(t, basicPlayerInfo);

        RenderColorData defaultFunctionColor = defaultFunction.getColor(t, basicPlayerInfo);
        if (defaultFunctionColor == null) return null;
        Color3 color = defaultFunctionColor.getColor();
        float red = color.red(); //- pulse;
        float green = color.green(); //- pulse;
        float blue = color.blue(); //- pulse;
        float alpha = defaultFunctionColor.getAlpha();

        Color3 color3 = new Color3(red, green, blue);
        return new RenderColorData() {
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
                return ChangedAddonRenderTypes.dynamicGalaxy(resourceLocation);
            }
        };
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
