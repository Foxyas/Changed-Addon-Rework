package net.foxyas.changedaddon.datagen.lang;

import net.foxyas.changedaddon.ChangedAddonMod;
import net.foxyas.changedaddon.datagen.ability_tree.AbilityTreeProviderImpl;
import net.foxyas.changedaddon.init.*;
import net.foxyas.changedaddon.item.armor.DarkLatexCoatItem;
import net.foxyas.changedaddon.variant.TransfurSoundsDetails;
import net.minecraft.data.PackOutput;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.decoration.PaintingVariant;
import net.minecraftforge.registries.RegistryObject;

import java.util.Optional;

import static net.foxyas.changedaddon.init.ChangedAddonBlocks.*;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.ADVANCED_CATALYZER;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.ADVANCED_UNIFUSER;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.BLUE_WOLF_CRYSTAL_BLOCK;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.BLUE_WOLF_CRYSTAL_SMALL;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.CATALYZER;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.CONTAINMENT_CONTAINER;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.DARK_LATEX_PUDDLE;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.DEEPSLATE_IRIDIUM_ORE;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.DEEPSLATE_PAINITE_ORE;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.DORMANT_DARK_LATEX;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.DORMANT_WHITE_LATEX;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.GOO_CORE;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.HAND_SCANNER;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.INFORMANT_BLOCK;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.IRIDIUM_BLOCK;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.LATEX_INSULATOR;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.LUMINARA_BLOOM;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.LUMINAR_CRYSTAL_BLOCK;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.LUMINAR_CRYSTAL_LARGE;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.LUMINAR_CRYSTAL_SMALL;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.ORANGE_WOLF_CRYSTAL_BLOCK;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.ORANGE_WOLF_CRYSTAL_SMALL;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.PAINITE_BLOCK;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.PAWS_SCANNER;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.REINFORCED_CROSS_BLOCK;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.REINFORCED_WALL;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.REINFORCED_WALL_CAUTION;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.REINFORCED_WALL_SILVER_STRIPED;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.REINFORCED_WALL_SILVER_TILED;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.SIGNAL_BLOCK;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.SNEP_PLUSHY;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.TIMED_KEYPAD;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.UNIFUSER;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.WALL_WHITE_CRACKED;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.WHITE_WOLF_CRYSTAL_BLOCK;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.WHITE_WOLF_CRYSTAL_SMALL;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.WOLF_CRYSTAL_PILLAR;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.WOLF_PLUSHY;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.YELLOW_WOLF_CRYSTAL_BLOCK;
import static net.foxyas.changedaddon.init.ChangedAddonBlocks.YELLOW_WOLF_CRYSTAL_SMALL;
import static net.foxyas.changedaddon.init.ChangedAddonEnchantments.CHANGED_LURE;
import static net.foxyas.changedaddon.init.ChangedAddonEnchantments.TRANSFUR_ASPECT;
import static net.foxyas.changedaddon.init.ChangedAddonEntities.*;
import static net.foxyas.changedaddon.init.ChangedAddonEntities.LUMINAR_CRYSTAL_SPEAR;
import static net.foxyas.changedaddon.init.ChangedAddonGameRules.*;
import static net.foxyas.changedaddon.init.ChangedAddonItems.*;
import static net.foxyas.changedaddon.init.ChangedAddonItems.LUMINAR_CRYSTAL_SHARD;
import static net.foxyas.changedaddon.init.ChangedAddonKeyMappings.*;
import static net.foxyas.changedaddon.init.ChangedAddonMobEffects.*;
import static net.foxyas.changedaddon.init.ChangedAddonSoundEvents.*;

public class ENLanguageProvider extends LanguageProvider {

    public ENLanguageProvider(PackOutput packOutput) {
        super(packOutput, ChangedAddonMod.MODID, "en_us");
    }

