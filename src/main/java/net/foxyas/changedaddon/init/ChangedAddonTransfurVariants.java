package net.foxyas.changedaddon.init;

import net.foxyas.changedaddon.ChangedAddonMod;
import net.foxyas.changedaddon.entity.advanced.*;
import net.foxyas.changedaddon.entity.api.IOriginalCharacterEntity;
import net.foxyas.changedaddon.entity.bosses.*;
import net.foxyas.changedaddon.entity.partials.SnowLeopardPartialEntity;
import net.foxyas.changedaddon.entity.simple.*;
import net.foxyas.changedaddon.util.TagKeyUtil;
import net.foxyas.changedaddon.util.TransfurVariantRegistrar;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.PatronOC;
import net.ltxprogrammer.changed.entity.TransfurMode;
import net.ltxprogrammer.changed.entity.UseItemMode;
import net.ltxprogrammer.changed.entity.beast.AquaticEntity;
import net.ltxprogrammer.changed.entity.variant.GenderedPair;
import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.ltxprogrammer.changed.entity.variant.TransfurVariantInstance;
import net.ltxprogrammer.changed.init.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.AbstractGolem;
import net.minecraft.world.entity.animal.Rabbit;
import net.minecraft.world.entity.monster.*;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.monster.piglin.PiglinBrute;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.level.Level;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

import static net.foxyas.changedaddon.variant.TransfurVariantsInfo.OCS;
import static net.ltxprogrammer.changed.init.ChangedTransfurVariants.Gendered.registerPair;

@SuppressWarnings({"deprecation", "removal", "unused"})
public class ChangedAddonTransfurVariants {

    // Order matters: REGISTRY -> VARIANTS -> everything that registers something.
    public static final DeferredRegister<TransfurVariant<?>> REGISTRY = ChangedRegistry.TRANSFUR_VARIANT.createDeferred(ChangedAddonMod.MODID);
    public static final TransfurVariantRegistrar VARIANTS = new TransfurVariantRegistrar(REGISTRY);

    private static <T extends ChangedEntity> TransfurVariantRegistrar.Entry<T> variant(String name, RegistryObject<EntityType<T>> entity) {
        return VARIANTS.variant(name, entity);
    }

    // Soft Presets
    private static <T extends ChangedEntity> TransfurVariantRegistrar.Entry<T> variantDigitigrade(String name, RegistryObject<EntityType<T>> entity) {
        return variant(name, entity).digitigradeMobility();
    }

    private static <T extends ChangedEntity> TransfurVariantRegistrar.Entry<T> variantLatexDigitigrade(String name, RegistryObject<EntityType<T>> entity) {
        return variant(name, entity)
                .latex()
                .digitigradeMobility();
    }

    private static <T extends ChangedEntity> TransfurVariantRegistrar.Entry<T> variantOrganic(String name, RegistryObject<EntityType<T>> entity) {
        return variant(name, entity)
                .nonlatex();
    }

    private static <T extends ChangedEntity> TransfurVariantRegistrar.Entry<T> variantOrganicDigitigrade(String name, RegistryObject<EntityType<T>> entity) {
        return variant(name, entity)
                .nonlatex()
                .digitigradeMobility();
    }

    private static <T extends ChangedEntity> TransfurVariantRegistrar.Entry<T> applyPreset(
            TransfurVariantRegistrar.Entry<T> entry,
            UnaryOperator<TransfurVariantRegistrar.Entry<T>> preset
    ) {
        return preset.apply(entry);
    }

    // Presets
    private static <T extends ChangedEntity> TransfurVariantRegistrar.Entry<T> variantDarkLatexWolfLike(String name, RegistryObject<EntityType<T>> entity) {
        return variant(name, entity)
                .latex()
                .darkLatex()
                .digitigradeMobility();
    }

    private static <T extends ChangedEntity> TransfurVariantRegistrar.Entry<T> variantSnowLeopardLike(String name, RegistryObject<EntityType<T>> entity) {
        return variant(name, entity)
                .latex()
                .digitigradeMobility()
                .nightEyes();
    }

    // Tag references MUST stay lazy: ChangedAddonTags.TransfurVariants creates its keys from Changed's registry,
    // which doesn't exist yet while this class initializes (mod constructor). The lambdas only run at datagen / runtime.
    private static final Supplier<TagKey<TransfurVariant<?>>> ABLE_TO_CARRY = () -> ChangedAddonTags.TransfurVariants.ABLE_TO_CARRY;
    private static final Supplier<TagKey<TransfurVariant<?>>> CAUSE_FREEZING = () -> ChangedAddonTags.TransfurVariants.CAUSE_FREEZING;
    private static final Supplier<TagKey<TransfurVariant<?>>> GLOWING_VARIANTS = () -> ChangedAddonTags.TransfurVariants.GLOWING_VARIANTS;
    private static final Supplier<TagKey<TransfurVariant<?>>> HAS_CLAWS = () -> ChangedAddonTags.TransfurVariants.HAS_CLAWS;
    private static final Supplier<TagKey<TransfurVariant<?>>> AQUATIC_LIKE = () -> ChangedAddonTags.TransfurVariants.AQUATIC_LIKE;
    private static final Supplier<TagKey<TransfurVariant<?>>> CAT_LIKE = () -> ChangedAddonTags.TransfurVariants.CAT_LIKE;
    private static final Supplier<TagKey<TransfurVariant<?>>> DRAGON_LIKE = () -> ChangedAddonTags.TransfurVariants.DRAGON_LIKE;
    private static final Supplier<TagKey<TransfurVariant<?>>> FOX_LIKE = () -> ChangedAddonTags.TransfurVariants.FOX_LIKE;
    private static final Supplier<TagKey<TransfurVariant<?>>> LEOPARD_LIKE = () -> ChangedAddonTags.TransfurVariants.LEOPARD_LIKE;
    private static final Supplier<TagKey<TransfurVariant<?>>> WOLF_LIKE = () -> ChangedAddonTags.TransfurVariants.WOLF_LIKE;
    private static final Supplier<TagKey<TransfurVariant<?>>> HAS_SPECIAL_DIET = () -> ChangedAddonTags.TransfurVariants.HAS_SPECIAL_DIET;
    private static final Supplier<TagKey<TransfurVariant<?>>> HAS_SWEET_DIET = () -> ChangedAddonTags.TransfurVariants.HAS_SWEET_DIET;
    private static final Supplier<TagKey<TransfurVariant<?>>> HAS_CANINE_DIET = () -> ChangedAddonTags.TransfurVariants.HAS_CANINE_DIET;
    private static final Supplier<TagKey<TransfurVariant<?>>> HAS_NO_DIET = () -> ChangedAddonTags.TransfurVariants.HAS_NO_DIET;
    private static final Supplier<TagKey<TransfurVariant<?>>> BOSS_VARIANTS = () -> ChangedAddonTags.TransfurVariants.BOSS_VARIANTS;
    private static final Supplier<TagKey<TransfurVariant<?>>> REMOVED_FROM_GROUNDED_SYRINGES = () -> ChangedAddonTags.TransfurVariants.REMOVED_FROM_GROUNDED_SYRINGES;
    private static final Supplier<TagKey<TransfurVariant<?>>> REMOVED_FROM_RANDOM_VARIANT_FUNCTION = () -> ChangedAddonTags.TransfurVariants.REMOVED_FROM_RANDOM_VARIANT_FUNCTION;

