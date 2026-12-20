package net.foxyas.changedaddon.mixins.items;

import net.foxyas.changedaddon.ChangedAddonMod;
import net.foxyas.changedaddon.item.api.LatexSyringeUtil;
import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.ltxprogrammer.changed.item.LatexSyringe;
import net.ltxprogrammer.changed.item.LatexTippedArrowItem;
import net.ltxprogrammer.changed.item.Syringe;
import net.ltxprogrammer.changed.util.UniversalDist;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Predicate;

@Mixin(value = LatexTippedArrowItem.class, remap = false)
public class LatexTippedArrowItemMixin {

    @Inject(method = "fillItemList", at = @At(value = "INVOKE", target = "Lnet/ltxprogrammer/changed/entity/variant/TransfurVariant;getPublicTransfurVariants()Ljava/util/stream/Stream;", shift = At.Shift.AFTER))
    private void fillItemListHook(Predicate<TransfurVariant<?>> predicate, CreativeModeTab.ItemDisplayParameters parameters, CreativeModeTab.Output output, CallbackInfo ci) {
        LatexTippedArrowItem self = (LatexTippedArrowItem) (Object) this;
        TransfurVariant.getPublicTransfurVariants()
                .filter((transfurVariant -> transfurVariant.getFormId().getNamespace().equals(ChangedAddonMod.MODID)))
                .forEach((variant) -> output.accept(Syringe.setOwner(Syringe.setPureVariant(new ItemStack(self), variant.getFormId()), UniversalDist.getLocalPlayer())));
    }

    @Inject(method = "appendHoverText", at = @At("RETURN"), remap = true)
    private void appendHoverTextHook(ItemStack p_43359_, @Nullable Level p_43360_, List<Component> p_43361_, TooltipFlag p_43362_, CallbackInfo ci) {
        LatexSyringeUtil.addPurifiedTooltip(p_43359_, p_43360_, p_43361_, p_43362_);
    }
}
