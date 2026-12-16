package net.foxyas.changedaddon.mixins.mods.changed;

import net.foxyas.changedaddon.entity.api.IDynamicColors;
import net.ltxprogrammer.changed.client.gui.AbstractRadialScreen;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.ltxprogrammer.changed.util.Color3;
import net.ltxprogrammer.changed.util.EntityUtil;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = AbstractRadialScreen.class, remap = false)
public abstract class AbstractRadialScreenMixin<T extends AbstractContainerMenu> extends AbstractContainerScreen<T> {

    public AbstractRadialScreenMixin(T pMenu, Inventory pPlayerInventory, Component pTitle) {
        super(pMenu, pPlayerInventory, pTitle);
    }

    @Mutable
    @Shadow
    @Final
    private Color3 primaryColor;

    @Mutable
    @Shadow
    @Final
    private Color3 secondaryColor;

    @Inject(method = "<init>(Lnet/minecraft/world/inventory/AbstractContainerMenu;Lnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/network/chat/Component;Lnet/ltxprogrammer/changed/util/Color3;Lnet/ltxprogrammer/changed/util/Color3;Lnet/minecraft/world/entity/LivingEntity;)V", at = @At("TAIL"))
    private void setColors(AbstractContainerMenu menu, Inventory inventory, Component text, Color3 primary, Color3 secondary, LivingEntity centerEntity, CallbackInfo ci) {
        ProcessTransfur.getPlayerTransfurVariantSafe(EntityUtil.playerOrNull(centerEntity)).ifPresent(variant -> {
            if (variant.getChangedEntity() instanceof IDynamicColors dynamicColors) {
                IDynamicColors.DynamicColorScheme abilityWheelColorScheme = dynamicColors.getAbilityWheelColorScheme();
                if (abilityWheelColorScheme != null) {
                    IDynamicColors.DynamicColorScheme dynamicColorScheme = abilityWheelColorScheme.setForegroundToBright();

                    this.primaryColor = dynamicColorScheme.background();
                    this.secondaryColor = dynamicColorScheme.foreground();
                }
            }
        });
    }
}