    // =========================================================== Basics =========================================================== //
    public static final RegistryObject<TransfurVariant<PuroKindMaleEntity>> PURO_KIND_MALE =
            variantDarkLatexWolfLike("form_puro_kind/male", ChangedAddonEntities.PURO_KIND_MALE)
                    .configure(b -> b
                            .transfurMode(TransfurMode.REPLICATION)
                            .addAbility(ChangedAddonAbilities.CARRY)
                            .scares(List.of()))
                    .tag(HAS_SPECIAL_DIET)
                    .register();

    public static final RegistryObject<TransfurVariant<PuroKindFemaleEntity>> PURO_KIND_FEMALE =
            variantDarkLatexWolfLike("form_puro_kind/female", ChangedAddonEntities.PURO_KIND_FEMALE)
                    .configure(b -> b
                            .transfurMode(TransfurMode.ABSORPTION)
                            .addAbility(ChangedAddonAbilities.CARRY)
                            .scares(List.of()))
                    .tag(HAS_SPECIAL_DIET)
                    .register();

    public static final RegistryObject<TransfurVariant<BioSynthSnowLeopardMaleEntity>> BIOSYNTH_SNOW_LEOPARD_MALE =
            variantSnowLeopardLike("form_biosynth_snow_leopard/male", ChangedAddonEntities.BIOSYNTH_SNOW_LEOPARD_MALE)
                    .configure(b -> b.transfurMode(TransfurMode.REPLICATION))
                    .nightVision()
                    .configure(b -> b
                            .breatheMode(TransfurVariant.BreatheMode.NORMAL)
                            .addAbility(ChangedAddonAbilities.CARRY)
                            .addAbility(ChangedAddonAbilities.TURN_FERAL_SNEP)
                            .addAbility(ChangedAddonAbilities.CLAWS)
                            .addAbility(ChangedAddonAbilities.LUNGE)
                            .scares(List.of(Creeper.class)))
                    .register();

    public static final RegistryObject<TransfurVariant<BioSynthSnowLeopardFemaleEntity>> BIOSYNTH_SNOW_LEOPARD_FEMALE =
            variantSnowLeopardLike("form_biosynth_snow_leopard/female", ChangedAddonEntities.BIOSYNTH_SNOW_LEOPARD_FEMALE)
                    .configure(b -> b.transfurMode(TransfurMode.ABSORPTION))
                    .nightVision()
                    .configure(b -> b
                            .breatheMode(TransfurVariant.BreatheMode.NORMAL)
                            .addAbility(ChangedAddonAbilities.CARRY)
                            .addAbility(ChangedAddonAbilities.TURN_FERAL_SNEP)
                            .addAbility(ChangedAddonAbilities.CLAWS)
                            .addAbility(ChangedAddonAbilities.LUNGE)
                            .scares(List.of(Creeper.class)))
                    .register();

    public static final RegistryObject<TransfurVariant<WhiteFoxEntity>> WHITE_FOX =
            variantOrganicDigitigrade("form_white_fox", ChangedAddonEntities.WHITE_FOX)
                    .nightVision()
                    .configure(b -> b
                            .addAbility(ChangedAddonAbilities.CUSTOM_INTERACTION)
                            .scares(Rabbit.class))
                    .register();

    public static final RegistryObject<TransfurVariant<LatexSnowFoxMaleEntity>> LATEX_SNOW_FOX_MALE =
            variantLatexDigitigrade("form_latex_snow_fox/male", ChangedAddonEntities.LATEX_SNOW_FOX_MALE)
                    .nightVision()
                    .nightEyes()
                    .configure(b -> b.scares(Rabbit.class))
                    .register();

    public static final RegistryObject<TransfurVariant<LatexSnowFoxFemaleEntity>> LATEX_SNOW_FOX_FEMALE =
            variantLatexDigitigrade("form_latex_snow_fox/female", ChangedAddonEntities.LATEX_SNOW_FOX_FEMALE)
                    .nightVision()
                    .nightEyes()
                    .configure(b -> b.scares(Rabbit.class))
                    .register();

    public static final RegistryObject<TransfurVariant<DazedLatexEntity>> DAZED_LATEX =
            variantLatexDigitigrade("form_dazed_latex", ChangedAddonEntities.DAZED_LATEX)
                    .configure(b -> b
                            .transfurMode(TransfurMode.ABSORPTION)
                            .addAbility(ChangedAddonAbilities.DAZED_PUDDLE))
                    .nightVision()
                    .nightEyes()
                    .register();

    public static final RegistryObject<TransfurVariant<BuffDazedLatexEntity>> BUFF_DAZED_LATEX =
            variantLatexDigitigrade("form_buff_dazed_latex", ChangedAddonEntities.BUFF_DAZED_LATEX)
                    .configure(b -> b.transfurMode(TransfurMode.ABSORPTION))
                    //.addAbility(ChangedAddonAbilities.DAZED_PUDDLE) the big one can't use puddle mode canonically
                    .nightVision()
                    .nightEyes()
                    .register();

    public static final RegistryObject<TransfurVariant<MirrorWhiteTigerEntity>> MIRROR_WHITE_TIGER =
            variantOrganicDigitigrade("form_mirror_white_tiger_female", ChangedAddonEntities.MIRROR_WHITE_TIGER)
                    .configure(b -> b
                            .breatheMode(TransfurVariant.BreatheMode.NORMAL)
                            .addAbility(ChangedAddonAbilities.CLAWS)
                            .scares(List.of(Creeper.class)))
                    .nightVision()
                    .nightEyes()
                    .tag(CAT_LIKE)
                    .register();

    public static final RegistryObject<TransfurVariant<SnepsiLeopardEntity>> SNEPSI_LEOPARD =
            variantOrganicDigitigrade("form_snepsi_leopard", ChangedAddonEntities.SNEPSI_LEOPARD)
                    .configure(b -> b
                            .breatheMode(TransfurVariant.BreatheMode.NORMAL)
                            .addAbility(ChangedAddonAbilities.CLAWS)
                            .scares(List.of(Creeper.class)))
                    .nightVision()
                    .nightEyes()
                    .tag(CAT_LIKE)
                    .register();

    public static final RegistryObject<TransfurVariant<FoxtaFoxyEntity>> FOXTA_FOXY =
            variantOrganicDigitigrade("form_foxta_foxy", ChangedAddonEntities.FOXTA_FOXY)
                    .configure(b -> b
                            .breatheMode(TransfurVariant.BreatheMode.NORMAL)
                            .addAbility(ChangedAddonAbilities.CLAWS)
                            .scares(List.of(Rabbit.class)))
                    .nightVision()
                    .nightEyes()
                    .register();

    public static final RegistryObject<TransfurVariant<LatexKitsuneMaleEntity>> LATEX_KITSUNE_MALE =
            variantLatexDigitigrade("form_latex_kitsune/male", ChangedAddonEntities.LATEX_KITSUNE_MALE)
                    .configure(b -> b
                            .breatheMode(TransfurVariant.BreatheMode.NORMAL)
                            .addAbility(ChangedAddonAbilities.TELEPORT)
                            .addAbility(ChangedAddonAbilities.CLAWS)
                            .scares(List.of(Rabbit.class)))
                    .nightVision()
                    .nightEyes()
                    .tag(HAS_CLAWS, FOX_LIKE)
                    .register();