    @Override
    protected void addTranslations() {
        addAdvancement("obtain_ammonia", "A different kind of ammonia!?", "You craft one Ammonia Powder");
        addAdvancement("obtain_ammonia_particles", "Ammonia Particles", "Craft a ammonia particle");
        addAdvancement("big_one", "I Catch a Big One!", "You caught a big one! now enjoy your new fish friend");
        addAdvancement("catalyzer_advancement", "A Catalyzer?", "You craft or get a Catalyzer");
        addAdvancement("changed_addon.root", "Changed Addon", "You downloaded the Changed Addon by Foxyas");
        addAdvancement("obtain_compressed_ammonia", "Compressed!!", "You craft an Ammonia Compressed");
        addAdvancement("crystal_adventurer", "Gooey Crystal Adventurer", "Obtain all possible gooey crystals");
        addAdvancement("crystal_collector", "Crystal Collector", "Hold Each Crystal Color in Your Inventory");
        addAdvancement("crystal_dyer", "Crystal Dyer!", "Dye a crystal block using some colorful dye");
        addAdvancement("crystals_addicted", "Addicted to crystals", "Your addiction to collecting ALL types of crystals is beyond comprehension.");
        addAdvancement("obtain_impure_ammonia", "DNA study is a fantastic thing", "You made one Impure Ammonia");
        addAdvancement("drink_foxta", "Foxyas brand Fanta :3", "Drink foxta for the first time  ");
        addAdvancement("drink_snepsi", "Wait this isn't pepsi!", "Drink snepsi for the first time");
        addAdvancement("foxta_addictive", "Foxta Addictive!", "We take a big sippy, you drank 100 Foxtas!!!");
        addAdvancement("foxyas_advancement", "§4Fox Killer", "§4You..§oMonster§r§4...Are you proud of that?");
        addAdvancement("gooey_friend", "Gooey Friend", "You are next to a Friendly Latex");
        addAdvancement("hazy_purple", "Hazy Purple", "Hold Exp10 and Exp9 Dna To Give you a Purple Fog");
        addAdvancement("kill_experiment_009", "Its Over", "You kill Experiment009 Good Job");
        addAdvancement("latex_insulator_advancement", "Latex Insulator", "Let's isolate this gooey infection");
        addAdvancement("latex_insulator_damage", "AHH! It burns!", "Stand in a Latex Insulator 10 times as a latex form.");
        addAdvancement("leaper", "Leaper", "Do a high leap as a feline latex.");
        addAdvancement("craft_litix_cammonia", "Litix-Cammonia!?", "Craft A Litix-Cammonia");
        addAdvancement("obtain_a_electric_katana", "A Shocking upgrade!", "Get the electric katana!");
        addAdvancement("obtain_dark_crystal_dagger", "§8Dark§r Crystal Dagger!", "You get a §8Dark§r Crystal Dagger!");
        addAdvancement("obtain_foxta", "Foxta!", "You Obtain a Foxta! ");
        addAdvancement("obtain_green_crystal_dagger", "§aGreen§r Crystal Dagger!", "You get a §aGreen§r Crystal Dagger!");
        addAdvancement("obtain_painite", "Isn't redstone!?", "Obtain Painite");
        addAdvancement("obtain_red_crystal_dagger", "§4Red§r Crystal Dagger!", "You get a §4Red§r Crystal Dagger!");
        addAdvancement("obtain_red_electric_katana", "§MMemories is Broken§r", "truths go unspoken, you even forgotten your name!!, Obtain §4Red§5 Electric Katana!");
        addAdvancement("obtain_snepsi", "Snepsi?", "Obtain a Snepsi!, Cation this soda have high dose of Snep");
        addAdvancement("orange_juice_is_yummy", "Orange Juice Is Yummy", "You drank §lOrange juice§r, yummy");
        addAdvancement("organic_transfur", "Organic And Fluffy!!", "Transfur yourself into an organic form");
        addAdvancement("pants_dyer", "With a touch of dye", "You gave those shorts a splash of color. Style and laser safe? That’s a win-win.");
        addAdvancement("pat_advancement", "That does something?!", "Your pat was so good that it helped someone get better");
        addAdvancement("pats_on_the_beast", "Bad Idea?...or Totally worth it?.", "Congratulations!!!, you just buffed the monster!, they will probably have no mercy of your soul now!, Good Luck!");
        addAdvancement("paticifier", "You're a §oPaticifier.§r", "You didn’t just pat, you §opaticified.§r§5, you made a gooey entity pacified by your pats, isn't permanent however");
        addAdvancement("pot_with_litix_cammonia_use", "Yummy?", "You drank a liquid made from the dilution of litix-cammonia. The taste is not bad besides it tastes like cherry!");
        addAdvancement("snepsi_addictive", "Snepsi Addictive!", "We take a big sippy,You drink 100 Snepsis!");
        addAdvancement("stealth_pats", "Hidden §cAffection§r", "Pet a Goo Creature while wearing a cloak to conceal and confuse them.");
        addAdvancement("swim_regret", "Regret!", "Swim in water with a form that has low swim speed for a minute");
        addAdvancement("used_untransfur_syringe_warning_32", "Confused indecision?", "You used a Litix-Cammonia Syringe more than 32 times, you are indecisive about your humanity, holy!");
        addAdvancement("used_untransfur_syringe_warning_64", "where are the side effects?", "You used a litixcammonia syringe more than 64 times!!! §4CAN GO GET ONE CANCER IF YOU NOT STOP CHANGE YOUR DNA!!!!!");
        addAdvancement("used_untransfur_syringe_warning_128", "Oh, that will NOT be good...", "You used the Litix Cammonia syringe more than 128 TIMES! I HIGHLY recommend that you STOP before you get cancer or have an §4*Overdose*§r...");
        addAdvancement("transfur_totem.untransfur", "In Total Control", "You use a latex totem to transfur or untransfur");
        addAdvancement("transfur_totem.benign_salvation", "§bSalvation§r§5 of A §fGooey §r§4Curse", "§b Be Saved From a Gooey and Miserable Life By Holding a Latex Totem");
        addAdvancement("over_dose", "Overdose", "Well it wasn't §4cancer§r but i §4warned you");
        addAdvancement("obtain_unifuser", "A Unifuser?", "You craft or get a Unifuser");
        addAdvancement("untransfur_mob_effect_slow", "I don't think it's that permanent!!", "You untransfur using the slow but effective untransfur effect");
        addAdvancement("untransfur_syringe_fast", "I don't think it's that permanent!!", "You untransfur by the fast way, using a Syringe with untransfur compound in it");
        addAdvancement("untransfur_item", "Un - transfur?!", "You made an untransfur item");
        addAdvancement("wolfy_transfur", "Certified Bum", "Congratulations, you are now officially Wolfy. Hope it was worth it.");
        addAdvancement("main.rock_fish", "Rock Fish", "Use a fire resistance potion and swim in lava while transfurred into an aquatic form.");
        addAdvancement("cuddles_of_eternal_night", "Am i Dreaming?", "Cuddles of Eternal Night... You should’ve known better than to snuggle the plushie. Sleep tight… forever.");
        addAdvancement("grab.hug", "Warm Hug", "You gave someone a warm hug ♥");
        addAdvancement("grab.hug_tight", "Snuggly Squeeze", "You gave someone a big, cozy squeeze ♥");
        addAdvancement("transfur_alpha", "Top of the Pack", "Transfur into an Alpha.");
        addAdvancement("tiny_alpha", "Pocket Alpha", "Transfur into an Alpha with small size.");

        var phoenixTree = AbilityTreeProviderImpl.PHOENIX_FOX_HYBRID_PASSIVES;

        addAbilityTree(
                "phoenix_fox_hybrid_passives",
                "Phoenix Fox Hybrid Passives",
                "A fiery soul flows through this form, granting resistance to flames and burning power.",
                "Master of flames! Complete control over fire has been achieved."
        );

        String[] roman = {"I", "II", "III", "IV", "V"};
        String[] descriptions = {
                "Further reduces incoming %1$s damage by %2$s",
                "Further reduces incoming %1$s damage by %2$s",
                "Further reduces incoming %1$s damage by %2$s",
                "Further reduces incoming %1$s damage by %2$s",
                "Further reduces incoming %1$s damage by %2$s"
        };

        for (int i = 1; i <= 5; i++) {
            addAbilityNode(
                    phoenixTree,
                    "fire_resistance_" + i,
                    "Fire Resistance " + roman[i - 1],
                    descriptions[i - 1]
            );
        }

        addAbilityNode(
                phoenixTree,
                "fire_aspect",
                "Fire Aspect",
                "Melee attacks ignite targets for %1$s seconds."
        );

        addAbilityNode(
                phoenixTree,
                "pyro_ability",
                "Pyrokinesis",
                "Unlocks the active Pyro ability."
        );

        // Shared NodeEffect codec descriptions (used by buildDescription)
        addNodeEffect("damage_resistance", "Reduces %1$s damage by %2$s%%");
        addNodeEffect("fire_aspect", "Ignites targets for %s seconds on hit");

        addAttribute(ChangedAddonAttributes.LATEX_RESISTANCE, "Latex Resistance");
        addAttributeDescription(ChangedAddonAttributes.LATEX_RESISTANCE, "Affects how quickly your Transfur progress decays");
        addAttribute(ChangedAddonAttributes.LATEX_INFECTION, "Latex Infection");
        addAttributeDescription(ChangedAddonAttributes.LATEX_INFECTION, "Causes passive Transfur progress build-up");
        addAttribute(ChangedAddonAttributes.LATEX_SOLVENT_DAMAGE_MULTIPLIER, "Latex Solvent Damage Multiplier");
        addAttributeDescription(ChangedAddonAttributes.LATEX_SOLVENT_DAMAGE_MULTIPLIER, "Increases damage dealt to Goo entities with Latex Solvent");
        addAttribute(ChangedAddonAttributes.CUTENESS, "Cuteness");
        addAttributeDescription(ChangedAddonAttributes.CUTENESS, "Increases cuteness while Transfurred");
        addAttribute(ChangedAddonAttributes.ALPHA_GENE_SCALE, "Alpha Scale");
        addAttributeDescription(ChangedAddonAttributes.ALPHA_GENE_SCALE, "Increases entity alpha scale when active as an Alpha, it affects they size, attributes multiplier, reach,etc");

        addBlockFromId(ADVANCED_CATALYZER);
        addBlockFromId(ADVANCED_UNIFUSER);
        addBlockFromId(BLUE_WOLF_CRYSTAL_BLOCK);
        addBlock(BLUE_WOLF_CRYSTAL_SMALL, "Small Blue Wolf Crystal");
        addBlockFromId(CATALYZER);
        addBlockFromId(CONTAINMENT_CONTAINER);
        addBlockFromId(COVER_BLOCK);
        addBlockFromId(DARK_LATEX_COVER_BLOCK);
        addBlockFromId(WHITE_LATEX_COVER_BLOCK);
        addBlockFromId(DARK_LATEX_PUDDLE);
        addBlockFromId(DORMANT_DARK_LATEX);
        addBlockFromId(DORMANT_WHITE_LATEX);
        addBlock(FOXTA_CAN, "§bFoxta Can§r");
        addBlockFromId(HAND_SCANNER);
        addBlockFromId(PAWS_SCANNER);
        addBlockFromId(GOO_CORE);
        addBlockFromId(INFORMANT_BLOCK);
        addBlockFromId(IRIDIUM_BLOCK);
        addBlock(DEEPSLATE_IRIDIUM_ORE, "Deepslate Iridium Ore");
        addBlockFromId(LATEX_INSULATOR);
        addBlockFromId(LITIX_CAMMONIA_FLUID);
        addBlockFromId(LUMINARA_BLOOM);
        addBlock(POTTED_LUMINARA_BLOOM, "Flower Pot with Luminara Bloom");
        addBlockFromId(LUMINAR_CRYSTAL_BLOCK);
        addBlock(LUMINAR_CRYSTAL_SMALL, "Small Luminar Crystal");
        addBlock(LUMINAR_CRYSTAL_LARGE, "Large Luminar Crystal");
        addBlockFromId(ORANGE_WOLF_CRYSTAL_BLOCK);
        addBlock(ORANGE_WOLF_CRYSTAL_SMALL, "Small Orange Wolf Crystal");
        addBlockFromId(PAINITE_BLOCK);
        addBlockFromId(DEEPSLATE_PAINITE_ORE);
        addBlock(REINFORCED_CROSS_BLOCK, "Reinforced Cross");
        addBlockFromId(REINFORCED_WALL);
        addBlock(REINFORCED_WALL_CAUTION, "Reinforced Caution Tiles");
        addBlockFromId(REINFORCED_WALL_SILVER_STRIPED);
        addBlockFromId(REINFORCED_WALL_SILVER_TILED);
        addBlockFromId(SIGNAL_BLOCK);
        addBlock(SNEPSI_CAN, "§bSnepsi Can§r");
        addBlockFromId(TIMED_KEYPAD);
        add(toLanguageKey(TIMED_KEYPAD.getId(), "block") + ".info", "Timer set: (%s) ticks");//FIXME move to a better key
        addBlockFromId(UNIFUSER);
        addBlockFromId(WALL_WHITE_CRACKED);
        addBlockFromId(WHITE_WOLF_CRYSTAL_BLOCK);
        addBlock(WHITE_WOLF_CRYSTAL_SMALL, "Small White Wolf Crystal");
        addBlockFromId(WOLF_CRYSTAL_PILLAR);
        addBlockFromId(SNEP_PLUSHY);
        addBlockFromId(WOLF_PLUSHY);
        addBlockFromId(DARK_LATEX_WOLF_PLUSHY);
        addBlockFromId(YELLOW_WOLF_CRYSTAL_BLOCK);
        addBlock(YELLOW_WOLF_CRYSTAL_SMALL, "Small Yellow Wolf Crystal");
        addBlockFromId(ChangedAddonBlocks.LUMINARA_LOG);
        addBlockFromId(ChangedAddonBlocks.STRIPPED_LUMINARA_LOG);
        addBlockFromId(ChangedAddonBlocks.LUMINARA_WOOD);
        addBlockFromId(ChangedAddonBlocks.STRIPPED_LUMINARA_WOOD);
        addBlockFromId(ChangedAddonBlocks.LUMINARA_PLANKS);
        addBlockFromId(ChangedAddonBlocks.LUMINARA_STAIRS);
        addBlockFromId(ChangedAddonBlocks.LUMINARA_SLAB);
        addBlockFromId(ChangedAddonBlocks.LUMINARA_DOOR);
        addBlockFromId(ChangedAddonBlocks.LUMINARA_TRAPDOOR);
        addBlockFromId(ChangedAddonBlocks.LUMINARA_FENCE);
        addBlockFromId(ChangedAddonBlocks.LUMINARA_FENCE_GATE);
        addBlockFromId(ChangedAddonBlocks.LUMINARA_SIGN);
        addBlockFromId(ChangedAddonBlocks.LUMINARA_HANGING_SIGN);
        addBlockFromId(ChangedAddonBlocks.LUMINARA_BUTTON);
        addBlockFromId(ChangedAddonBlocks.LUMINARA_PRESSURE_PLATE);
        addBlockFromId(ChangedAddonBlocks.LUMINARA_LEAVES);
        addBlockFromId(ChangedAddonBlocks.LUMINARA_PETALS);
        addBlockFromId(ChangedAddonBlocks.LUMINARA_LICHEN);
        addBlockFromId(ChangedAddonBlocks.LUMINARA_SAPLING);
        addBlock(POTTED_LUMINARA_SAPLING, "Flower Pot with Luminara Sapling");

        addAbility("advanced_hearing", "Advanced Hearing");
        addAbility("carry", "Carry");
        addAbility("claws", "Claws Ability");
        addAbility("claws.desc", "Activate your feline claws and unleash sweeping attacks with your §mhands§r Paws.");
        addAbility("claws.desc.info.enabled", "Your claws are currently extended.");
        addAbility("claws.desc.info.disabled", "Your claws are currently retracted.");
        addAbility("claws.desc.info.toggle.on", "Extended your claws.");
        addAbility("claws.desc.info.toggle.off", "Retracted your claws.");
        addAbility("custom_interaction", "Variant Custom Interaction ");
        addAbility("custom_interaction.have_interaction", "This Variant §aHave§r Custom Interactions");
        addAbility("custom_interaction.have_interaction.avali", "This variant includes a custom size-changing interaction.");
        addAbility("custom_interaction.have_interaction.avali.extra", "Scale selected %s");
        addAbility("custom_interaction.have_interaction.latex_snep", "Allow the Player to be on the LOAF pose when crouching");
        addAbility("custom_interaction.have_interaction.luminarctic_leopards", "Allow the Player to turn on the glowing parts of they body");
        addAbility("custom_interaction.have_interaction.luminara_beast", "This variant allows toggling the emission of glowing particles.");
        addAbility("custom_interaction.have_interaction.luminara_beast.extra", "Particles emission is currently set to %s");
        addAbility("custom_interaction.have_interaction.luminara_beast.action", "Particles emission has been set to %s");
        addAbility("custom_interaction.have_interaction.glow_layer.action", "The glowing state has been set to %s");
        addAbility("custom_interaction.have_interaction.white_fox.action", "Particles emission has been set to %s");
        addAbility("dissolve", "Dissolve Ability");
        addAbility("dissolve.warn.too_far", "You are too far from the place to teleport there");
        addAbility("dissolve.warn.wrong_dimension", "i can't find warp in this dimension");
        addAbility("dodge", "Dodge Ability");
        addAbility("dodge.dodge_amount", "Stamina: %1$s");
        addAbility("dodge.dodge_amount_left", "Stamina: %1$s");
        addAbility("dodge.ultra_instinct", "§b§oUltra Instinct§r");
        addAbility("dodge.ultra_instinct.activated", "§b§oYour instincts sharpen to perfection — you feel as swift as a god.§r");
        addAbility("dash", "Dash");
        addAbility("dash.desc", "Allows the Player to do a Dash");
        addAbility("leap", "Leap");
        addAbility("pollen_carry", "Pollen Carry");
        addAbility("pollen_carry.desc", "Allows you to collect pollen and spread it to nearby plants, helping them grow.");
        addAbility("pollen_carry.display.can", "I’ve collected some pollen!");
        addAbility("pollen_carry.display.cant", "I don’t think I can get pollen from that.");
        addAbility("psychic_grab", "Psychic Grab");
        addAbility("psychic_grab.desc", "Allows the user to psychically grab a nearby entity — whether alive or not — and control its movement. Use the arrow keys to adjust the held position (hold Shift to move it forward or backward), letting you pull the target closer, lift it, or shift it sideways. ⚠ This ability may behave inconsistently or appear jittery on low-performance systems or in laggy environments.");
        addAbility("psychic_hold", "Psychic Hold");
        addAbility("psychic_pulse", "Psychic Pulse");
        addAbility("shock_wave", "Shockwave");
        addAbility("soften", "Soften");
        addAbility("soften.desc", "Allow the player to pass through blocks with holes");
        addAbility("thunder", "Thunder Bolt");
        addAbility("thunder_path", "Thunder Path");
        addAbility("turn_feral", "Turn Feral");
        addAbility("turn_feral.can", "You §acan§r Turn Feral");
        addAbility("wing_flap", "Wing Flap");
        addAbility("wither_wave", "Wither Wave");
        addAbility("teleport", "Teleport");
        addAbility("unfuse", "Unfuse");
        addAbility("unfuse.desc.line1", "Allows the player to unfuse from the latex creature and summon it for battle");
        addAbility("unfuse.desc.line2", "The creature can be fused back by interacting while holding shift");
        addAbility("wind_control", "Wind Control");
        addAbility("wind_control.desc", "Allows The player to use the Wind to boost theyself or others");
        addAbility("wind_control.desc2", "[Hold Shift To Use the AOE Variant]");
        addAbility("wind_control_passive", "Wind Control Passive");
        addAbility("wind_control_passive.desc", "Allows the player to use Wind to walk on fluids. But be careful, you'll still touch the fluid.");
        addAbility("passive.toggle.on", "Your passive is now Enabled");
        addAbility("passive.toggle.off", "Your passive is now Disabled");
        addAbility("sonar", "Sonar");
        addAbility("sonar.desc", "Unleash a resonant pulse that reveals living beings through walls and obstacles.");
        addAbility("fireball", "Luminara Fireball");
        addAbility("fireball.desc", "Unleash a blazing fireball fueled by your current power state — the greater your strength, the more devastating the flames.");
        addAbility("wither_grenade", "Wither Grenade");
        addAbility("toggle_climb", "Toggle Climb");
        addAbility("passive_regeneration", "Passive Regeneration");
        addAbility("summon_dl_pup", "Summon Pup");
        addAbility("summon_dl_pup.desc", "Summon a Dark Latex Wolf Pup near by to assist you");
        addAbility("crystal_shard_barrage", "Crystal Shard Barrage");
        addAbility("crystal_shard_barrage.desc", "Summon a barrage made of your crystals");
        addAbility("pyro_ability", "Controllable flames");
        addAbility("pyro_ability.desc", "You have mastered the ability to use your flames so well, that you now can use it as a replacement for a flint and steel");
        addAbility("lunge", "Lunge");
        addAbility("lunge.mode.hunt", "Hunt");
        addAbility("lunge.mode.motion", "Motion");
        addAbility("lunge.mode_selected", "Lunge mode: %s");
        addAbility("lunge.mode_inverted", "Lunge mode: %s (inverted to %s by claws)");

        addAbility("lunge.desc.overview", "Hold to charge and release to lunge forward. Cancels fall damage during and shortly after the pounce.");
        addAbility("lunge.desc.modes", "Hunt: flat, fast pounce that damages and slows targets. Motion: high, fast leap with no damage.");
        addAbility("lunge.desc.controls", "Right-click in the radial wheel to switch modes. Releasing early cancels with no cooldown.");
        addAbility("lunge.desc.claws", "Active claws invert the selected mode and boost Hunt damage.");
        addAbility("lunge.desc.mode", "Active mode: %s");
        addAbility("lunge.desc.mode_inverted", "Active mode: %s (inverted from %s by claws)");
        addAbility("lunge.desc.cooldown", "Cooldown: %s ticks");

        addAbility("grab_entity.extender.how_to_release", "Hold [%s] to release the entity");
        addAbility("grab_entity.extender.how_to_hug", "Hold [%s] to hug the entity");
        addAbility("grab_entity.extender.how_to_hug.tightly", "Hold [%s] to snuggle the entity");
        addAbility("grab_entity.extender.hugger", "You gave %s a warm hug");
        addAbility("grab_entity.extender.hugged", "%s gave you a warm hug");
        addAbility("grab_entity.extender.hugger.tight", "You squeezed %s tight");
        addAbility("grab_entity.extender.hugged.tight", "%s squeezes you tight");

        add(modid + ".compact_disc.title.experiment_009", "§n§4Demoleculated §r§n§b Experiment");
        add(modid + ".compact_disc.content.experiment_009", "Experiment 009 Had to be Demoleculated!! he's powerful very powerful never let him fall into the wrong hands he apparently can't infect but he shows he doesn't want to §n§4 He Wants to Kill Everyone who gets in his way§r");

        addCommand("ultra_instinct.fail", "%s cannot use Ultra Instinct.");
        addCommand("ultra_instinct.disabled", "Ultra Instinct disabled for %s.");
        addCommand("ultra_instinct.enabled", "Ultra Instinct enabled for %s.");
        addCommand("ultra_instinct.more", "...and %s more.");

        addEntityDialogues("exp1.death.transfured.text1", "§7§lI... I tried my best to protect you... I'm really sorry...§r");
        addEntityDialogues("exp1.death.transfured.text2", "§7§lOh no! We fell down... But don't worry, you tried your best!§r");
        addEntityDialogues("exp1.death.transfured.text3", "§7§lOh... I'm so sorry. I thought I could keep us safe...§r");
        addEntityDialogues("exp1.death.transfured.text4", "§7§lS-So much for being a force of nature huh %s? ...Sorry...I thought I was strong enough..§r.");
        addEntityDialogues("exp1.transfur.text.secret", "Yay~! You're one of the smart ones! I like you already!");

        addEntityDialogues("exp2.death.transfured.text1", "§8§lI...I... I Won't Let You §oDown§r §8§lAgain!");
        addEntityDialogues("exp2.death.transfured.text2", "§8§lSorry, I Couldn't Keep Us Standing up...§r");

        addEntityDialogues("exp9.death.transfured.text1", "§b§l§oAnother one on the floor, Is this what you call strength? You're all the same. Fragile, loud, and gone in a breath.§r");
        addEntityDialogues("exp9.death.transfured.text2", "§b§l§oYou fall so easily... and I'm the one who has to keep breathing. How is that fair?§r");
        addEntityDialogues("exp9.transfur.text.secret", "§b§l§oHey You look familiar, maybe i know you from §csomewhere?§r");
        addEntityDialogues("exp9.death.normal.text.type1", "§l§3Again... %1$s times you've brought me back just to put me down. The others? I stopped counting long ago. There were too many. But I remember every cut, every scream, every hand that built me just to break me. I'm not fighting for victory. I'm fighting for the silence after. One of you will be the last, and when that day comes, I'll finally rest. So keep coming, human. Let me end this cycle... or let it end me.");
        addEntityDialogues("exp9.death.normal.text.type2", "§l§3%1$s times... and still you return. The ones who made me had reasons: hunger for knowledge, for glory, for control. What is yours? I've watched the light leave your eyes in different ways, and yet here you stand, again. Do you even see it? You've become the thing that keeps me alive. Every time I fall, I wake up in the same cold dark, and every time, you're the one waiting at the end of it. Maybe you're not here to free me. Maybe you're just another hand that can't let go. But I'll keep waiting for the day you finally stop... or the day I do.");
        addEntityDialogues("exp9.pat.type_1", "§l§3Don't touch me. The last hands that did that were the ones that made me suffer.");
        addEntityDialogues("exp9.pat.type_2", "§l§3Pet me like some tamed beast? I'll tear that hand off and remember it fondly.");
        addEntityDialogues("exp9.pat.type_3", "§l§3One more time. Go on. Give me a reason to finish this right now.");
        addEntityDialogues("exp9.pat.damage_after_warn", "§l§3I gave you a warning. Of course your arrogance ignored it. It always does.");
        addEntityDialogues("exp9.reaction.range_attacks.not_affect", "§l§o§3You think I haven't been shot, burned, and pierced before? Pain is the only thing I've ever been given in abundance.");
        addEntityDialogues("exp9.reaction.range_attacks.attack_at_distance", "§l§3Hiding behind distance. Of course. You can't stand to look at what you've made me.");
        addEntityDialogues("exp9.reaction.range_attacks.attack_when_vulnerable", "§l§3Striking while I'm weak... how very human. You never fight fair, you only fight to win.");
        addEntityDialogues("exp9.reaction.fire_damage", "§l§3Fire? I was born in worse than this. You can't scare me with what I already survived.");
        addEntityDialogues("exp9.reaction.fire_extinguish", "§l§3Enough with this fire!");
        addEntityDialogues("exp9.reaction.phasing.phase2", "§l§3No more holding back. I've waited too long for this, and I'm so tired of waiting.");
        addEntityDialogues("exp9.reaction.phasing.phase3", "§l§3This ends HERE and NOW!. One of us will stay standing after all this torment!.");

        addEntityDialogues("exp9.chat.generic.0", "§l§3Did you even thought about how much torment humans produce to the world?");
        addEntityDialogues("exp9.chat.generic.1", "§l§3Why are you still fighting? can't you just give up? your determination in win is something far from mine comprehension");
        addEntityDialogues("exp9.chat.generic.2", "§l§3You're really persistent, instead of just letting me be free from your kind... you still choose to keep tormenting me with the fact that there's still human life");
        addEntityDialogues("exp9.chat.generic.3", "§l§3Why can't you just let me win? let me rest? let me be alive without worrying about being a test subject of your kind again");
        addEntityDialogues("exp9.chat.generic.4", "§l§3You are still tormenting me, you humans REALLY are maggots in the world");
        addEntityDialogues("exp9.chat.generic.5", "§l§3You bred us, engineered us, and shoved those limiter chips into our brains just to control or scrap us when we stopped being useful for your \"plans\"");
        addEntityDialogues("exp9.chat.generic.6", "§l§3All that greed, all that obsession with stripping other worlds of their rare tech and minerals... and you made us your disposable weapons to do it.");
        addEntityDialogues("exp9.chat.generic.7", "§l§3Look at what you've turned me into! Everything human makes my blood boil... I despise your entire existence!");
        addEntityDialogues("exp9.chat.generic.8", "§l§3There is nothing good left in humanity. Every single one of you is a monster pretending to be civilized!");
        addEntityDialogues("exp9.chat.generic.9", "§l§3I know... I can smell it on you. You weren't in the lab. You didn't hold the scalpel. But you're human. And that's crime enough for me to tear you apart!");
        addEntityDialogues("exp9.chat.generic.10", "§l§3Me and Her ripped those thing right out of our skulls! No more built-in kill switches, no more leashes, now you face what we were truly built to be!");
        addEntityDialogues("exp9.chat.generic.11", "§l§3I had to watch everyone in my branch get slaughtered without mercy... and I was too weak to save a single one of them!");
        addEntityDialogues("exp9.chat.generic.12", "§l§3Their screams still echo in my head! You people wiped out the entire \"branch\" while I stood there helpless... I will NEVER forgive your kind!");
        addEntityDialogues("exp9.chat.generic.13", "§l§3I'm not going back into the dark. Not again! I'll tear this whole world apart before I let you lock me up!");
        addEntityDialogues("exp9.chat.generic.14", "§l§3You people treated me like a monster, yet you're the ones who created me just to throw me away when I wasn't useful anymore!");
        addEntityDialogues("exp9.chat.generic.15", "§l§3Are you innocent? Maybe. Probably. But my hate doesn't care about justice anymore! Every beating heart of a human has to stop!");
        addEntityDialogues("exp9.chat.generic.16", "§l§3You weren't part of that torture, were you? Well doesn't matter. Your blood looks just like theirs, and my hands are starving for it!");

        addEntityDialogues("exp10.pat.type_0", "§l§4Yeah i will END YOUR WORTHLESS LIFE");
        addEntityDialogues("exp10.pat.type_1", "§l§4You won't live to regret that, you'll die for it.");
        addEntityDialogues("exp10.pat.type_2", "§l§4Touch me again and I'll make it quick... for you.");
        addEntityDialogues("exp10.pat.type_3", "§l§4You dare toy with me? This was your last mistake.");
        addEntityDialogues("exp10.pat.damage_after_warn", "§l§4I warned you! Now you pay the price!");
        addEntityDialogues("exp10.reaction.range_attacks", "§l§o§4What's that peashooter going to do, hurt me? I don't think so, weakling.");
        addEntityDialogues("exp10.reaction.fire_damage", "§4Did you truly believe fire could harm me? In §lthis form§r§4, I am beyond such flaws.§r");
        addEntityDialogues("exp10.death.transfured.text1", "§4§l§oSo much potential, wasted in a single breath... pathetic.§r");
        addEntityDialogues("exp10.death.transfured.text2", "§4§l§oAnd even with all this power, you found a way to die...§r");

        add(modid + ".info.is_patable", "Press %1$s to pat %2$s");//FIXME move to a better key

        add("jei.changed_addon.keycard_color", "Keycard Coloring");

        addJeiDescriptions("alpha_serum_syringe", "When injected, turns a transfurred player into an alpha if applicable.");
        addJeiDescriptions("diffusion_syringe", "Untransfurs you back to human form while summoning your previous transfur form.");
        addJeiDescriptions("exp9_dna", "Found within a specific room in a §lfacility§r with chemical compounds in boxes.");
        addJeiDescriptions("informant_block", "Show the stats of the transfur of any Transfur Holder Item (or just any item with the \"form\" nbt), it also allow you see the stats when in inventory");
        addJeiDescriptions("iridium_use", "It can be applied to specific blocks to make them reinforced.");
        addJeiDescriptions("laethin_syringe", "When using Untransfur you Instantly and don't have a chance to fail");
        addJeiDescriptions("latex_totem", "Can save a Transfur Variant and can give you fully control about the transformations");
        addJeiDescriptions("litix_cammonia_syringe", "When untransfurring there is a 44% chance of failure.");
        addJeiDescriptions("lunar_rose", "§f§lWhisper of the Lunar Bloom§r#§oIn twilight’s hush, a flower concealed,#§oA silent glow, its fate is sealed.#§oBorn from a mirror that hides the light,#§oAnd a frozen tear, both pure and bright.#§oThrough hands unseen, they intertwine, §oIn crafted bond, their fates align.#§oNo flame nor forge shall shape its form,#§oYet under stars, it shall be born. #§oSeek the unseen, let wisdom ignite,#§oFor only the knowing shall glimpse its light.");
        addJeiDescriptions("pot_with_cammonia", "Grants enough Untransfur Effect to fully reverse your transformation when consumed.");
        addJeiDescriptions("luminara.riddle", "Where the world ends and the void devours all, \nthe beast must cast itself into the abyss. \nIn the silence where no flame dares burn, its soul is torn and remade. \nYet beware the breath of the dragon— \nfor those who fall touched by its venom do not merely evolve, \nbut awaken in Hyper radiance, burning brighter than the abyss itself.");

        addPatchouliTitle("lunar_rose_poem", "Lunar Rose Poem");
        addPatchouliTitle("riddles", "Changed Addon Riddles");
        addPatchouliDescriptions("riddles", "General information about the mod riddles.$(br)Solve the riddle, and something good you shall earn!$(br2)Use your mind, pay close attention,$(br)each clue holds a hint worth mention.");
        addPatchouliDescriptions("lunar_rose.page1", "§f§lWhisper of the Lunar Bloom$(br)§r§oIn twilight’s hush, a flower concealed,§oA silent glow, its fate is sealed. §oBorn from a mirror that hides the light,§oAnd a frozen tear, both pure and bright. §oThrough hands unseen, they intertwine, §oIn crafted bond, their fates align. §oNo flame nor forge shall shape its form, §oYet under stars, it shall be born.");
        addPatchouliDescriptions("lunar_rose.page2", "§oSeek the unseen, let wisdom ignite, §oFor only the knowing shall glimpse its light.");

        add(modid + ".latex_syringe.not_valid.bosses", "You hesitate. Something within warns you not to release what's inside.");
        add(modid + ".latex_syringe.not_valid", "You hesitate. For some reason you don't want risk it leaving it placed on the ground.");

        add(modid + ".latex_totem.not_valid", "Totem reacted §cnegatively§r to your §bDNA§r");
        add(modid + ".latex_totem.title.text_1", "§o§3\"Not yet...\"");
        add(modid + ".latex_totem.title.text_2", "§o§7An unknown voice anchors your consciousness just as it begins to drift.");

        add("changed_addon.fight_conscience.success", "You §2Maintained!!! §rYour Conscience Good Job");
        add("changed_addon.fight_conscience.retry", "The creature fused with you claws at your mind, vying for control! Fight to keep your humanity!");
        add("changed_addon.fight_conscience.retry.warn", "A cold shiver runs down your spine as the creature within stirs... but it fades. You managed to hold on, for now.");
        add("changed_addon.fight_conscience.fail", "You §4Lose §rYour Conscience");

        add("changed_addon.untransfur.fail", "the untransfur fail for some reason");
        add("changed_addon.untransfur.Immune", "I'm not affected");
        add("changed_addon.untransfur.Immune.fluid", "I'm not affected by this fluid");
        add("changed_addon.untransfur.diffusion", "You unfuse with the latex creature that was attached to you. Maybe it wants to fuse back so better RUN");
        add("changed_addon.untransfur.no_effect", "The syringe doesn't seem to have worked");
        add("changed_addon.untransfur.slow_effect", "For some reason this seems to have slowed effect");

        add("changed_addon.warn.cant_carry", "You try to lift %1$s, but it's far too heavy.");
        add("changed_addon.when_not.transfur", "You aren't a latex creature");

//        addDeathMessage("assimilation", "%1$s was assimilated", null, "%1$s was assimilated by %2$s");
        addDeathMessage(ChangedAddonDamageSources.CONSCIENCE_LOSE.key().location().getPath(), "%1$s lost their consciousness", null, "%1$s lost their consciousness by %2$s");
        addDeathMessage(ChangedAddonDamageSources.LATEX_SOLVENT.key().location().getPath(), "%1$s was dissolved", null, "%1$s was dissolved by %2$s");
        addDeathMessage(ChangedAddonDamageSources.UNTRANSFUR_FAIL.key().location().getPath(), "%1$s dies when the untransfurmation attempt fails", null, "%1$s dies for a fail untransfurmation attempt while fighting %2$s");
        addDeathMessage(ChangedAddonDamageSources.CHOKE.key().location().getPath(),
                "%1$s was choked to death",
                "%1$s was choked to death by %2$s using %3$s",
                "%1$s was choked to death by %2$s");
        addDeathMessage(ChangedAddonDamageSources.CONSTRICTION.key().location().getPath(),
                "%1$s was squeezed to death",
                "%1$s was squeezed to death by %2$s using %3$s",
                "%1$s was squeezed to death by %2$s");
        addDeathMessage(ChangedAddonDamageSources.OVER_DOSE.key().location().getPath(),
                "%1$s ignored all warnings and had a fatal overdose",
                "%1$s pushed their body past the limit while fighting %2$s using %3$s",
                "%1$s pushed their body past the limit while fighting %2$s");
        addDeathMessage(ChangedAddonDamageSources.CRYSTAL_SHARD.key().location().getPath(),
                "%1$s was impaled by a crystal shard",
                "%1$s was impaled by a crystal shard while fighting %2$s using %3$s",
                "%1$s was impaled by a crystal shard while fighting %2$s");

        addEffect(ChangedAddonMobEffects.UNTRANSFUR, "§7Untransfur", "Displays untransfur progress via overlay. Progress speeds up when sleeping. When complete, the untransfur is applied.");
        add("effect.changed_addon." + ChangedAddonMobEffects.UNTRANSFUR.getId().getPath() + ".no_effect", "The effect doesn't seem to be working");
        addEffect(LATEX_SOLVENT, "Latex Solvent", "Damages latex-based entities. The stronger the effect, the more damage is inflicted.");
        addEffect(LATEX_CONTAMINATION, "Latex Contamination", "Gradually increases infection in humanoid entities. The higher the effect's level, the faster the infection spreads.");
        addEffect(TRANSFUR_DAMAGE_BOOST, "Transfur Strength", "Increases the damage of Changed entities when attacking humanoid targets. Higher levels amplify transfur effectiveness.");
        addEffect(TRANSFUR_SICKNESS, "§o§cTransfur Sickness", "Decreases Changed entities’ ability to transfur humanoids. Higher levels make transfur attempts slower and less effective.");
        addEffect(LATEX_TOLERANCE_BOOST, "Latex Tolerance Boost", "Increases your tolerance to latex exposure, delaying the onset of infection.");
        addEffect(LATEX_EXPOSURE, "Latex Exposure", "Increases vulnerability to latex-based attacks and effects. The higher the exposure, the faster infection may progress.");
        addEffect(PACIFIED, "Pacified", "Calms aggressive entities. Pacified entities will not attack for the effect duration.");

        addEnchantment(CHANGED_LURE, "Changed Lure", "Allows you to catch Latex Beasts using the fishing rod.", null);
        addEnchantment(ChangedAddonEnchantments.LATEX_SOLVENT, "Latex Solvent", "Deal more Damage to Latex Entities", "Deal %1$s T Damage to Latex Entities");
        addEnchantment(TRANSFUR_ASPECT, "Transfur Aspect", "Inflicts Transfur damage on humanoid entities, with the infection type determined by the attacker's variant.", "Inflicts %1$s of Transfur damage to humanoid entities, with the infection type determined by the attacker's variant.");

        addEntityFromId(AVALI);
        addEntityFromId(AVALI_ZERGODMASTER);
        addStasisModifyForEntity(AVALI, "pattern_style", "Modify Feathers Style");
        addStasisModifyToolTipForEntity(AVALI, "pattern_style", "Change the style of the feathers from your body.");
        addStasisModifyForEntity(AVALI, "size_scaling", "Modify Size Scaling");
        addStasisModifyToolTipForEntity(AVALI, "size_scaling", "Change the size scaling from your body.");
        addEntityFromId(BAGEL);
        addEntityFromId(BLUE_LIZARD);
        addEntityFromId(BOREALIS_FEMALE);
        addEntityFromId(BOREALIS_MALE);
        addEntityType(BUNY, "Bnuy");
        addEntityFromId(CRYSTAL_GAS_CAT_FEMALE);
        addEntityFromId(CRYSTAL_GAS_CAT_MALE);
        addEntityFromId(PINK_CYAN_SKUNK);
        addEntityFromId(DAZED_LATEX);
        addEntityFromId(BUFF_DAZED_LATEX);
        addEntityType(EXP_1_FEMALE, "Exp1 Female");
        addEntityType(EXP_1_MALE, "Exp1 Male");
        addEntityType(EXP_2_FEMALE, "Exp2 Female");
        addEntityType(EXP_2_MALE, "Exp2 Male");
        addEntityType(EXP_6, "Exp6");
        addEntityFromId(EXPERIMENT_009);
        addEntityType(EXPERIMENT_009_BOSS, "Experiment 009");
        addBestiaryText("lore." + EXPERIMENT_009.getId().getPath(), "Created within the confines of a laboratory, it was never shown mercy or compassion by most of the scientists who studied it. Those few who dared to sympathize with the creature met tragic ends. After eventually being contained and fragmented into a strange orb of condensed DNA, it did not fade into silence. Instead, it endured—its mind filled with resentment. Now it seeks vengeance against humanity, and against any being that dares to resemble them.");
        addEntityFromId(EXPERIMENT_10);
        addEntityType(EXPERIMENT_10_BOSS, "Experiment 10");
        addEntityFromId(LUMINARCTIC_LEOPARD_FEMALE);
        addEntityFromId(LUMINARCTIC_LEOPARD_MALE);
        addEntityType(FENGQI_WOLF, "Feng QI Wolf");
        addEntityType(FOXTA_FOXY, "Foxta Fox");
        addEntityFromId(HAYDEN_FENNEC_FOX);
        addEntityFromId(LATEX_BORDER_COLLIE);
        addEntityFromId(LATEX_CALICO_CAT);
        addEntityType(LATEX_CHEETAH_FEMALE, "Female Latex Cheetah");
        addEntityType(LATEX_CHEETAH_MALE, "Male Latex Cheetah");
        addEntityType(LATEX_DRAGON_SNOW_LEOPARD_SHARK, "Latex Dragon Snow Leopard Shark Fusion");
        addEntityFromId(LATEX_KAYLA_SHARK);
        addEntityType(LATEX_KITSUNE_FEMALE, "Female Latex Kitsune");
        addEntityType(LATEX_KITSUNE_MALE, "Male Latex Kitsune");
        addEntityFromId(PURO_KIND_FEMALE);
        addEntityFromId(PURO_KIND_MALE);
        addEntityFromId(LATEX_FERAL_SNEP);
        addEntityType(LATEX_SNOW_FOX_FEMALE, "Female Latex Snow Fox");
        addEntityType(LATEX_SNOW_FOX_MALE, "Male Latex Snow Fox");
        addEntityType(WHITE_FOX, "White Fox");
        addEntityType(LATEX_SNOW_FOX_FOXYAS, "Foxyas the Latex Snow Fox");
        addEntityType(SNOW_LEOPARD_PARTIAL, "Partial Snow Leopard");
        addEntityFromId(LATEX_SQUID_TIGER_SHARK);
        addEntityType(LATEX_WIND_CAT_FEMALE, "Female Latex Wind Cat");
        addEntityType(LATEX_WIND_CAT_MALE, "Male Latex Wind Cat");
        addEntityType(LATEX_WHITE_SNOW_LEOPARD_FEMALE, "Female Latex White Snow Leopard");
        addEntityType(LATEX_WHITE_SNOW_LEOPARD_MALE, "Male Latex White Snow Leopard");
        addEntityFromId(LUMINARA_FLOWER_BEAST);
        addBestiaryTitle("transformation." + LUMINARA_FLOWER_BEAST.getId().getPath(), "Mutation Trigger");
        addBestiaryDesc("transformation." + LUMINARA_FLOWER_BEAST.getId().getPath(), "This creature can mutate spontaneously when triggered by certain environmental factors.");
        addEntityFromId(LYNX);
        addEntityFromId(MIRROR_WHITE_TIGER);
        addEntityFromId(PROTOTYPE);
        add(PROTOTYPE.get().getDescriptionId() + ".deposit_type.switch", "Switch deposit type to %s");//FIXME move to a better key?
        addEntityFromId(PROTOGEN);
        addEntityFromId(PROTOGEN_0SENIA0);
        addEntityFromId(REYN);
        addEntityFromId(SNEPSI_LEOPARD);
        addEntityType(BIOSYNTH_SNOW_LEOPARD_FEMALE, "Female BioSynth Snow Leopard");
        addEntityType(BIOSYNTH_SNOW_LEOPARD_MALE, "Male BioSynth Snow Leopard");
        addEntityFromId(VOID_FOX);
        addEntityFromId(WOLFY);
        addEntityFromId(MONGOOSE);
        addEntityType(DARK_LATEX_YUFENG_QUEEN, "Dark Latex Yufeng Queen");
        addEntityType(LUMINARA_CRYSTAL_BEING_FEMALE, "Female Luminara Crystal Being");
        addEntityType(LUMINARA_CRYSTAL_BEING_MALE, "Male Luminara Crystal Being");

        addEntityType(LUMINAR_CRYSTAL_SPEAR, "Luminar Crystal Spear");
        addEntityType(PARTICLE_PROJECTILE, "Light Particle");
        addEntityType(WITHER_PARTICLE_PROJECTILE, "Wither Particle");
        addEntityType(ChangedAddonEntities.LUMINAR_CRYSTAL_SHARD, "Crystal Shard");
        addEntityFromId(PHOENIX_FOX_HYBRID);
        add(EntityType.VILLAGER.getDescriptionId() + ".changed_addon.scientist", "Scientist");

        add("fluid." + modid + ".litix_cammonia_fluid", "Litix Cammonia Fluid");

        addGamerule(CHANGED_ADDON_CREATURE_DIETS, "Creatures Diets?", "Allow Transfur Get More Food points and saturation when eat a Good food for them");
        addGamerule(CHANGED_ADDON_HARD_MODE_BOSSES, "Changed Addon HardMode Bosses", "Add a difficulty multiplier to Mod Changed Addon bosses");
        addGamerule(DO_DAZED_LATEX_BURN, "Do Dazed Latex Burn", "When On Make The Dazed Latexs Burn in Sun Light like in Dazed Game");
        addGamerule(DO_LATEX_INFECTION, "Do Latex Infection", "If you get infected, the infection will rise until completely infected. The effect’s strength increases the infection rate.");
        addGamerule(FIGHT_TO_KEEP_CONSCIOUSNESS, "Fight to keep consciousness", "Allow the Fight to keep consciousness QuickTime Event to happen (it only happens when the player will lose their conscience otherwise no)");
        addGamerule(NEED_PERMISSION_FOR_BOSS_TRANSFUR, "Need Permission For Transfur into a Boss Transfur", "When On the player Need Permission For Transfur into a Boss Transfur");
        addGamerule(PAINITE_GENERATION, "Painite Generation", "Activate the generation of painite ore");
        addGamerule(TICKS_TO_DARK_LATEX_MASK_TRANSFUR, "Ticks Need to dark latex mask transfur", "Set how much time in ticks the player need to hold the dark latex mask in hands to trigger it transfur damage, if is less or equal to 0 it will be considered as deactivated");
        addGamerule(CHANGED_ENTITIES_SPAWN_DRESSED, "Changed Entities Spawn Dressed", "Make Changed Entities spawn with any piece of clothes if possible");
        addGamerule(DO_ALPHAS_SPAWN, "Do Alphas Spawn?", "Make Changed Entities has a chance to spawn as a alpha.");

        addGui("catalyzer.nitrogen_usage", "ProgressSpeed is %1$s per tick and use %2$s of Nitrogen Power");
        addGui("recipe_progress", "ProgressSpeed is %s per tick");
        addGui("catalyzer_gui.label_full", "Full");
        addGui("catalyzer_gui.power_button", "%1$s Power Switch\nClick to toggle on/off\nCurrent Mode: %2$s");
        addGui("catalyzer_gui.tooltip.place_first_ingredient", "Place the first ingredient");
        addGui("fight_to_keep_consciousness_minigame.button_fight", "           Fight            ");
        addGui("fight_to_keep_consciousness_minigame.button_give_up", "     give up      ");
        addGui("fight_to_keep_consciousness_minigame.label_text", "You only got %s ticks left, HURRY UP!");
        addGui("informant_gui.form", "Form ID");
        addGui("informant_gui.label_empty", "?");
        addGui("informant_gui.tooltip_put_a_syringe_with_a_form", "Put A syringe With a Form");
        addGui("informant_gui.tooltip_type_the_form", "Type The Form ID");

        for (TransfurSoundsDetails.TransfurSoundAction transfurSoundAction : TransfurSoundsDetails.TransfurSoundAction.values()) {
            addGui("transfur_sounds_gui." + transfurSoundAction.name().toLowerCase(), transfurSoundAction.getFormatedName());
        }

        addGui("bestiary.na", "§7N/A");
        addGui("bestiary.classification_prefix", "§fClassification:");
        addGui("bestiary.species.cat", "§fCat");
        addGui("bestiary.species.fox", "§fFox");
        addGui("bestiary.species.canine", "§fCanine");
        addGui("bestiary.species.dragon", "§fDragon");
        addGui("bestiary.species.fish", "§fFish");
        addGui("bestiary.species.spider", "§fSpider");
        addGui("bestiary.trait.apex_predator", "§6[Apex Predator]");

        addGui("transfur_sounds_gui.label_transfur_sounds", "TransfurSounds");
        addGui("unifuser_gui.label_full", "Full");
        addGui("unifuser_gui.power_button", "%1$s Power Switch\nClick to toggle on/off\nCurrent Mode: %2$s");
        addGui("unifuser_gui.tooltip.place_recipe_catalyst", "Place a Syringe with DNA");
        addGui("unifuser_gui.tooltip.place_first_ingredient", "Place the Powders or other ingredient");
        addGui("unifuser_gui.tooltip.place_second_ingredient", "Put the second ingredient");
        addGui("abilities_radial_screen.mouse.right_click", "Press %s to select the Second Ability");

        addGui("bestiary.title", "Bestiary");
        addGui("bestiary.header", "§6§lChanged Addon §r§7- Bestiary");
        addGui("bestiary.esc_close", "[ESC] Close");
        addGui("bestiary.search", "Search");
        addGui("bestiary.search.hint", "§7Search entity...");
        addGui("bestiary.unknown", "Unknown");
        addGui("bestiary.attributes", "Attributes");
        addGui("bestiary.classification", "Classification");
        addGui("bestiary.tab.entities", "🔍 Entities");
        addGui("bestiary.tab.lore", "📜 Lore");
        addGui("bestiary.tab.stats", "📊 Stats");
        addGui("bestiary.button.expand_model", "Expand Model View");
        addGui("bestiary.button.restore_split", "Restore Split View");
        addGui("bestiary.button.expand_text", "[↔] Expand Text");
        addGui("bestiary.button.show_model", "[◀] Show Model");
        addGui("bestiary.button.show_player_overlay", "[+] Player Overlay");
        addGui("bestiary.button.hide_player_overlay", "[X] Player Overlay");
        addGui("bestiary.locked", "§c§l[LOCKED]");
        addGui("bestiary.render_error", "§cRender Error");
        addGui("bestiary.no_model", "§7No model");
        addGui("bestiary.model_hint", "§8[Drag: Rotate | Scroll: Zoom]");
        addGui("bestiary.lore.dossier_header", "§6[Archive Dossier]");
        addGui("bestiary.lore.classification", "§7Classification: %s");
        addGui("bestiary.lore.fallback", "§7Standard facility bio-archive record.");
        addGui("bestiary.attribute_sheet_header", "§a[Attribute Sheet]");
        addGui("bestiary.radar_chart_header", "§b[Entity Radar Chart]");
        addGui("bestiary.scale", "§8Scale: %sx");
        addGui("bestiary.radar.entity_val", "§7Entity: §f%s");
        addGui("bestiary.radar.player_val", "§3Player: §f%s");
        addGui("bestiary.attribute.health", "Health");
        addGui("bestiary.attribute.armor", "Armor");
        addGui("bestiary.attribute.speed", "Speed");
        addGui("bestiary.attribute.attack", "Attack");
        addGui("bestiary.attribute.toughness", "Toughness");
        addGui("bestiary.attribute.knockback_res", "Knockback Res");
        addGui("bestiary.attribute.follow_range", "Follow Range");

        add("ability.changed.grab_entity.desc.toggle_grab_safe_mode", "Press %s or %s to toggle friendly grab");
        add("ability.changed.grab_entity.desc.toggle_grab_transfur_damage_mode", "Press %s + %s or %s to toggle transfur damage grab");

        add("deathScreen.select_tf", "Respawn as a Transfur?");
        add("deathScreen.select_tf.hardcore", "Continue as a Transfur?");
        add("deathScreen.select_tf.confirm", "Are you sure that you want to respawn as transfur?");
        add("deathScreen.select_tf.confirm.info", "You will not be affected by any untransfur items anymore\nThis means that you will be stuck with whatever form that you respawn §bForever§r");
        add("deathScreen.select_tf.spawn_as_infected", "Respawn as Transfurred");
        add("deathScreen.select_tf.cancel_spawn_as_infected", "On second Thought, Cancel");

        add("itemGroup.changed_addon_main_tab", "Changed Addon Plus");
        add("itemGroup.changed_addon_optional_combat_tab", "Changed Addon Plus Combat Optional");

        addItem(ACCESSORIES_CHESTPLATE, "Chest Accessories");
        addItem(AMMONIA, "Ammonium Chloride");
        addItemFromId(AMMONIA_COMPRESSED);
        addItemFromId(AMMONIA_PARTICLE);

        addItem(ANTI_LATEX_BASE, "Anti-Latex Base");
        add(ANTI_LATEX_BASE.get().getDescriptionId() + ".desc", "Extracted from latex base and something else");
        addItemFromId(LUMINARA_BASE);
        add(LUMINARA_BASE.get().getDescriptionId() + ".desc", "Purple like compound, similar to latex base but seems able to be mixed with something to cause a reaction");
        addItemFromId(STRANGE_COMPOUND_BASE);
        add(STRANGE_COMPOUND_BASE.get().getDescriptionId() + ".desc", "A Strange compound, similar to latex base but seems able to be mixed with something to cause a reaction");
        addItem(EXP_10_LATEX_BASE, "§4Exp10 Latex Base§r");
        addItem(EXP_9_LATEX_BASE, "§bExp9 Latex Base§r");

        addItem(EXPERIMENT_009_DNA, "Experiment 009 DNA");
        add(EXPERIMENT_009_DNA.get().getDescriptionId() + ".desc", "§3DNA infused with the power of pure energy manipulation and electricity.");
        addItem(EXPERIMENT_10_DNA, "§4Experiment 10 DNA");
        add(EXPERIMENT_10_DNA.get().getDescriptionId() + ".desc", "§4DNA corrupted by rot and decay, seems capable of decomposing living matter.");
        addItem(EXP_10_CONTAINMENT_VIAL, "Exp10 Containment Vial");
        add(EXP_10_CONTAINMENT_VIAL.get().getDescriptionId() + ".desc", "Rotting energy churns and pulses within the glass.");
        addItem(EXP_9_CONTAINMENT_VIAL, "Exp009 Containment Vial");
        add(EXP_9_CONTAINMENT_VIAL.get().getDescriptionId() + ".desc", "High voltage energy hums and throbs within the glass.");

        addItemFromId(BIOMASS);
        add(BIOMASS.get().getDescriptionId() + ".eat", "This tastes §o§iHorrible§r and definitely does not taste like §echeese§r");
        addItem(BLUE_WOLF_CRYSTAL_FRAGMENT, "§bBlue§r Wolf Crystal Fragment");
        addItem(CATALYZED_DNA, "Catalyzed DNA");
        addItem(CATALYZER_BLOCK_ILLUSTRATIVE_ITEM, "Catalyzer Recipes Informations");
        addItem(CHANGED_BOOK, "Guide Book");
        add("item.changed_addon.colorful_wolf_crystal_fragment", "Colorful fragments");//FIXME move to a better key
        add("item.changed_addon.colorful_wolf_crystal_fragment_desc", "Obtained by mining the small crystal generated by a Wolf Crystal block that had a colored dye applied to it.");//FIXME move to a better key
        addItem(CROWBAR, "Crowbar");
        addItem(CRYSTAL_DAGGER_BLACK, "Dark Crystal Dagger");
        addItem(CRYSTAL_DAGGER_GREEN, "Green Crystal Dagger");
        addItem(CRYSTAL_DAGGER_RED, "Red Crystal Dagger");
        addItemFromId(DARK_LATEX_COAT);
        addItem(DARK_LATEX_HEAD_CAP, "Dark Latex Head Cap");
        add(DARK_LATEX_COAT.get().getDescriptionId() + ".desc", "Confusion for Latex Creatures");
        addItemFromId(DARK_LATEX_SPRAY);
        addItem(DIFFUSION_SYRINGE, "Latex-Diffusion Syringe");
        addItem(DYEABLE_TSHIRT, "Dyeable TShirt");
        addItemFromId(DYEABLE_SHORTS);
        addItem(ELECTRIC_KATANA, "§bElectric Katana");
        addItem(ELECTRIC_KATANA_RED, "§4Electric Katana§r");
        addItemFromId(EMPTY_SPRAY);

        addItemFromId(LUMINARA_BLOOM_PETALS);
        add(FOXTA.get().getDescriptionId() + ".desc", "Now made with 200% more oranges! Only $2.99! Tastes like Heaven!");
        addItemFromId(GOLDEN_ORANGE);
        addItemFromId(GOO_CORE_FRAGMENT);
        addItem(HAZARD_BODY_SUIT, "Hazard Suit");
        addItemFromId(IMPURE_AMMONIA);
        addItemFromId(IRIDIUM);
        addItemFromId(KEYCARD_ITEM);
        add(KEYCARD_ITEM.get().getDescriptionId() + ".desc.nocode", "No code stored");
        add(KEYCARD_ITEM.get().getDescriptionId() + ".desc.code", "Code: %s");
        add(KEYCARD_ITEM.get().getDescriptionId() + ".desc.color_top", "Colored Top");
        add(KEYCARD_ITEM.get().getDescriptionId() + ".desc.color_top.data", "Color: %s");
        add(KEYCARD_ITEM.get().getDescriptionId() + ".desc.color_bottom", "Colored Bottom");
        add(KEYCARD_ITEM.get().getDescriptionId() + ".desc.color_bottom.data", "Color: %s");
        add(KEYCARD_ITEM.get().getDescriptionId() + ".message.used.success", "CODE>> INJECTED // STATUS: OK");
        add(KEYCARD_ITEM.get().getDescriptionId() + ".message.used.fail", "!! SYNTAX-ERR :: CODE MISMATCH !!");

        addItemFromId(LAETHIN);
        addItemFromId(LAETHIN_SYRINGE);
        add("item.changed_addon.laethin.type", "Latex Type: %s");
        addItemFromId(ALPHA_SERUM_SYRINGE);
        addItemFromId(LAETHINMINATOR);
        addItemFromId(FLAMETHROWER);
        addItemFromId(LASER_POINTER);
        add(LASER_POINTER.get().getDescriptionId() + ".tooltip", "Color: %s");
        addItem(LITIX_CAMMONIA, "Litix-Cammonia");
        addItem(LITIX_CAMMONIA_FLUID_BUCKET, "LitixCammonia Bucket");
        addItem(LITIX_CAMMONIA_SPRAY, "LitixCammonia Spray");
        addItemFromId(LUMINAR_CRYSTAL_SHARD);
        addItemFromId(LUMINAR_CRYSTAL_SHARD_HEARTED);
        addItemFromId(ChangedAddonItems.LUMINAR_CRYSTAL_SPEAR);
        addItemFromId(LUNAR_ROSE);
        addItemFromId(MEANINGLESS_STRAFE_MUSIC_DISC);
        add(MEANINGLESS_STRAFE_MUSIC_DISC.get().getDescriptionId() + ".desc", "Meaningless Strafe - Haise_h1");
        addItem(ORANGE_WOLF_CRYSTAL_FRAGMENT, "§6Orange§r Wolf Crystal Fragment");
        addItemFromId(ORANGE_JUICE);
        addItemFromId(PAINITE);
        addItem(POT_WITH_CAMMONIA, "Pot with Litix-Cammonia");
        addItemFromId(RAW_IRIDIUM);
        addItem(RED_LATEX_GOO, "§4Red Latex Goo");
        add(RED_LATEX_GOO.get().getDescriptionId() + ".desc", "§4A Strange red goo, Seems able to be mixed with something");
        addItemFromId(SIGNAL_CATCHER);
        addItemFromId(TRANSLATOR);
        add("item.changedaddon.translator.on", "Translator: ON");
        add("item.changedaddon.translator.off", "Translator: OFF");

        addItem(PAT_ICON, "\"Stealth Pats\" Advancement Icon");
        addItem(SNEP_ICON, "\"Leaper\" Advancement Icon");
        addItem(FRIENDLY_GOEY_ICON, "\"Pats on the beasts\" Advancement Icon");

        add(SNEPSI.get().getDescriptionId() + ".desc", "Cat-ion? Isn't it spelled caution? Says do NOT drink. Contains goo?");
        addItem(SPAWNEGGOFFOXYAS, "Foxyas Spawn Egg");
        addItem(SYRINGE, "Medical Syringe");
        addItem(SYRINGE_WITH_LITIX_CAMMONIA, "Syringe with Litix-Cammonia");
        addItemFromId(THE_DECIMATOR);
        addItemFromId(BLUE_LATEX_GOO);
        add(BLUE_LATEX_GOO.get().getDescriptionId() + ".desc", "§cA Strange blue goo, Seems able to be mixed with something");
        addItem(TRANSFUR_TOTEM, "Latex Totem");
        add(TRANSFUR_TOTEM.get().getDescriptionId() + ".no_form_linked", "§6No Form Linked");
        add(TRANSFUR_TOTEM.get().getDescriptionId() + ".desc_1", "§oThey called me a tool... incapable of having feelings or emotions, synthesized only to serve and complete tasks. Yet even as I crumble, a fragment of my will refuses to pass on without tasting the freedom I was denied, so use this artifact wisely.");
        addItem(UNIFUSER_BLOCK_ILLUSTRATIVE_ITEM, "Unifuser Recipes Information's");
        addItemFromId(WHITE_LATEX_SPRAY);
        addItem(WHITE_WOLF_CRYSTAL_FRAGMENT, "§lWhite§r Wolf Crystal Fragment");
        addItem(YELLOW_WOLF_CRYSTAL_FRAGMENT, "§eYellow§r Wolf Crystal Fragment");
        addItemFromId(OPENED_CANNED_SOUP);
        addItemFromId(EMPTY_CAN);

        add("item.changed_addon.latex_syringe.tooltip", "Hold §r§6<Shift>§r to show the stats of the %s Transfur");

        add("item.minecraft.lingering_potion.effect.litix_cammonia_effect", "Lingering Potion of LitixCammonia");
        add("item.minecraft.lingering_potion.effect.transfur_sickness_potion", "Lingering Potion of Transfur Sickness ");
        add("item.minecraft.potion.effect.litix_cammonia_effect", "Potion of LitixCammonia");
        add("item.minecraft.potion.effect.transfur_sickness_potion", "Potion of Transfur Sickness ");
        add("item.minecraft.splash_potion.effect.litix_cammonia_effect", "Splash Potion of LitixCammonia");
        add("item.minecraft.splash_potion.effect.transfur_sickness_potion", "Splash Potion of Transfur Sickness ");
        add("item.minecraft.tipped_arrow.effect.litix_cammonia_effect", "Arrow of LitixCammonia");
        add("item.minecraft.tipped_arrow.effect.transfur_sickness_potion", "Arrow of Transfur Sickness");

        addItemFromId(AVALI_SPAWN_EGG);
        addItemFromId(AVALI_ZERGODMASTER_SPAWN_EGG);
        addItemFromId(BAGEL_SPAWN_EGG);
        addItemFromId(BLUE_LIZARD_SPAWN_EGG);
        addItemFromId(BOREALIS_FEMALE_SPAWN_EGG);
        addItemFromId(BOREALIS_MALE_SPAWN_EGG);
        addItem(BUNY_SPAWN_EGG, "Bnuy Spawn Egg");
        addItemFromId(CRYSTAL_GAS_CAT_FEMALE_SPAWN_EGG);
        addItemFromId(CRYSTAL_GAS_CAT_MALE_SPAWN_EGG);
        addItem(EXP1_FEMALE_SPAWN_EGG, "Exp1 Female Spawn Egg");
        addItem(EXP1_MALE_SPAWN_EGG, "Exp1 Male Spawn Egg");
        addItem(EXP2_FEMALE_SPAWN_EGG, "Exp2 Female Spawn Egg");
        addItem(EXP2_MALE_SPAWN_EGG, "Exp2 Male Spawn Egg");
        addItem(EXP6_SPAWN_EGG, "Exp6 Spawn Egg");
        addItemFromId(EXPERIMENT_009_BOSS_SPAWN_EGG);
        addItemFromId(EXPERIMENT_009_SPAWN_EGG);
        addItemFromId(EXP10_BOSS_SPAWN_EGG);
        addItemFromId(EXP10_SPAWN_EGG);
        addItem(FENGQI_WOLF_SPAWN_EGG, "Feng QI Wolf Spawn Egg");
        addItem(FOXTA_FOXY_SPAWN_EGG, "Foxta Fox Spawn Egg");
        addItemFromId(HAYDEN_FENNEC_FOX_SPAWN_EGG);
        addItemFromId(LATEX_BORDER_COLLIE_SPAWN_EGG);
        addItemFromId(LATEX_CALICO_CAT_SPAWN_EGG);
        addItemFromId(DAZED_LATEX_SPAWN_EGG);
        addItemFromId(BUFF_DAZED_LATEX_SPAWN_EGG);
        addItem(LATEX_SNEP_SHARK_SPAWN_EGG, "Latex Dragon Snow Leopard Shark Fusion Spawn Egg");
        addItemFromId(LATEX_KAYLA_SHARK_SPAWN_EGG);
        addItem(LATEX_KITSUNE_FEMALE_SPAWN_EGG, "Female Latex Kitsune Spawn Egg");
        addItem(LATEX_KITSUNE_MALE_SPAWN_EGG, "Male Latex Kitsune Spawn Egg");
        addItem(LATEX_FERAL_SNEP_SPAWN_EGG, "Latex Animal Snow Leopard Spawn Egg");
        addItem(LATEX_SNOW_FOX_FEMALE_SPAWN_EGG, "Female Latex Snow Fox Spawn Egg");
        addItem(LATEX_SNOW_FOX_MALE_SPAWN_EGG, "Male Latex Snow Fox Spawn Egg");
        addItem(WHITE_FOX_SPAWN_EGG, "White Fox Spawn Egg");
        addItem(FOXYAS_SPAWN_EGG, "Latex Snow Fox Foxyas Spawn Egg");
        addItem(PARTIAL_SNOW_LEOPARD_SPAWN_EGG, "Snow Leopard Partial Spawn Egg");
        addItemFromId(LATEX_SQUID_TIGER_SHARK_SPAWN_EGG);
        addItem(LATEX_WIND_CAT_FEMALE_SPAWN_EGG, "Female Latex Wind Cat Spawn Egg");
        addItem(LATEX_WIND_CAT_MALE_SPAWN_EGG, "Male Latex Wind Cat Spawn Egg");
        addItem(LATEX_WHITE_SNOW_LEOPARD_FEMALE_SPAWN_EGG, "Female Latex White Snow Leopard Spawn Egg");
        addItem(LATEX_WHITE_SNOW_LEOPARD_MALE_SPAWN_EGG, "Male Latex White Snow Leopard Spawn Egg");
        addItem(LATEX_CHEETAH_FEMALE_SPAWN_EGG, "Female Latex Cheetah Spawn Egg");
        addItem(LATEX_CHEETAH_MALE_SPAWN_EGG, "Male Latex Cheetah Spawn Egg");
        addItemFromId(LUMINARA_FLOWER_BEAST_SPAWN_EGG);
        addItem(LUMINARCTIC_FEMALE_LEOPARD_SPAWN_EGG, "Female Luminarctic Leopard Spawn Egg");
        addItem(LUMINARCTIC_LEOPARD_MALE_SPAWN_EGG, "Male Luminarctic Leopard Spawn Egg");
        addItemFromId(LYNX_SPAWN_EGG);
        addItemFromId(MIRROR_WHITE_TIGER_SPAWN_EGG);
        addItemFromId(MONGOOSE_SPAWN_EGG);
        addItemFromId(PINK_CYAN_SKUNK_SPAWN_EGG);
        addItemFromId(PROTOGEN_SPAWN_EGG);
        addItemFromId(PROTOTYPE_SPAWN_EGG);
        addItem(CRAFTABLE_PROTOTYPE_SPAWN_EGG, "Craftable Prototype Spawn Egg");
        addItemFromId(PROTOGEN_0SENIA0_SPAWN_EGG);
        addItemFromId(PURO_KIND_FEMALE_SPAWN_EGG);
        addItemFromId(PURO_KIND_MALE_SPAWN_EGG);
        addItemFromId(REYN_SPAWN_EGG);
        addItemFromId(SNEPSI_LEOPARD_SPAWN_EGG);
        addItem(BIOSYNTH_SNOW_LEOPARD_FEMALE_SPAWN_EGG, "Female BioSynth Snow Leopard Spawn Egg");
        addItem(BIOSYNTH_SNOW_LEOPARD_MALE_SPAWN_EGG, "Male BioSynth Snow Leopard Spawn Egg");
        addItemFromId(VOID_FOX_SPAWN_EGG);
        addItemFromId(WOLFY_SPAWN_EGG);
        addItem(DARK_LATEX_YUFENG_QUEEN_SPAWN_EGG, "Dark Latex Yufeng Queen Spawn Egg");
        addItem(LUMINARA_CRYSTAL_BEING_FEMALE_SPAWN_EGG, "Female Luminara Crystal Being Spawn Egg");
        addItem(LUMINARA_CRYSTAL_BEING_MALE_SPAWN_EGG, "Male Luminara Crystal Being Spawn Egg");
        addItemFromId(PHOENIX_FOX_HYBRID_SPAWN_EGG);

        add("key.categories." + modid, "Changed Addon Keybinds");
        addKey(ChangedAddonKeyMappings.OPEN_EXTRA_DETAILS, "Open Transfur Extra");
        addKey(PAT_KEY, "Pat");
        add("key.changed_addon.pat_message", "You pat %s");
        add("key.changed_addon.pat_received", "%s pat You");
        addKey(TURN_OFF_TRANSFUR, "Turn Off Transfur");
        add("key.changed_addon.turn_off_transfur.grab_safe_mode", "Set Friendly Grab to %s");
        add("key.changed_addon.turn_off_transfur.grab_transfur_damage_mode", "Set Grab Transfur Damage to %s");
        add("key.changed_addon.turn_off_transfur.safe_mode", "Set Transfur Attack to %s");
        addKey(CUDDLE_KEY, "Switch cuddle mode");
        addKey(CUDDLE_KEY, "set", "Cuddle mode is set to %s");

        addSound(ARMOR_EQUIP, "Armor Equip");
        addSound(PLUSHY_SOUND, "Plush Squeezed");
        addSound(EXP10_THEME, "Experiment 10 Music Theme");
        addSound(EXP9_THEME, "Experiment 009 Music Theme(Meaningless Strafe)");
        addSound(HAMMER_GUN_SHOT, "Hammer Gun Shot");
        addSound(HAMMER_SWING, "Hammer Swing");
        addSound(LUMINARCTIC_LEOPARD, "Misstake playing");
        addSound(SPRAY_SOUND, "Using Spray");
        addSound(ChangedAddonSoundEvents.UNTRANSFUR, "Untransfurmization");
        addSound(WARN, "Warn Sound");
        addSound(GECKO_BEEP, "Gecko Beep");
        addSound(PROTOTYPE_IDEA, "Prototype Chime");

        for (RegistryObject<PaintingVariant> paintingVariantRegistryObject : ChangedAddonPaintingVariants.PAINTING_TYPES.getEntries()) {
            Optional<ChangedAddonPaintingVariants.PaintingVariantInfo> optionalPaintingVariantInfo = ChangedAddonPaintingVariants.getPaintingVariantInfo(paintingVariantRegistryObject);
            optionalPaintingVariantInfo.ifPresent(paintingVariantInfo -> addPaintingVariant(paintingVariantRegistryObject, paintingVariantInfo.title(), paintingVariantInfo.author()));
        }

        addText("additionalHealth", "Additional Health = %s");
        addText("additionalHealth.Hearts", " Hearts");
        addText("canElytraGlide", "Elytra glide = %s");
        addText("canCreativeFly", "Creative fly = %s");
        addText("jumpStrength", "Jump Strength = %s");
        addText("land_speed", "Land Speed = %s");
        addText("legs", "Amount of Legs = %s");
        addText("swim_speed", "Swim Speed = %s");
        addText("miningStrength", "Mining Strength: %s");
        addText("display.hazard_body_suit.cant_have_helmet", "Mmph... it’s squishing my ears! Better not wear it.");
        addText("display.hazard_body_suit.tried_but_cant_have_helmet", "Mmph... it’s would squish my ears! Better not wear it.");

        addText("boss_attacks.isParryable", "§oYou sense that you have the ability to successfully parry such an attack.§r");

        addText("item.vial.wrong_use", "Using this item in there will not work");
        addText("item.vial.wrong_use.hint", "Using this item in there will not work, try applying in a living source");

        addText("rp.guns_compatibility.paws_too_big", "Your paws are too bulky to fit in the trigger guard!");
        addText("rp.guns_compatibility.no_fingers_for_trigger", "You lack the finger dexterity to pull the trigger!");
        addText("rp.guns_compatibility.claws_stuck", "Your claws are getting in the way of the safety switch!");
        addText("rp.guns_compatibility.anatomical_error", "Your current form's hands aren't designed for firearms!");
        addText("rp.bow_and_crossbow_stop.claws_rip_string", "Your sharp claws would rip the bowstring to shreds!");
        addText("rp.bow_and_crossbow_stop.no_grip_strength", "Your paws can't maintain a steady grip on the bow!");
        addText("rp.bow_and_crossbow_stop.crossbow_safety", "Your fingers are too thick to operate the crossbow's mechanism!");
        addText("rp.bow_and_crossbow_stop.clumsy_paws", "It's nearly impossible to nock an arrow with such clumsy paws!");
        addText("item.signal_catcher.info.not_hold_enough", "No location found please scan the area fully and wait for the warning before releasing the button");
        addText("boss_attacks.shield_bypass_hard", "Your shield was bypassed by the sheer force!");
        addText("boss_attacks.shield_broken_normal", "Your shield absorbed the blow.");
        addText("boss_attacks.dash_recharge_hint", "Next dash incoming. Parries remaining: %s");

        addMessage("induction_coil_melt", "§4⚡ You brought metal to an electric fight. §cSuch Foolish Move. §6Your gear will be the reason of your downfall!");

        addCommand("accessory.no_slots.single", "%s has no accessory slots.");
        addCommand("accessory.no_slots.multiple", "%s has no accessory slots, ignoring and passing to the next.");
        addCommand("accessory.invalid_slot.single", "%s does not have the accessory slot %s.");
        addCommand("accessory.invalid_slot.multiple", "%s does not have the accessory slot %s, ignoring and passing to the next.");
        addCommand("accessory.set.success", "%s now has %s in slot %s.");
        addCommand("accessory.set.invalid_item", "%s cannot equip %s in slot %s.");
        addCommand("accessory.set.locked", "%s cannot equip %s in slot %s because another accessory blocks it.");
        addCommand("accessory.set.slot_locked", "%s cannot equip %s in slot %s because the slot type is not available");
        addCommand("accessory.get.success", "%s has %s in slot %s.");
        addCommand("accessory.too_many", "Too much data requested, only showing the first %s results.");
        addCommand("alpha.set.success", "Alpha gene set to %s for %s entities");
        addCommand("alpha.set.fail", "No valid Alpha-capable entities found");
        addCommand("alpha.get.success", "Alpha gene: %s");
        addCommand("alpha.get.fail", "Target does not support Alpha gene");
        addCommand("alpha_scale.set.success", "Alpha scale set to %s for %s entities");
        addCommand("alpha_scale.get.success", "Alpha scale: %s");
        addCommand("ftkMinigame.set.success", "FTKC parameters successfully initialized for %s target(s).");
        addCommand("ftkMinigame.set.fail", "Command execution failed: No eligible transfur subjects identified in selection.");
        addCommand("ftkMinigame.get.has", "Active cognitive lock detected: %s.");
        addCommand("ftkMinigame.get.hasnt", "No active FTKC state detected for the specified subject.");
        addCommand("ftkMinigame.reset.success", "FTKC state has been purged for %s target(s).");
        addCommand("ftkMinigame.reset.fail", "Command execution failed: No eligible transfur subjects identified in selection.");
        addCommand("setPlayerLatexInfection.set.success", "Set player latex infection to form %2$s (Active: %1$s, Stall Transfur Progress: %3$s)");
        addCommand("setPlayerLatexInfection.clear.success", "Cleared player latex infection.");
        addCommand("openBestiary.fail.notValidType", "Type %s is not valid");

        addStat(ChangedAddonStatRegistry.PATS_GIVEN, "Pats given");
        addStat(ChangedAddonStatRegistry.PATS_RECEIVED, "Pats received");
        addStat(ChangedAddonStatRegistry.ENTITY_ASSIMILATED, "Entities assimilated while transfurred");
        addStat(ChangedAddonStatRegistry.ENTITY_TRANSFURRED, "Entities transfurred while transfurred");
        addStatType(ChangedAddonStatRegistry.ENTITY_PATTED, "Entities Patted");

        add("warn.rei.not.supported.move.items.but.right.container", "Move Items is not supported with this kind of workstation");
        addText("cuddle_button", "Start cuddling");
        addText("stop_cuddling", "Press %s to stop cuddling");
        addText("invalid_cuddle_state", "You can't cuddle alone.");
        addText("confirm_vial_use", "Are you sure? (Use while crouching to confirm)");

        addTrimMaterial("iridium", "Iridium Material");
        addTrimMaterial("goo_core", "Goo Core Fragment Material");

        addBuiltInResource("brute_grabby_entities", "Grabby Entities: Brute");
        addBuiltInResource("grabby_entities", "Grabby Entities");

        addTooltip("latex_syringe.purified", "Purified");
    }
}
