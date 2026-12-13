package net.foxyas.changedaddon.init;

import net.foxyas.changedaddon.advancements.critereon.*;
import net.minecraftforge.fml.common.Mod;

import static net.minecraft.advancements.CriteriaTriggers.register;

@Mod.EventBusSubscriber
public class ChangedAddonCriteriaTriggers {

    public static final PatEntityTrigger PAT_ENTITY_TRIGGER = register(new PatEntityTrigger());
    public static final GrabEntityTrigger GRAB_ENTITY_TRIGGER = register(new GrabEntityTrigger());
    public static final LavaSwimmingTrigger LAVA_SWIMMING_TRIGGER = register(new LavaSwimmingTrigger());
    public static final SleepNextAPlushyTrigger SLEEP_NEXT_A_PLUSHY_TRIGGER = register(new SleepNextAPlushyTrigger());
    public static final UsedItemAmountTrigger USED_ITEM_AMOUNT_TRIGGER = register(new UsedItemAmountTrigger());
    public static final SimpleIDTrigger SIMPLE_ID_TRIGGER = register(new SimpleIDTrigger());
    public static final HoldingItemsTrigger HOLDING_ITEMS = register(new HoldingItemsTrigger());
    public static final UntransfurTrigger UNTRANSFUR = register(new UntransfurTrigger());
    public static final DynamicTransfurTrigger DYNAMIC_TRANSFUR_TRIGGER = register(new DynamicTransfurTrigger());
    public static final AlphaStateTrigger ALPHA_STATE_TRIGGER = register(new AlphaStateTrigger());
    public static final TouchLatexInsulatorTrigger TOUCH_LATEX_INSULATOR = register(new TouchLatexInsulatorTrigger());
}