    public static final RegistryObject<TransfurVariant<LatexKitsuneFemaleEntity>> LATEX_KITSUNE_FEMALE =
            variantLatexDigitigrade("form_latex_kitsune/female", ChangedAddonEntities.LATEX_KITSUNE_FEMALE)
                    .configure(b -> b
                            .breatheMode(TransfurVariant.BreatheMode.NORMAL)
                            .addAbility(ChangedAddonAbilities.TELEPORT)
                            .addAbility(ChangedAddonAbilities.CLAWS)
                            .scares(List.of(Rabbit.class)))
                    .nightVision()
                    .nightEyes()
                    .tag(HAS_CLAWS, FOX_LIKE)
                    .register();

    public static final RegistryObject<TransfurVariant<LatexCalicoCatEntity>> LATEX_CALICO_CAT =
            variantLatexDigitigrade("form_latex_calico_cat", ChangedAddonEntities.LATEX_CALICO_CAT)
                    .configure(b -> b
                            .breatheMode(TransfurVariant.BreatheMode.NORMAL)
                            .addAbility(ChangedAddonAbilities.CLAWS)
                            .scares(List.of(Creeper.class)))
                    .nightVision()
                    .nightEyes()
                    .register();

    public static final RegistryObject<TransfurVariant<LatexDragonSnowLeopardSharkEntity>> LATEX_DRAGON_SNEP_SHARK =
            variantLatexDigitigrade("form_latex_dragon_snow_leopard_shark", ChangedAddonEntities.LATEX_DRAGON_SNOW_LEOPARD_SHARK)
                    .configure(b -> b
                            .addVariantFeature(ChangedVariantFeatures.FLIGHT, 1)
                            .addVariantFeature(ChangedVariantFeatures.FLIGHT_PASSIVE_GLIDE, 1)
                            .gills()
                    )
                    .nightVision()
                    .nightEyes()
                    .backWing()
                    .aquatic()
                    .tag(AQUATIC_LIKE, LEOPARD_LIKE)
                    .register();

    public static final RegistryObject<TransfurVariant<LatexSnepFeralEntity>> LATEX_SNEP_FERAL =
            variantSnowLeopardLike("form_latex_snep_feral", ChangedAddonEntities.LATEX_FERAL_SNEP)
                    .configure(b -> b
                            .transfurMode(TransfurMode.NONE)
                            .breatheMode(TransfurVariant.BreatheMode.NORMAL)
                            .addAbility(ChangedAddonAbilities.CLAWS)
                            .addAbility(ChangedAddonAbilities.LEAP)
                            .addAbility(ChangedAddonAbilities.DODGE)
                            .addAbility(ChangedAddonAbilities.CUSTOM_INTERACTION)
                            .itemUseMode(UseItemMode.MOUTH)
                            .scares(List.of(Creeper.class)))
                    .nightVision()
                    .tag(LEOPARD_LIKE)
                    .register();

    public static final RegistryObject<TransfurVariant<LatexSnepFeralEntity>> LATEX_SNEP_FERAL_FORM =
            variantSnowLeopardLike("form_latex_snep_feral_form", ChangedAddonEntities.LATEX_FERAL_SNEP)
                    .configure(b -> b
                            .transfurMode(TransfurMode.NONE)
                            .breatheMode(TransfurVariant.BreatheMode.NORMAL)
                            .addAbility(ChangedAddonAbilities.CLAWS)
                            .addAbility(ChangedAddonAbilities.LEAP)
                            .addAbility(ChangedAddonAbilities.DODGE)
                            .addAbility(ChangedAddonAbilities.CUSTOM_INTERACTION)
                            .addAbility(ChangedAddonAbilities.TURN_FERAL_SNEP)
                            .itemUseMode(UseItemMode.MOUTH)
                            .scares(List.of(Creeper.class)))
                    .nightVision()
                    .tag(LEOPARD_LIKE, REMOVED_FROM_RANDOM_VARIANT_FUNCTION)
                    .register();

    public static final RegistryObject<TransfurVariant<LuminarcticLeopardMaleEntity>> LUMINARCTIC_LEOPARD_MALE =
            variantOrganicDigitigrade("form_luminarctic_leopard/male", ChangedAddonEntities.LUMINARCTIC_LEOPARD_MALE)
                    .configure(b -> b
                            .transfurMode(TransfurMode.ABSORPTION)
                            .breatheMode(TransfurVariant.BreatheMode.NORMAL)
                            .abilities(List.of(ChangedAddonAbilities.CLAWS, () -> ChangedAbilities.GRAB_ENTITY_ABILITY.get(), ChangedAddonAbilities.DODGE, ChangedAddonAbilities.LEAP, () -> ChangedAbilities.HYPNOSIS.get(), ChangedAddonAbilities.CUSTOM_INTERACTION))
                            .scares(List.of(Creeper.class)))
                    .nightVision()
                    .nightEyes()
                    .hypnosis()
                    .configure(b -> b.addAbility(ChangedAddonAbilities.CRYSTAL_SHARD_BARRAGE))
                    .tag(CAUSE_FREEZING, CAT_LIKE, REMOVED_FROM_GROUNDED_SYRINGES, REMOVED_FROM_RANDOM_VARIANT_FUNCTION)
                    .register();

    public static final RegistryObject<TransfurVariant<LuminarcticLeopardFemaleEntity>> LUMINARCTIC_LEOPARD_FEMALE =
            variantOrganicDigitigrade("form_luminarctic_leopard/female", ChangedAddonEntities.LUMINARCTIC_LEOPARD_FEMALE)
                    .configure(b -> b
                            .transfurMode(TransfurMode.ABSORPTION)
                            .breatheMode(TransfurVariant.BreatheMode.NORMAL)
                            .abilities(List.of(ChangedAddonAbilities.CLAWS, () -> ChangedAbilities.GRAB_ENTITY_ABILITY.get(), ChangedAddonAbilities.DODGE, ChangedAddonAbilities.LEAP, () -> ChangedAbilities.HYPNOSIS.get(), ChangedAddonAbilities.CUSTOM_INTERACTION))
                            .scares(List.of(Creeper.class)))
                    .nightVision()
                    .nightEyes()
                    .hypnosis()
                    .configure(b -> b.addAbility(ChangedAddonAbilities.CRYSTAL_SHARD_BARRAGE))
                    .tag(CAUSE_FREEZING, CAT_LIKE, REMOVED_FROM_GROUNDED_SYRINGES, REMOVED_FROM_RANDOM_VARIANT_FUNCTION)
                    .register();

    public static final RegistryObject<TransfurVariant<LatexSquidTigerSharkEntity>> LATEX_SQUID_TIGER_SHARK =
            variantLatexDigitigrade("form_latex_squid_tiger_shark", ChangedAddonEntities.LATEX_SQUID_TIGER_SHARK)
                    .configure(b -> b
                            .extraHands()
                            .addAbility(ChangedAbilities.CREATE_INKBALL)
                            .gills()
                            .addAbility(ChangedAbilities.SUMMON_SHARKS))
                    .aquatic()
                    .lamnidae()
                    .backWing()
                    .tag(WOLF_LIKE)
                    .register();

