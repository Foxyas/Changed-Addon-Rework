package net.foxyas.changedaddon.datagen;

import net.foxyas.changedaddon.ChangedAddonMod;
import net.foxyas.changedaddon.init.ChangedAddonAbilities;
import net.minecraft.data.PackOutput;
import net.minecraftforge.common.data.ExistingFileHelper;

public class AbilityModelProvider extends net.foxyas.changedaddon.datagen.customData.AbilityModelProvider {

    public AbilityModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, ChangedAddonMod.MODID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        basicAbility$(ChangedAddonAbilities.CRYSTAL_SHARD_BARRAGE.get(), "crystal_shard_barrage")
                .texture("layer0", ChangedAddonMod.resourceLocString("abilities/crystal_shard_barrage/crystal_shard"));

        basicAbility$(ChangedAddonAbilities.PYRO_ABILITY.get(), "pyro_ability")
                .texture("layer0", ChangedAddonMod.resourceLocString("abilities/pyro_ability/pyro_ability"));

        basicAbility$(ChangedAddonAbilities.TOGGLE_FIRE_ASPECT.get(), "toggle_fire_aspect")
                .texture("layer0", ChangedAddonMod.resourceLocString("abilities/toggle_fire_aspect/toggle_fire_aspect"));
    }
}
