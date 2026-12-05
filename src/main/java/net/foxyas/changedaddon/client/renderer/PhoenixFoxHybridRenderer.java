package net.foxyas.changedaddon.client.renderer;

import net.foxyas.changedaddon.ChangedAddonMod;
import net.foxyas.changedaddon.client.model.PhoenixFoxHybridModel;
import net.foxyas.changedaddon.entity.simple.PhoenixFoxHybridEntity;
import net.ltxprogrammer.changed.client.renderer.AdvancedHumanoidRenderer;
import net.ltxprogrammer.changed.client.renderer.layers.CustomEyesLayer;
import net.ltxprogrammer.changed.client.renderer.layers.EmissiveBodyLayer;
import net.ltxprogrammer.changed.client.renderer.layers.GasMaskLayer;
import net.ltxprogrammer.changed.client.renderer.layers.TransfurCapeLayer;
import net.ltxprogrammer.changed.client.renderer.model.armor.ArmorLatexMaleWingedDragonModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public class PhoenixFoxHybridRenderer extends AdvancedHumanoidRenderer<PhoenixFoxHybridEntity, PhoenixFoxHybridModel> {
    public static final ResourceLocation TEXTURE =
            ChangedAddonMod.entityTextureLoc(("phoenix_fox_hybrid/phoenix_fox"));
    public static final ResourceLocation EMISSIVE_TEXTURE =
            ChangedAddonMod.entityTextureLoc("phoenix_fox_hybrid/phoenix_fox_emissive");

    public PhoenixFoxHybridRenderer(EntityRendererProvider.Context context) {
        // The model uses the winged-dragon animator preset, so it shares that armor model set.
        super(context, new PhoenixFoxHybridModel(context.bakeLayer(PhoenixFoxHybridModel.LAYER_LOCATION)), ArmorLatexMaleWingedDragonModel.MODEL_SET, 0.5F);
        this.addLayer(TransfurCapeLayer.normalCape(this, context.getModelSet()));
        this.addLayer(new CustomEyesLayer<>(this, context.getModelSet()));
        this.addLayer(GasMaskLayer.forSnouted(this, context.getModelSet()));
        this.addLayer(new EmissiveBodyLayer<>(this, EMISSIVE_TEXTURE));
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(@NotNull PhoenixFoxHybridEntity entity) {
        return TEXTURE;
    }
}