    public static final RegistryObject<TransfurVariant<LuminaraFlowerBeastEntity>> LUMINARA_FLOWER_BEAST =
            variantOrganicDigitigrade("form_luminara_flower_beast", ChangedAddonEntities.LUMINARA_FLOWER_BEAST)
                    .configure(b -> b
                            .addAbility(ChangedAddonAbilities.LUMINARA_FIREBALL)
                            .addAbility(ChangedAddonAbilities.TELEPORT)
                            .addAbility(ChangedAddonAbilities.TELEPORT_DODGE)
                            .addAbility(ChangedAddonAbilities.CUSTOM_INTERACTION)
                            .addAbility(ChangedAddonAbilities.CARRY)
                            .addVariantFeature(ChangedVariantFeatures.FLIGHT, 1)
                            .addVariantFeature(ChangedVariantFeatures.FLIGHT_PASSIVE_GLIDE, 1)
                            .sound(ChangedSounds.TRANSFUR_BY_LATEX.get().getLocation()))
                    .backWing()
                    .tag(ABLE_TO_CARRY, HAS_CLAWS, DRAGON_LIKE, REMOVED_FROM_RANDOM_VARIANT_FUNCTION)
                    .register();

    public static final RegistryObject<TransfurVariant<LatexWhiteSnowLeopardMale>> LATEX_WHITE_SNOW_LEOPARD_MALE =
            variantSnowLeopardLike("form_latex_white_snow_leopard/male", ChangedAddonEntities.LATEX_WHITE_SNOW_LEOPARD_MALE)
                    .configure(b -> b.scares(Creeper.class))
                    .nightVision()
                    .register();

    public static final RegistryObject<TransfurVariant<LatexWhiteSnowLeopardFemale>> LATEX_WHITE_SNOW_LEOPARD_FEMALE =
            variantSnowLeopardLike("form_latex_white_snow_leopard/female", ChangedAddonEntities.LATEX_WHITE_SNOW_LEOPARD_FEMALE)
                    .configure(b -> b.scares(Creeper.class))
                    .nightVision()
                    .configure(TransfurVariant.Builder::absorbing)
                    .register();

    public static final RegistryObject<TransfurVariant<LatexCheetahMale>> LATEX_CHEETAH_MALE =
            variantLatexDigitigrade("form_latex_cheetah/male", ChangedAddonEntities.LATEX_CHEETAH_MALE)
                    .configure(b -> b.scares(Creeper.class))
                    .nightVision()
                    .nightEyes()
                    .tag(CAT_LIKE)
                    .register();

    public static final RegistryObject<TransfurVariant<LatexCheetahFemale>> LATEX_CHEETAH_FEMALE =
            variantLatexDigitigrade("form_latex_cheetah/female", ChangedAddonEntities.LATEX_CHEETAH_FEMALE)
                    .configure(b -> b.scares(Creeper.class))
                    .nightVision()
                    .nightEyes()
                    .configure(TransfurVariant.Builder::absorbing)
                    .tag(CAT_LIKE)
                    .register();

    public static final RegistryObject<TransfurVariant<DarkLatexYufengQueenEntity>> DARK_LATEX_YUFENG_QUEEN =
            variantDarkLatexWolfLike("form_dark_latex_yufeng_queen", ChangedAddonEntities.DARK_LATEX_YUFENG_QUEEN)
                    .configure(b -> b
                            .addVariantFeature(ChangedVariantFeatures.FLIGHT, 1)
                            .addVariantFeature(ChangedVariantFeatures.FLIGHT_PASSIVE_GLIDE, 1)
                            .absorbing()
                            .addAbility(ChangedAbilities.TOGGLE_WAVE_VISION)
                            .addAbility(ChangedAddonAbilities.SUMMON_DL_PUP))
                    .backWing()
                    .register();

    //Partials
    public static final RegistryObject<TransfurVariant<SnowLeopardPartialEntity>> SNOW_LEOPARD_PARTIAL =
            variantSnowLeopardLike("form_latex_snow_leopard_partial", ChangedAddonEntities.SNOW_LEOPARD_PARTIAL)
                    .configure(b -> b
                            .breatheMode(TransfurVariant.BreatheMode.NORMAL)
                            .addAbility(ChangedAddonAbilities.CLAWS)
                            .scares(List.of(Creeper.class)))
                    .nightVision()
                    .register();

    //Bosses
    public static final RegistryObject<TransfurVariant<VoidFoxEntity>> VOID_FOX =
            variantOrganicDigitigrade("form_void_fox", ChangedAddonEntities.VOID_FOX)
                    .configure(b -> b
                            .addAbility(ChangedAddonAbilities.SONAR)
                            .addAbility(ChangedAddonAbilities.DASH)
                            .addAbility(ChangedAddonAbilities.DODGE)
                            .addAbility(ChangedAbilities.TOGGLE_WAVE_VISION))
                    .nightVision()
                    .configure(b -> b.scares(List.of(Creeper.class, Rabbit.class)))
                    .tag(BOSS_VARIANTS, REMOVED_FROM_GROUNDED_SYRINGES, REMOVED_FROM_RANDOM_VARIANT_FUNCTION)
                    .register();

    //Advanced
    public static final RegistryObject<TransfurVariant<AvaliEntity>> AVALI =
            variantOrganicDigitigrade("form_avali", ChangedAddonEntities.AVALI)
                    .configure(b -> b
                            .breatheMode(TransfurVariant.BreatheMode.NORMAL)
                            .addAbility(ChangedAddonAbilities.CUSTOM_INTERACTION)
                            .glide()
                            .transfurMode(TransfurMode.NONE)
                            .scares(List.of()))
                    .nightVision()
                    .armWing()
                    .register();

    public static final RegistryObject<TransfurVariant<AvaliZerGodMasterEntity>> AVALI_ZERGODMASTER =
            variantOrganicDigitigrade("form_avali_zergodmaster", ChangedAddonEntities.AVALI_ZERGODMASTER)
                    .configure(b -> b
                            .breatheMode(TransfurVariant.BreatheMode.NORMAL)
                            .addAbility(ChangedAddonAbilities.CUSTOM_INTERACTION)
                            .glide()
                            .transfurMode(TransfurMode.REPLICATION)
                            .scares(List.of()))
                    .nightVision()
                    .armWing()
                    .register();

    public static final RegistryObject<TransfurVariant<ProtogenEntity>> PROTOGEN =
            variantOrganicDigitigrade("form_protogen", ChangedAddonEntities.PROTOGEN)
                    .nightVision()
                    .nightEyes()
                    .register();

    public static final RegistryObject<TransfurVariant<PrototypeEntity>> PROTOTYPE =
            variantOrganicDigitigrade("form_prototype", ChangedAddonEntities.PROTOTYPE)
                    .nightVision()
                    .nightEyes()
                    .register();

    public static final RegistryObject<TransfurVariant<FemaleLuminaraCrystalBeing>> LUMINARA_CRYSTAL_BEING_FEMALE =
            variantOrganicDigitigrade("form_luminara_crystal_being/female", ChangedAddonEntities.LUMINARA_CRYSTAL_BEING_FEMALE)
                    .register();

    public static final RegistryObject<TransfurVariant<MaleLuminaraCrystalBeing>> LUMINARA_CRYSTAL_BEING_MALE =
            variantOrganicDigitigrade("form_luminara_crystal_being/male", ChangedAddonEntities.LUMINARA_CRYSTAL_BEING_MALE)
                    .register();

