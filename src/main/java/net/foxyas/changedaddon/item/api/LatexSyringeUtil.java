package net.foxyas.changedaddon.item.api;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

public class LatexSyringeUtil {

    public static void addPurifiedTooltip(ItemStack itemStack, @Nullable Level pLevel, List<Component> builder, TooltipFlag pFlag) {
        if (itemStack.hasTag() && itemStack.getOrCreateTag().getBoolean("safe")) {
            Component comp = Component.translatable("tooltip.changed_addon.latex_syringe.purified").withStyle(Style.EMPTY.applyFormats(ChatFormatting.ITALIC, ChatFormatting.YELLOW));
            builder.add(comp);
        }
    }
}