    // ============================================================ OCs ============================================================ //
    public static final RegistryObject<TransfurVariant<LatexSnowFoxFoxyasEntity>> FOXYAS =
            variantLatexDigitigrade("form_foxyas", ChangedAddonEntities.LATEX_SNOW_FOX_FOXYAS)
                    .configure(b -> b.addAbility(ChangedAddonAbilities.CLAWS))
                    //.addAbility(ChangedAbilities.GRAB_ENTITY_ABILITY)// Already applied in TFVariant.Builder.<init>
                    .nightVision()
                    .configure(b -> b
                            .transfurMode(TransfurMode.NONE)
                            .scares(List.of(Creeper.class))
                            .sound(ChangedSounds.TRANSFUR_BY_LATEX.get().getLocation()))
                    .register();

    public static final RegistryObject<TransfurVariant<Protogen0senia0Entity>> PROTOGEN_0SENIA0 =
            variantOrganicDigitigrade("form_protogen_0senia0", ChangedAddonEntities.PROTOGEN_0SENIA0)
                    .configure(b -> b
                            .addAbility(ChangedAddonAbilities.CLAWS)
                            .addAbility(ChangedAbilities.GRAB_ENTITY_ABILITY)
                            .addAbility(ChangedAddonAbilities.DASH))
                    .nightVision()
                    .nightEyes()
                    .configure(b -> b
                            .addAbility(ChangedAddonAbilities.SONAR)
                            .transfurMode(TransfurMode.NONE)
                            .scares(List.of(Creeper.class))
                            .sound(ChangedSounds.TRANSFUR_BY_LATEX.get().getLocation()))
                    .tag(HAS_CLAWS)
                    .register();

    public static final RegistryObject<TransfurVariant<LatexKaylaSharkEntity>> LATEX_KAYLA_SHARK =
            variantLatexDigitigrade("form_latex_kayla_shark", ChangedAddonEntities.LATEX_KAYLA_SHARK)
                    .nightVision()
                    .aquatic()
                    .configure(b -> b
                            .addAbility(ChangedAddonAbilities.CUSTOM_INTERACTION)
                            .addAbility(ChangedAddonAbilities.CLAWS)
                            .addAbility(ChangedAddonAbilities.LEAP)
                            .addAbility(ChangedAbilities.HYPNOSIS)
                            .gills())
                    .tag(HAS_CLAWS)
                    .register();

    public static final RegistryObject<TransfurVariant<WolfyEntity>> WOLFY =
            variantDarkLatexWolfLike("form_wolfy", ChangedAddonEntities.WOLFY)
                    .configure(b -> b
                            .breatheMode(TransfurVariant.BreatheMode.NORMAL)
                            .transfurMode(TransfurMode.NONE)
                            .scares(List.of()))
                    .nightVision()
                    .configure(b -> b.addAbility(ChangedAddonAbilities.COUNTER_DODGE))
                    .tag(HAS_SPECIAL_DIET)
                    .register();

    public static final RegistryObject<TransfurVariant<ReynEntity>> REYN =
            variantOrganicDigitigrade("form_reyn", ChangedAddonEntities.REYN)
                    .configure(b -> b
                            .breatheMode(TransfurVariant.BreatheMode.NORMAL)
                            .scares(List.of()))
                    .nightEyes()
                    .tag(HAS_NO_DIET, REMOVED_FROM_RANDOM_VARIANT_FUNCTION)
                    .register();

    public static final RegistryObject<TransfurVariant<LynxEntity>> LYNX =
            variantOrganicDigitigrade("form_lynx", ChangedAddonEntities.LYNX)
                    .configure(b -> b
                            .addAbility(ChangedAddonAbilities.LEAP)
                            .addAbility(ChangedAddonAbilities.CLAWS)
                            .breatheMode(TransfurVariant.BreatheMode.NORMAL)
                            .scares(List.of(Creeper.class)))
                    .nightEyes()
                    .tag(CAT_LIKE, LEOPARD_LIKE)
                    .register();

    public static final RegistryObject<TransfurVariant<FengQIWolfEntity>> FENGQI_WOLF =
            variantOrganicDigitigrade("form_fengqi_wolf", ChangedAddonEntities.FENGQI_WOLF)
                    .configure(b -> b
                            .breatheMode(TransfurVariant.BreatheMode.NORMAL)
                            .addAbility(ChangedAddonAbilities.CLAWS)
                            .scares(List.of(Rabbit.class)))
                    .nightVision()
                    .tag(HAS_CLAWS, REMOVED_FROM_RANDOM_VARIANT_FUNCTION)
                    .register();

    public static final RegistryObject<TransfurVariant<LatexBorderCollieEntity>> LATEX_BORDER_COLLIE =
            variantLatexDigitigrade("form_latex_border_collie", ChangedAddonEntities.LATEX_BORDER_COLLIE)
                    .configure(b -> b.breatheMode(TransfurVariant.BreatheMode.NORMAL))
                    .register();

    public static final RegistryObject<TransfurVariant<BunyEntity>> BUNY =
            variantOrganicDigitigrade("form_buny", ChangedAddonEntities.BUNY)
                    .configure(b -> b.scares(List.of()))
                    .register();

    public static final RegistryObject<TransfurVariant<BagelEntity>> BAGEL =
            variantOrganicDigitigrade("form_bagel", ChangedAddonEntities.BAGEL)
                    .nightVision()
                    .configure(b -> b.scares(Rabbit.class))
                    .register();

    public static final RegistryObject<TransfurVariant<HaydenFennecFoxEntity>> HAYDEN_FENNEC_FOX =
            variantOrganicDigitigrade("form_hayden_fennec_fox", ChangedAddonEntities.HAYDEN_FENNEC_FOX)
                    .configure(b -> b.addAbility(ChangedAddonAbilities.ADVANCED_HEARING))
                    .nightVision()
                    .configure(b -> b.scares(Rabbit.class))
                    .tag(HAS_SWEET_DIET)
                    .register();

    public static final RegistryObject<TransfurVariant<CrystalGasCatMaleEntity>> HIMALAYAN_CRYSTAL_GAS_CAT_MALE =
            variantOrganicDigitigrade("form_himalayan_crystal_gas_cat/male", ChangedAddonEntities.CRYSTAL_GAS_CAT_MALE)
                    .configure(b -> b.addAbility(ChangedAddonAbilities.CLAWS))
                    .nightVision()
                    .nightEyes()
                    .configure(b -> b.scares(List.of(Creeper.class, Rabbit.class)))
                    .register();

    public static final RegistryObject<TransfurVariant<CrystalGasCatFemaleEntity>> HIMALAYAN_CRYSTAL_GAS_CAT_FEMALE =
            variantOrganicDigitigrade("form_himalayan_crystal_gas_cat/female", ChangedAddonEntities.CRYSTAL_GAS_CAT_FEMALE)
                    .configure(b -> b.addAbility(ChangedAddonAbilities.CLAWS))
                    .nightVision()
                    .nightEyes()
                    .configure(b -> b.scares(List.of(Creeper.class, Rabbit.class)))
                    .register();

    public static final RegistryObject<TransfurVariant<BlueLizard>> BLUE_LIZARD =
            variantOrganicDigitigrade("form_blue_lizard", ChangedAddonEntities.BLUE_LIZARD)
                    .configure(b -> b
                            .addAbility(ChangedAddonAbilities.APPLY_REGENERATION_PASSIVE)
                            .addAbility(ChangedAddonAbilities.DODGE)
                            .sound(ChangedSounds.TRANSFUR_BY_LATEX.get().getLocation()))
                    .nightVision()
                    .tag(HAS_CANINE_DIET)
                    .register();

    public static final RegistryObject<TransfurVariant<MongooseEntity>> MONGOOSE =
            variantOrganicDigitigrade("form_latex_mongoose", ChangedAddonEntities.MONGOOSE)
                    .configure(b -> b.sound(ChangedSounds.TRANSFUR_BY_LATEX.get().getLocation()))
                    .register();

    public static final RegistryObject<TransfurVariant<PinkCyanSkunkEntity>> PINK_CYAN_SKUNK =
            variantOrganicDigitigrade("form_pink_cyan_skunk", ChangedAddonEntities.PINK_CYAN_SKUNK)
                    .configure(b -> b.sound(ChangedSounds.TRANSFUR_BY_LATEX.get().getLocation()))
                    .register();

    public static final RegistryObject<TransfurVariant<LatexWindCatMaleEntity>> LATEX_WIND_CAT_MALE =
            variantSnowLeopardLike("form_latex_wind_cat/male", ChangedAddonEntities.LATEX_WIND_CAT_MALE)
                    .configure(b -> b
                            .scares(Creeper.class)
                            .extraJumps(2))
                    .nightVision()
                    .configure(b -> b
                            .addAbility(ChangedAddonAbilities.LEAP)
                            .addAbility(ChangedAddonAbilities.WIND_CONTROL)
                            .addAbility(ChangedAddonAbilities.WIND_PASSIVE))
                    .register();

    public static final RegistryObject<TransfurVariant<LatexWindCatFemaleEntity>> LATEX_WIND_CAT_FEMALE =
            variantSnowLeopardLike("form_latex_wind_cat/female", ChangedAddonEntities.LATEX_WIND_CAT_FEMALE)
                    .configure(b -> b
                            .scares(Creeper.class)
                            .extraJumps(2))
                    .nightVision()
                    .configure(b -> b
                            .addAbility(ChangedAddonAbilities.LEAP)
                            .addAbility(ChangedAddonAbilities.WIND_CONTROL)
                            .addAbility(ChangedAddonAbilities.WIND_PASSIVE))
                    .register();

    public static final RegistryObject<TransfurVariant<BorealisMaleEntity>> BOREALIS_MALE =
            variantOrganicDigitigrade("form_borealis/male", ChangedAddonEntities.BOREALIS_MALE)
                    .configure(b -> b
                            .addAbility(ChangedAbilities.GRAB_ENTITY_ABILITY)
                            .addAbility(ChangedAddonAbilities.CARRY)
                            .addAbility(ChangedAddonAbilities.CLAWS)
                            .addAbility(ChangedAddonAbilities.DODGE)
                            .addAbility(ChangedAddonAbilities.LEAP))
                    .nightVision()
                    .configure(b -> b
                            .addAbility(ChangedAbilities.SWITCH_GENDER)
                            .scares(List.of(Creeper.class))
                            .sound(ChangedSounds.TRANSFUR_BY_LATEX.get().getLocation()))
                    .tag(LEOPARD_LIKE)
                    .register();

    public static final RegistryObject<TransfurVariant<BorealisFemaleEntity>> BOREALIS_FEMALE =
            variantOrganicDigitigrade("form_borealis/female", ChangedAddonEntities.BOREALIS_FEMALE)
                    .configure(b -> b
                            .addAbility(ChangedAbilities.GRAB_ENTITY_ABILITY)
                            .addAbility(ChangedAddonAbilities.CARRY)
                            .addAbility(ChangedAddonAbilities.CLAWS)
                            .addAbility(ChangedAddonAbilities.DODGE)
                            .addAbility(ChangedAddonAbilities.LEAP))
                    .nightVision()
                    .configure(b -> b
                            .addAbility(ChangedAbilities.SWITCH_GENDER)
                            .scares(List.of(Creeper.class))
                            .sound(ChangedSounds.TRANSFUR_BY_LATEX.get().getLocation()))
                    .tag(LEOPARD_LIKE)
                    .register();

    public static final RegistryObject<TransfurVariant<PhoenixFoxHybridEntity>> PHOENIX_FOX_HYBRID =
            variantOrganicDigitigrade("form_phoenix_fox_hybrid", ChangedAddonEntities.PHOENIX_FOX_HYBRID)
                    .nightVision()
                    .addAbility(ChangedAddonAbilities.PYRO_ABILITY)
                    .configure(b -> b.addVariantFeature(ChangedVariantFeatures.FLIGHT_PASSIVE_GLIDE, 0))
                    .configure(b -> b.addAbility(ChangedAbilities.GRAB_ENTITY_ABILITY))
                    .backWing()
                    .tag(() -> ChangedAddonTags.TransfurVariants.PHOENIX_FOX_HYBRID)
                    .register();

    // ======================================================== Experiments ======================================================== //
    public static final RegistryObject<TransfurVariant<Exp1MaleEntity>> EXP1_MALE =
            variantLatexDigitigrade("form_exp1/male", ChangedAddonEntities.EXP_1_MALE)
                    .nightVision()
                    .configure(b -> b
                            .extraJumps(2)
                            .addAbility(ChangedAddonAbilities.PSYCHIC_PULSE)
                            .addAbility(ChangedAddonAbilities.PSYCHIC_HOLD)
                            .addAbility(ChangedAddonAbilities.PSYCHIC_GRAB)
                            .addAbility(ChangedAbilities.SWITCH_GENDER)
                            .transfurMode(TransfurMode.NONE))
                    .tag(FOX_LIKE)
                    .register();

    public static final RegistryObject<TransfurVariant<Exp1FemaleEntity>> EXP1_FEMALE =
            variantLatexDigitigrade("form_exp1/female", ChangedAddonEntities.EXP_1_FEMALE)
                    .nightVision()
                    .configure(b -> b
                            .extraJumps(2)
                            .addAbility(ChangedAddonAbilities.PSYCHIC_PULSE)
                            .addAbility(ChangedAddonAbilities.PSYCHIC_HOLD)
                            .addAbility(ChangedAddonAbilities.PSYCHIC_GRAB)
                            .addAbility(ChangedAbilities.SWITCH_GENDER)
                            .transfurMode(TransfurMode.NONE))
                    .tag(FOX_LIKE)
                    .register();

    public static final RegistryObject<TransfurVariant<Exp2MaleEntity>> EXP2_MALE =
            variantSnowLeopardLike("form_exp2/male", ChangedAddonEntities.EXP_2_MALE)
                    .configure(b -> b
                            .transfurMode(TransfurMode.REPLICATION)
                            .breatheMode(TransfurVariant.BreatheMode.NORMAL)
                            .addAbility(ChangedAbilities.SWITCH_GENDER)
                            .addAbility(ChangedAddonAbilities.DODGE)
                            .addAbility(ChangedAddonAbilities.CARRY)
                            .addAbility(ChangedAddonAbilities.CLAWS)
                            .addAbility(ChangedAddonAbilities.UNFUSE)
                            .scares(List.of(Creeper.class)))
                    .nightVision()
                    .tag(LEOPARD_LIKE)
                    .register();

    public static final RegistryObject<TransfurVariant<Exp2FemaleEntity>> EXP2_FEMALE =
            variantSnowLeopardLike("form_exp2/female", ChangedAddonEntities.EXP_2_FEMALE)
                    .configure(b -> b
                            .transfurMode(TransfurMode.ABSORPTION)
                            .breatheMode(TransfurVariant.BreatheMode.NORMAL)
                            .addAbility(ChangedAbilities.SWITCH_GENDER)
                            .addAbility(ChangedAddonAbilities.DODGE)
                            .addAbility(ChangedAddonAbilities.CARRY)
                            .addAbility(ChangedAddonAbilities.CLAWS)
                            .addAbility(ChangedAddonAbilities.UNFUSE)
                            .scares(List.of(Creeper.class)))
                    .nightVision()
                    .tag(LEOPARD_LIKE)
                    .register();

    public static final RegistryObject<TransfurVariant<Exp6Entity>> EXP6 =
            variantSnowLeopardLike("form_exp6", ChangedAddonEntities.EXP_6)
                    .configure(b -> b
                            .abilities(List.of(ChangedAddonAbilities.CARRY, ChangedAddonAbilities.DISSOLVE, ChangedAddonAbilities.CLAWS, () -> ChangedAbilities.GRAB_ENTITY_ABILITY.get()))
                            .scares(List.of(Creeper.class))
                            .transfurMode(TransfurMode.ABSORPTION))
                    .nightVision()
                    .tag(ABLE_TO_CARRY, LEOPARD_LIKE, HAS_SPECIAL_DIET)
                    .register();

    public static final RegistryObject<TransfurVariant<Experiment009Entity>> EXPERIMENT_009 =
            variantSnowLeopardLike("form_experiment009", ChangedAddonEntities.EXPERIMENT_009)
                    .configure(b -> b
                            .abilities(List.of(
                                    ChangedAddonAbilities.THUNDERBOLT,
                                    ChangedAddonAbilities.THUNDER_PATH,
                                    ChangedAddonAbilities.SHOCKWAVE,
                                    ChangedAddonAbilities.CUSTOM_INTERACTION))
                            .transfurMode(TransfurMode.ABSORPTION))
                    .nightVision()
                    .tag(GLOWING_VARIANTS, FOX_LIKE, HAS_SWEET_DIET, BOSS_VARIANTS, REMOVED_FROM_GROUNDED_SYRINGES, REMOVED_FROM_RANDOM_VARIANT_FUNCTION)
                    .register();

    public static final RegistryObject<TransfurVariant<Experiment10Entity>> EXPERIMENT_10 =
            variantSnowLeopardLike("form_experiment_10", ChangedAddonEntities.EXPERIMENT_10)
                    .configure(b -> b
                            .abilities(List.of(
                                    ChangedAddonAbilities.WITHER_WAVE,
                                    ChangedAddonAbilities.WITHER_GRENADE,
                                    () -> ChangedAbilities.HYPNOSIS.get(),
                                    ChangedAddonAbilities.CLAWS,
                                    ChangedAddonAbilities.LEAP,
                                    ChangedAddonAbilities.CUSTOM_INTERACTION))
                            .transfurMode(TransfurMode.ABSORPTION)
                            .scares(List.of(EnderMan.class,
                                    WitherSkeleton.class,
                                    Creeper.class,
                                    AbstractGolem.class,
                                    Piglin.class,
                                    PiglinBrute.class)))
                    .nightVision()
                    .hypnosis()
                    .tag(GLOWING_VARIANTS, CAT_LIKE, BOSS_VARIANTS, REMOVED_FROM_GROUNDED_SYRINGES, REMOVED_FROM_RANDOM_VARIANT_FUNCTION)
                    .register();

    // ======================================================= Boss Transfurs ======================================================= //
    public static final RegistryObject<TransfurVariant<Experiment009BossEntity>> EXPERIMENT_009_BOSS =
            variantSnowLeopardLike("form_experiment009_boss", ChangedAddonEntities.EXPERIMENT_009_BOSS)
                    .configure(b -> b
                            .abilities(List.of(
                                    ChangedAddonAbilities.THUNDERBOLT,
                                    ChangedAddonAbilities.THUNDER_PATH,
                                    ChangedAddonAbilities.SHOCKWAVE,
                                    ChangedAddonAbilities.DODGE,
                                    ChangedAddonAbilities.CUSTOM_INTERACTION))
                            .transfurMode(TransfurMode.ABSORPTION)
                            .scares(List.of(
                                    Zombie.class,
                                    WitherSkeleton.class,
                                    AbstractVillager.class,
                                    Skeleton.class,
                                    AbstractGolem.class)))
                    .nightVision()
                    .bossOf(EXPERIMENT_009)
                    .tag(GLOWING_VARIANTS, FOX_LIKE, HAS_SWEET_DIET, BOSS_VARIANTS, REMOVED_FROM_GROUNDED_SYRINGES, REMOVED_FROM_RANDOM_VARIANT_FUNCTION)
                    .register();

    public static final RegistryObject<TransfurVariant<Experiment10BossEntity>> EXPERIMENT_10_BOSS =
            variantSnowLeopardLike("form_experiment_10_boss", ChangedAddonEntities.EXPERIMENT_10_BOSS)
                    .configure(b -> b
                            .abilities(List.of(
                                    ChangedAddonAbilities.WITHER_WAVE,
                                    ChangedAddonAbilities.WITHER_GRENADE,
                                    () -> ChangedAbilities.HYPNOSIS.get(),
                                    ChangedAddonAbilities.CLAWS,
                                    ChangedAddonAbilities.LEAP,
                                    ChangedAddonAbilities.CUSTOM_INTERACTION))
                            .transfurMode(TransfurMode.ABSORPTION)
                            .scares(List.of(
                                    EnderMan.class,
                                    WitherSkeleton.class,
                                    Creeper.class,
                                    AbstractGolem.class,
                                    Piglin.class,
                                    PiglinBrute.class)))
                    .nightVision()
                    .hypnosis()
                    .bossOf(EXPERIMENT_10)
                    .tag(GLOWING_VARIANTS, BOSS_VARIANTS, REMOVED_FROM_GROUNDED_SYRINGES, REMOVED_FROM_RANDOM_VARIANT_FUNCTION)
                    .register();

    public static final List<Supplier<TransfurVariant<?>>> humanForms = List.of(ChangedTransfurVariants.LATEX_HUMAN::get);

    //@Annotation: Dazed Maybe is of .faction(LatexType.WHITE_LATEX)
    private static List<TransfurVariant<?>> REMOVED_VARS;
    private static List<TransfurVariant<?>> REMOVED_FROM_SYRINGES;

    // Utils
    private static List<TransfurVariant<?>> BOSS_VARS;
    private static Map<TransfurVariant<?>, TransfurVariant<?>> BOSS_VARS_MAP;

    public static boolean isAquatic(TransfurVariantInstance<?> variantInstance) {
        ChangedEntity entity = variantInstance.getChangedEntity();
        TransfurVariant<?> variant = variantInstance.getParent();
        return entity instanceof AquaticEntity ||
                variant.is(ChangedAddonTags.TransfurVariants.SHARK_LIKE) ||
                variant.is(ChangedAddonTags.TransfurVariants.AQUATIC_LIKE) ||
                variant.is(ChangedAddonTags.TransfurVariants.HAS_AQUATIC_DIET);
    }

    public static List<TransfurVariant<?>> getRemovedVariantsList(Level level) {
        if (REMOVED_VARS == null) {

            HashSet<TransfurVariant<?>> variants = new HashSet<>(
                    TagKeyUtil.getTagContents(level,
                            ChangedAddonTags.TransfurVariants.REMOVED_FROM_RANDOM_VARIANT_FUNCTION).toList()
            );
            variants.addAll(getHardCodedRemovedVariantsList());

            REMOVED_VARS = variants.stream().toList();
        }
        return REMOVED_VARS;
    }

    /**
     * Fallback for when the datapack tag is missing or overridden: derived from the variants declared with that tag.
     */
    public static List<TransfurVariant<?>> getHardCodedRemovedVariantsList() {
        return VARIANTS.members(ChangedAddonTags.TransfurVariants.REMOVED_FROM_RANDOM_VARIANT_FUNCTION);
    }

    public static List<TransfurVariant<?>> getVariantsRemovedFromSyringes(Level level) {
        if (REMOVED_FROM_SYRINGES == null) {
            REMOVED_FROM_SYRINGES = TagKeyUtil.getTagContents(level, ChangedAddonTags.TransfurVariants.REMOVED_FROM_GROUNDED_SYRINGES).toList();
        }
        return REMOVED_FROM_SYRINGES;
    }

    public static List<TransfurVariant<?>> getBossVariants(Level level) {
        if (BOSS_VARS == null) {
            BOSS_VARS = TagKeyUtil.getTagContents(level, ChangedAddonTags.TransfurVariants.BOSS_VARIANTS).toList();
        }
        return BOSS_VARS;
    }

    /**
     * Base variant -> boss version, declared with {@code .bossOf(...)} on the boss registration.
     */
    public static Map<TransfurVariant<?>, TransfurVariant<?>> bossVariantsMap() {
        if (BOSS_VARS_MAP == null) {
            BOSS_VARS_MAP = VARIANTS.bossVersions();
        }
        return BOSS_VARS_MAP;
    }

    public static boolean isBossVariant(TransfurVariant<?> transfurVariant) {
        return bossVariantsMap().containsValue(transfurVariant) || transfurVariant.is(ChangedAddonTags.TransfurVariants.BOSS_VARIANTS);
    }

    public static TransfurVariant<?> getBossVersionOf(TransfurVariant<?> transfurVariant) {
        TransfurVariant<?> variant = bossVariantsMap().get(transfurVariant);
        return variant != null ? variant : transfurVariant;
    }

    @Nullable
    public static List<Component> getOcVariantComponent(TransfurVariant<?> transfurVariant) {
        return OCS.get().get(transfurVariant);
    }

    @NotNull
    public static List<Component> getVariantComponentIfAny(TransfurVariant<?> transfurVariant, Level level) {
        if (isVariantOC(transfurVariant, level)) {
            if (ChangedEntities.getCachedEntity(level, transfurVariant.getEntityType()) instanceof IOriginalCharacterEntity iOriginalCharacterEntity) {
                return Objects.requireNonNullElse(iOriginalCharacterEntity.getOcVariantComponents(), List.of());
            }
            return Objects.requireNonNullElse(OCS.get().get(transfurVariant), List.of());
        }
        return List.of();
    }


    public static boolean isVariantOC(TransfurVariant<?> transfurVariant, @Nullable Level level) {
        ChangedEntity cachedEntity = ChangedEntities.getCachedEntity(level, transfurVariant.getEntityType());
        if (level != null && cachedEntity instanceof PatronOC) {
            return true;
        } else if (level != null && cachedEntity instanceof IOriginalCharacterEntity) {
            return true;
        } else return OCS.get().containsKey(transfurVariant);
    }

    public static boolean isVariantOC(ResourceLocation transfurVariantID, @Nullable Level level) {
        TransfurVariant<?> variantFromID = ChangedRegistry.TRANSFUR_VARIANT.get()
                .getValue(transfurVariantID);
        if (variantFromID != null) {
            return isVariantOC(variantFromID, level);
        }
        return false;
    }

    public static List<TransfurVariant<?>> getHumanForms() {
        return new ArrayList<>(humanForms.stream().map(Supplier::get).toList());
    }

    // WHY THE F### isn't this working before?. IS A STATIC FINAL JAVA!.. IS SUPPOSED TO LOAD IN THE START-UP AHHHHHHHHHHHHHHHHHHHHHHHHHHHH
    // I HAD TO F###ING ADD THE ANNOTATION FOR IT TO WORK!!!!!
    @Mod.EventBusSubscriber
    public static class Gendered {
        public static final GenderedPair<PuroKindMaleEntity, PuroKindFemaleEntity> PURO_KIND = registerPair(PURO_KIND_MALE, PURO_KIND_FEMALE);
        public static final GenderedPair<BioSynthSnowLeopardMaleEntity, BioSynthSnowLeopardFemaleEntity> ORGANIC_SNOW_LEOPARD = registerPair(BIOSYNTH_SNOW_LEOPARD_MALE, BIOSYNTH_SNOW_LEOPARD_FEMALE);
        public static final GenderedPair<LatexSnowFoxMaleEntity, LatexSnowFoxFemaleEntity> LATEX_SNOW_FOX = registerPair(LATEX_SNOW_FOX_MALE, LATEX_SNOW_FOX_FEMALE);
        public static final GenderedPair<Exp1MaleEntity, Exp1FemaleEntity> EXP1 = registerPair(EXP1_MALE, EXP1_FEMALE);
        public static final GenderedPair<Exp2MaleEntity, Exp2FemaleEntity> EXP2 = registerPair(EXP2_MALE, EXP2_FEMALE);
        public static final GenderedPair<LuminarcticLeopardMaleEntity, LuminarcticLeopardFemaleEntity> LUMINARCTIC_LEOPARDS = registerPair(LUMINARCTIC_LEOPARD_MALE, LUMINARCTIC_LEOPARD_FEMALE);
        public static final GenderedPair<LatexWhiteSnowLeopardMale, LatexWhiteSnowLeopardFemale> WHITE_SNOW_LEOPARDS = registerPair(LATEX_WHITE_SNOW_LEOPARD_MALE, LATEX_WHITE_SNOW_LEOPARD_FEMALE);
        public static final GenderedPair<LatexWindCatMaleEntity, LatexWindCatFemaleEntity> WIND_CATS = registerPair(LATEX_WIND_CAT_MALE, LATEX_WIND_CAT_FEMALE);
        public static final GenderedPair<CrystalGasCatMaleEntity, CrystalGasCatFemaleEntity> HIMALAYAN_CRYSTAL_GAS_CAT = registerPair(HIMALAYAN_CRYSTAL_GAS_CAT_MALE, HIMALAYAN_CRYSTAL_GAS_CAT_FEMALE);
        public static final GenderedPair<LatexKitsuneMaleEntity, LatexKitsuneFemaleEntity> KITSUNES = registerPair(LATEX_KITSUNE_MALE, LATEX_KITSUNE_FEMALE);
        public static final GenderedPair<BorealisMaleEntity, BorealisFemaleEntity> BOREALIS = registerPair(BOREALIS_MALE, BOREALIS_FEMALE);
        public static final GenderedPair<MaleLuminaraCrystalBeing, FemaleLuminaraCrystalBeing> LUMINARA_CRYSTAL_BEINGS = registerPair(LUMINARA_CRYSTAL_BEING_MALE, LUMINARA_CRYSTAL_BEING_FEMALE);
    }
}