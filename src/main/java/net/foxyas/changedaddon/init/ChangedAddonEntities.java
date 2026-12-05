package net.foxyas.changedaddon.init;

import com.mojang.datafixers.util.Pair;
import net.foxyas.changedaddon.ChangedAddonMod;
import net.foxyas.changedaddon.entity.advanced.*;
import net.foxyas.changedaddon.entity.bosses.*;
import net.foxyas.changedaddon.entity.partials.SnowLeopardPartialEntity;
import net.foxyas.changedaddon.entity.projectile.*;
import net.foxyas.changedaddon.entity.simple.*;
import net.foxyas.changedaddon.util.EntityRegistrar;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.function.Supplier;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD)
public class ChangedAddonEntities {

    // Order matters: REGISTRY -> ENTITIES -> everything that registers something.
    public static final DeferredRegister<EntityType<?>> REGISTRY = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ChangedAddonMod.MODID);
    private static final EntityRegistrar ENTITIES = new EntityRegistrar(REGISTRY);

    // ========================================================== Groups =========================================================== //
    private static final String PROTOGENS = "protogens";
    private static final String NO_EXOSKELETON = "no_exoskeleton";

    // ========================================================== Datagen ========================================================== //
    public static final List<Supplier<EntityType<?>>> LatexEntities = ENTITIES.latexEntities();
    public static final List<Supplier<EntityType<?>>> LatexEntitiesThatCanUseAccessories = ENTITIES.accessoryEntities();
    public static final List<Pair<Supplier<EntityType<? extends LivingEntity>>, Supplier<AttributeSupplier.Builder>>> EntitiesWithDefaultAttributes = ENTITIES.attributeEntries();
    public static final List<Pair<Supplier<EntityType<?>>, Supplier<LootTable.Builder>>> EntitiesWithLoot = ENTITIES.lootEntries();

    public static @NotNull List<EntityType<?>> canUseAccessories() {
        return getAddonHumanoidsChangedEntities();
    }

    public static @NotNull List<EntityType<?>> canUseExoskeleton() {
        List<EntityType<?>> entityTypes = getAddonHumanoidsChangedEntities();
        entityTypes.removeAll(ENTITIES.group(NO_EXOSKELETON));
        return entityTypes;
    }

    public static @NotNull List<EntityType<?>> getProtogensEntities() {
        return ENTITIES.group(PROTOGENS);
    }

    @Contract(" -> new")
    public static @NotNull List<EntityType<?>> getAddonHumanoidsChangedEntities() {
        return EntityRegistrar.resolveSorted(LatexEntitiesThatCanUseAccessories);
    }
    // ========================================================== /Datagen ========================================================= //

    // Shorthands so declarations below stay readable.
    private static <T extends LivingEntity> EntityRegistrar.Entry<T> latex(String name, Class<T> type, EntityType.EntityFactory<T> factory) {
        return ENTITIES.latex(name, type, factory);
    }

    private static <T extends LivingEntity> EntityRegistrar.Entry<T> organic(String name, Class<T> type, EntityType.EntityFactory<T> factory) {
        return ENTITIES.organic(name, type, factory);
    }

    private static <T extends LivingEntity> EntityRegistrar.Entry<T> latex(String name, EntityType.EntityFactory<T> factory) {
        return ENTITIES.latex(name, factory);
    }

    private static <T extends LivingEntity> EntityRegistrar.Entry<T> organic(String name, EntityType.EntityFactory<T> factory) {
        return ENTITIES.organic(name, factory);
    }

    private static <T extends Entity> RegistryObject<EntityType<T>> register(String name, EntityType.Builder<T> builder) {
        return ENTITIES.simple(name, builder);
    }

    // --- PROJECTILES ---
    public static final RegistryObject<EntityType<VoidFoxParticleProjectile>> PARTICLE_PROJECTILE = register("particle_projectile",
            EntityType.Builder.<VoidFoxParticleProjectile>of(VoidFoxParticleProjectile::new, MobCategory.MISC)
                    .setShouldReceiveVelocityUpdates(true)
                    .clientTrackingRange(64)
                    .updateInterval(1)
                    .sized(0.25F, 0.25F));

    public static final RegistryObject<EntityType<WitherParticleProjectile>> WITHER_PARTICLE_PROJECTILE = register("wither_particle_projectile",
            EntityType.Builder.of(WitherParticleProjectile::new, MobCategory.MISC)
                    .setShouldReceiveVelocityUpdates(true)
                    .clientTrackingRange(64)
                    .updateInterval(1)
                    .sized(0.25F, 0.25F));

    public static final RegistryObject<EntityType<LuminarCrystalSpearProjectile>> LUMINAR_CRYSTAL_SPEAR = register("luminar_crystal_spear",
            EntityType.Builder.<LuminarCrystalSpearProjectile>of(LuminarCrystalSpearProjectile::new, MobCategory.MISC)
                    .setCustomClientFactory(LuminarCrystalSpearProjectile::new)
                    .setShouldReceiveVelocityUpdates(true)
                    .setTrackingRange(64)
                    .setUpdateInterval(1)
                    .sized(0.5f, 0.5f));

    public static final RegistryObject<EntityType<LuminarCrystalShardProjectile>> LUMINAR_CRYSTAL_SHARD = register("luminar_crystal_shard",
            EntityType.Builder.<LuminarCrystalShardProjectile>of(LuminarCrystalShardProjectile::new, MobCategory.MISC)
                    .sized(0.5f, 0.5f));

    // --- CHANGED ENTITIES ---
    public static final RegistryObject<EntityType<LatexSnowFoxMaleEntity>> LATEX_SNOW_FOX_MALE =
            latex("latex_snow_fox_male", LatexSnowFoxMaleEntity.class, LatexSnowFoxMaleEntity::new)
                    .clientFactory(LatexSnowFoxMaleEntity::new)
                    .attributes(LatexSnowFoxMaleEntity::createAttributes)
                    .register();

    public static final RegistryObject<EntityType<LatexSnowFoxFemaleEntity>> LATEX_SNOW_FOX_FEMALE =
            latex("latex_snow_fox_female", LatexSnowFoxFemaleEntity.class, LatexSnowFoxFemaleEntity::new)
                    .clientFactory(LatexSnowFoxFemaleEntity::new)
                    .attributes(LatexSnowFoxFemaleEntity::createAttributes)
                    .register();

    public static final RegistryObject<EntityType<WhiteFoxEntity>> WHITE_FOX =
            organic("white_fox", WhiteFoxEntity.class, WhiteFoxEntity::new)
                    .clientFactory(WhiteFoxEntity::new)
                    .attributes(WhiteFoxEntity::createAttributes)
                    .register();

    public static final RegistryObject<EntityType<DazedLatexEntity>> DAZED_LATEX =
            latex("latex_dazed", DazedLatexEntity.class, DazedLatexEntity::new)
                    .vanillaTracking()
                    .attributes(DazedLatexEntity::createAttributes)
                    .register();

    public static final RegistryObject<EntityType<BuffDazedLatexEntity>> BUFF_DAZED_LATEX =
            latex("buff_latex_dazed", BuffDazedLatexEntity.class, BuffDazedLatexEntity::new)
                    .vanillaTracking()
                    .loot(BuffDazedLatexEntity::getLoot)
                    .attributes(BuffDazedLatexEntity::createAttributes)
                    .register();

    public static final RegistryObject<EntityType<PuroKindMaleEntity>> PURO_KIND_MALE =
            latex("puro_kind_male", PuroKindMaleEntity.class, PuroKindMaleEntity::new)
                    .clientFactory(PuroKindMaleEntity::new)
                    .attributes(PuroKindMaleEntity::createAttributes)
                    .register();

    public static final RegistryObject<EntityType<PuroKindFemaleEntity>> PURO_KIND_FEMALE =
            latex("puro_kind_female", PuroKindFemaleEntity.class, PuroKindFemaleEntity::new)
                    .clientFactory(PuroKindFemaleEntity::new)
                    .attributes(PuroKindFemaleEntity::createAttributes)
                    .register();

    public static final RegistryObject<EntityType<BioSynthSnowLeopardFemaleEntity>> BIOSYNTH_SNOW_LEOPARD_FEMALE =
            latex("biosynth_snow_leopard_female", BioSynthSnowLeopardFemaleEntity.class, BioSynthSnowLeopardFemaleEntity::new)
                    .clientFactory(BioSynthSnowLeopardFemaleEntity::new)
                    .attributes(BioSynthSnowLeopardFemaleEntity::createAttributes)
                    .register();

    public static final RegistryObject<EntityType<BioSynthSnowLeopardMaleEntity>> BIOSYNTH_SNOW_LEOPARD_MALE =
            latex("biosynth_snow_leopard_male", BioSynthSnowLeopardMaleEntity.class, BioSynthSnowLeopardMaleEntity::new)
                    .clientFactory(BioSynthSnowLeopardMaleEntity::new)
                    .attributes(BioSynthSnowLeopardMaleEntity::createAttributes)
                    .register();

    public static final RegistryObject<EntityType<MirrorWhiteTigerEntity>> MIRROR_WHITE_TIGER =
            organic("mirror_white_tiger", MirrorWhiteTigerEntity.class, MirrorWhiteTigerEntity::new)
                    .clientFactory(MirrorWhiteTigerEntity::new)
                    .attributes(MirrorWhiteTigerEntity::createAttributes)
                    .register();

    public static final RegistryObject<EntityType<Exp1MaleEntity>> EXP_1_MALE =
            latex("exp_1_male", Exp1MaleEntity.class, Exp1MaleEntity::new)
                    .clientFactory(Exp1MaleEntity::new)
                    .attributes(Exp1MaleEntity::createAttributes)
                    .register();

    public static final RegistryObject<EntityType<Exp1FemaleEntity>> EXP_1_FEMALE =
            latex("exp_1_female", Exp1FemaleEntity.class, Exp1FemaleEntity::new)
                    .clientFactory(Exp1FemaleEntity::new)
                    .attributes(Exp1FemaleEntity::createAttributes)
                    .register();

    public static final RegistryObject<EntityType<Exp2MaleEntity>> EXP_2_MALE =
            latex("exp_2_male", Exp2MaleEntity.class, Exp2MaleEntity::new)
                    .clientFactory(Exp2MaleEntity::new)
                    .attributes(Exp2MaleEntity::createAttributes)
                    .register();

    public static final RegistryObject<EntityType<Exp2FemaleEntity>> EXP_2_FEMALE =
            latex("exp_2_female", Exp2FemaleEntity.class, Exp2FemaleEntity::new)
                    .clientFactory(Exp2FemaleEntity::new)
                    .attributes(Exp2FemaleEntity::createAttributes)
                    .register();

    public static final RegistryObject<EntityType<Exp6Entity>> EXP_6 =
            latex("exp_6", Exp6Entity.class, Exp6Entity::new)
                    .clientFactory(Exp6Entity::new)
                    .attributes(Exp6Entity::createAttributes)
                    .register();

    public static final RegistryObject<EntityType<Experiment009Entity>> EXPERIMENT_009 =
            latex("experiment_009", Experiment009Entity.class, Experiment009Entity::new)
                    .clientFactory(Experiment009Entity::new)
                    .velocityUpdates()
                    .fireImmune()
                    .attributes(Experiment009Entity::createAttributes)
                    .register();

    public static final RegistryObject<EntityType<Experiment009BossEntity>> EXPERIMENT_009_BOSS =
            latex("experiment_009_boss", Experiment009BossEntity.class, Experiment009BossEntity::new)
                    .clientFactory(Experiment009BossEntity::new)
                    .velocityUpdates()
                    .fireImmune()
                    .attributes(Experiment009BossEntity::createAttributes)
                    .register();

    public static final RegistryObject<EntityType<Experiment10Entity>> EXPERIMENT_10 =
            latex("experiment_10", Experiment10Entity.class, Experiment10Entity::new)
                    .clientFactory(Experiment10Entity::new)
                    .velocityUpdates()
                    .attributes(Experiment10Entity::createAttributes)
                    .register();

    public static final RegistryObject<EntityType<Experiment10BossEntity>> EXPERIMENT_10_BOSS =
            latex("experiment_10_boss", Experiment10BossEntity.class, Experiment10BossEntity::new)
                    .clientFactory(Experiment10BossEntity::new)
                    .velocityUpdates()
                    .attributes(Experiment10BossEntity::createAttributes)
                    .register();

    public static final RegistryObject<EntityType<LatexSnepFeralEntity>> LATEX_FERAL_SNEP =
            latex("latex_snep_feral", LatexSnepFeralEntity.class, LatexSnepFeralEntity::new)
                    .clientFactory(LatexSnepFeralEntity::new)
                    .size(0.6f, 0.7f)
                    .noAccessories()
                    .attributes(LatexSnepFeralEntity::createAttributes)
                    .register();

    public static final RegistryObject<EntityType<LuminarcticLeopardMaleEntity>> LUMINARCTIC_LEOPARD_MALE =
            latex("luminarctic_leopard_male", LuminarcticLeopardMaleEntity.class, LuminarcticLeopardMaleEntity::new)
                    .clientFactory(LuminarcticLeopardMaleEntity::new)
                    .attributes(LuminarcticLeopardMaleEntity::createAttributes)
                    .register();

    public static final RegistryObject<EntityType<LuminarcticLeopardFemaleEntity>> LUMINARCTIC_LEOPARD_FEMALE =
            latex("luminarctic_leopard_female", LuminarcticLeopardFemaleEntity.class, LuminarcticLeopardFemaleEntity::new)
                    .clientFactory(LuminarcticLeopardFemaleEntity::new)
                    .attributes(LuminarcticLeopardFemaleEntity::createAttributes)
                    .register();

    public static final RegistryObject<EntityType<LatexSquidTigerSharkEntity>> LATEX_SQUID_TIGER_SHARK =
            latex("latex_squid_tiger_shark", LatexSquidTigerSharkEntity.class, LatexSquidTigerSharkEntity::new)
                    .clientFactory(LatexSquidTigerSharkEntity::new)
                    .attributes(LatexSquidTigerSharkEntity::createAttributes)
                    .register();

    public static final RegistryObject<EntityType<LynxEntity>> LYNX =
            latex("lynx", LynxEntity.class, LynxEntity::new)
                    .clientFactory(LynxEntity::new)
                    .attributes(LynxEntity::createAttributes)
                    .register();

    public static final RegistryObject<EntityType<FoxtaFoxyEntity>> FOXTA_FOXY =
            organic("foxta_foxy", FoxtaFoxyEntity.class, FoxtaFoxyEntity::new)
                    .clientFactory(FoxtaFoxyEntity::new)
                    .attributes(FoxtaFoxyEntity::createAttributes)
                    .register();

    public static final RegistryObject<EntityType<SnepsiLeopardEntity>> SNEPSI_LEOPARD =
            organic("snepsi_leopard", SnepsiLeopardEntity.class, SnepsiLeopardEntity::new)
                    .clientFactory(SnepsiLeopardEntity::new)
                    .attributes(SnepsiLeopardEntity::createAttributes)
                    .register();

    public static final RegistryObject<EntityType<LatexDragonSnowLeopardSharkEntity>> LATEX_DRAGON_SNOW_LEOPARD_SHARK =
            latex("latex_dragon_snow_leopard_shark", LatexDragonSnowLeopardSharkEntity.class, LatexDragonSnowLeopardSharkEntity::new)
                    .clientFactory(LatexDragonSnowLeopardSharkEntity::new)
                    .attributes(LatexDragonSnowLeopardSharkEntity::createAttributes)
                    .register();

    public static final RegistryObject<EntityType<CrystalGasCatMaleEntity>> CRYSTAL_GAS_CAT_MALE =
            latex("crystal_gas_cat_male", CrystalGasCatMaleEntity.class, CrystalGasCatMaleEntity::new)
                    .clientFactory(CrystalGasCatMaleEntity::new)
                    .attributes(CrystalGasCatMaleEntity::createAttributes)
                    .register();

    public static final RegistryObject<EntityType<CrystalGasCatFemaleEntity>> CRYSTAL_GAS_CAT_FEMALE =
            latex("crystal_gas_cat_female", CrystalGasCatFemaleEntity.class, CrystalGasCatFemaleEntity::new)
                    .clientFactory(CrystalGasCatFemaleEntity::new)
                    .attributes(CrystalGasCatFemaleEntity::createAttributes)
                    .register();

    public static final RegistryObject<EntityType<VoidFoxEntity>> VOID_FOX =
            latex("void_fox", VoidFoxEntity.class, VoidFoxEntity::new)
                    .clientFactory(VoidFoxEntity::new)
                    .attributes(VoidFoxEntity::createAttributes)
                    .register();

    public static final RegistryObject<EntityType<FengQIWolfEntity>> FENGQI_WOLF =
            organic("fengqi_wolf", FengQIWolfEntity.class, FengQIWolfEntity::new)
                    .clientFactory(FengQIWolfEntity::new)
                    .attributes(FengQIWolfEntity::createAttributes)
                    .register();

    public static final RegistryObject<EntityType<HaydenFennecFoxEntity>> HAYDEN_FENNEC_FOX =
            organic("hayden_fennec_fox", HaydenFennecFoxEntity.class, HaydenFennecFoxEntity::new)
                    .clientFactory(HaydenFennecFoxEntity::new)
                    .attributes(HaydenFennecFoxEntity::createAttributes)
                    .register();

    public static final RegistryObject<EntityType<SnowLeopardPartialEntity>> SNOW_LEOPARD_PARTIAL =
            latex("latex_snow_leopard_partial", SnowLeopardPartialEntity.class, SnowLeopardPartialEntity::new)
                    .clientFactory(SnowLeopardPartialEntity::new)
                    .attributes(SnowLeopardPartialEntity::createAttributes)
                    .register();

    public static final RegistryObject<EntityType<AvaliEntity>> AVALI =
            organic("avali", AvaliEntity.class, AvaliEntity::new)
                    .clientFactory(AvaliEntity::new)
                    .clientTracking(10)
                    .attributes(AvaliEntity::createAttributes)
                    .register();

    public static final RegistryObject<EntityType<AvaliZerGodMasterEntity>> AVALI_ZERGODMASTER =
            latex("avali_zergodmaster", AvaliZerGodMasterEntity.class, AvaliZerGodMasterEntity::new)
                    .clientFactory(AvaliZerGodMasterEntity::new)
                    .clientTracking(10)
                    .attributes(AvaliEntity::createAttributes) // same as the original: uses AvaliEntity's attributes
                    .register();

    public static final RegistryObject<EntityType<LatexKitsuneMaleEntity>> LATEX_KITSUNE_MALE =
            latex("latex_kitsune_male", LatexKitsuneMaleEntity.class, LatexKitsuneMaleEntity::new)
                    .clientFactory(LatexKitsuneMaleEntity::new)
                    .clientTracking(10)
                    .attributes(LatexKitsuneMaleEntity::createAttributes)
                    .register();

    public static final RegistryObject<EntityType<LatexKitsuneFemaleEntity>> LATEX_KITSUNE_FEMALE =
            latex("latex_kitsune_female", LatexKitsuneFemaleEntity.class, LatexKitsuneFemaleEntity::new)
                    .clientFactory(LatexKitsuneFemaleEntity::new)
                    .clientTracking(10)
                    .attributes(LatexKitsuneFemaleEntity::createAttributes)
                    .register();

    public static final RegistryObject<EntityType<LatexCalicoCatEntity>> LATEX_CALICO_CAT =
            latex("latex_calico_cat", LatexCalicoCatEntity.class, LatexCalicoCatEntity::new)
                    .clientFactory(LatexCalicoCatEntity::new)
                    .clientTracking(10)
                    .attributes(LatexCalicoCatEntity::createAttributes)
                    .register();

    public static final RegistryObject<EntityType<ProtogenEntity>> PROTOGEN =
            organic("protogen", ProtogenEntity.class, ProtogenEntity::new)
                    .clientFactory(ProtogenEntity::new)
                    .clientTracking(10)
                    .group(PROTOGENS)
                    .attributes(ProtogenEntity::createAttributes)
                    .register();

    public static final RegistryObject<EntityType<MongooseEntity>> MONGOOSE =
            organic("mongoose", MongooseEntity.class, MongooseEntity::new)
                    .clientFactory(MongooseEntity::new)
                    .clientTracking(10)
                    .attributes(MongooseEntity::createAttributes)
                    .register();

    public static final RegistryObject<EntityType<LatexWindCatMaleEntity>> LATEX_WIND_CAT_MALE =
            latex("latex_wind_cat_male", LatexWindCatMaleEntity.class, LatexWindCatMaleEntity::new)
                    .vanillaTracking()
                    .clientTracking(10)
                    .attributes(LatexWindCatMaleEntity::createLatexAttributes)
                    .register();

    public static final RegistryObject<EntityType<LatexWindCatFemaleEntity>> LATEX_WIND_CAT_FEMALE =
            latex("latex_wind_cat_female", LatexWindCatFemaleEntity.class, LatexWindCatFemaleEntity::new)
                    .vanillaTracking()
                    .clientTracking(10)
                    .attributes(LatexWindCatFemaleEntity::createLatexAttributes)
                    .register();

    public static final RegistryObject<EntityType<LatexWhiteSnowLeopardMale>> LATEX_WHITE_SNOW_LEOPARD_MALE =
            latex("latex_white_snow_leopard_male", LatexWhiteSnowLeopardMale.class, LatexWhiteSnowLeopardMale::new)
                    .vanillaTracking()
                    .clientTracking(10)
                    .attributes(LatexWhiteSnowLeopardMale::createLatexAttributes)
                    .register();

    public static final RegistryObject<EntityType<LatexWhiteSnowLeopardFemale>> LATEX_WHITE_SNOW_LEOPARD_FEMALE =
            latex("latex_white_snow_leopard_female", LatexWhiteSnowLeopardFemale.class, LatexWhiteSnowLeopardFemale::new)
                    .vanillaTracking()
                    .clientTracking(10)
                    .attributes(LatexWhiteSnowLeopardFemale::createLatexAttributes)
                    .register();

    public static final RegistryObject<EntityType<LatexCheetahFemale>> LATEX_CHEETAH_FEMALE =
            latex("latex_cheetah_female", LatexCheetahFemale.class, LatexCheetahFemale::new)
                    .vanillaTracking()
                    .clientTracking(10)
                    .attributes(LatexCheetahFemale::createLatexAttributes)
                    .register();

    public static final RegistryObject<EntityType<LatexCheetahMale>> LATEX_CHEETAH_MALE =
            latex("latex_cheetah_male", LatexCheetahMale.class, LatexCheetahMale::new)
                    .vanillaTracking()
                    .clientTracking(10)
                    .attributes(LatexCheetahMale::createLatexAttributes)
                    .register();

    public static final RegistryObject<EntityType<LuminaraFlowerBeastEntity>> LUMINARA_FLOWER_BEAST =
            organic("luminara_flower_beast", LuminaraFlowerBeastEntity.class, LuminaraFlowerBeastEntity::new)
                    .vanillaTracking()
                    .clientTracking(10)
                    .attributes(LuminaraFlowerBeastEntity::createAttributes)
                    .register();

    public static final RegistryObject<EntityType<DarkLatexYufengQueenEntity>> DARK_LATEX_YUFENG_QUEEN =
            latex("dark_latex_yufeng_queen", DarkLatexYufengQueenEntity.class, DarkLatexYufengQueenEntity::new)
                    .vanillaTracking()
                    .trackingRange(64)
                    .size(0.91F, 2.6F) // 0.7F * 1.3F, 2F * 1.3F
                    .group(NO_EXOSKELETON)
                    .attributes(DarkLatexYufengQueenEntity::createLatexAttributes)
                    .register();

    public static final RegistryObject<EntityType<FemaleLuminaraCrystalBeing>> LUMINARA_CRYSTAL_BEING_FEMALE =
            latex("luminara_crystal_being_female", FemaleLuminaraCrystalBeing.class, FemaleLuminaraCrystalBeing::new)
                    .vanillaTracking()
                    .attributes(FemaleLuminaraCrystalBeing::createLatexAttributes)
                    .register();

    public static final RegistryObject<EntityType<MaleLuminaraCrystalBeing>> LUMINARA_CRYSTAL_BEING_MALE =
            latex("luminara_crystal_being_male", MaleLuminaraCrystalBeing.class, MaleLuminaraCrystalBeing::new)
                    .vanillaTracking()
                    .attributes(MaleLuminaraCrystalBeing::createLatexAttributes)
                    .register();

    /// OCs

    public static final RegistryObject<EntityType<BorealisMaleEntity>> BOREALIS_MALE =
            organic("borealis_male", BorealisMaleEntity.class, BorealisMaleEntity::new)
                    .clientFactory(BorealisMaleEntity::new)
                    .clientTracking(10)
                    .group(PROTOGENS)
                    .attributes(BorealisMaleEntity::createAttributes)
                    .register();

    public static final RegistryObject<EntityType<BorealisFemaleEntity>> BOREALIS_FEMALE =
            organic("borealis_female", BorealisFemaleEntity.class, BorealisFemaleEntity::new)
                    .clientFactory(BorealisFemaleEntity::new)
                    .clientTracking(10)
                    .group(PROTOGENS)
                    .attributes(BorealisFemaleEntity::createAttributes)
                    .register();

    public static final RegistryObject<EntityType<BlueLizard>> BLUE_LIZARD =
            organic("blue_lizard", BlueLizard.class, BlueLizard::new)
                    .clientFactory(BlueLizard::new)
                    .clientTracking(10)
                    .attributes(BlueLizard::createAttributes)
                    .register();

    public static final RegistryObject<EntityType<BagelEntity>> BAGEL =
            organic("bagel", BagelEntity.class, BagelEntity::new)
                    .clientFactory(BagelEntity::new)
                    .attributes(BagelEntity::createAttributes)
                    .register();

    public static final RegistryObject<EntityType<BunyEntity>> BUNY =
            organic("buny", BunyEntity.class, BunyEntity::new)
                    .clientFactory(BunyEntity::new)
                    .noAccessories()
                    .attributes(BunyEntity::createAttributes)
                    .register();

    public static final RegistryObject<EntityType<WolfyEntity>> WOLFY =
            latex("wolfy", WolfyEntity.class, WolfyEntity::new)
                    .clientFactory(WolfyEntity::new)
                    .fireImmune()
                    .attributes(WolfyEntity::createAttributes)
                    .register();

    public static final RegistryObject<EntityType<ReynEntity>> REYN =
            organic("reyn", ReynEntity.class, ReynEntity::new)
                    .clientFactory(ReynEntity::new)
                    .noAccessories()
                    .attributes(ReynEntity::createAttributes)
                    .register();

    public static final RegistryObject<EntityType<PinkCyanSkunkEntity>> PINK_CYAN_SKUNK =
            organic("pink_cyan_skunk", PinkCyanSkunkEntity.class, PinkCyanSkunkEntity::new)
                    .vanillaTracking()
                    .clientTracking(10)
                    .attributes(PinkCyanSkunkEntity::createLatexAttributes)
                    .register();

    public static final RegistryObject<EntityType<Protogen0senia0Entity>> PROTOGEN_0SENIA0 =
            organic("protogen_0senia0", Protogen0senia0Entity.class, Protogen0senia0Entity::new)
                    .clientFactory(Protogen0senia0Entity::new)
                    .clientTracking(10)
                    .group(PROTOGENS)
                    .attributes(Protogen0senia0Entity::createAttributes)
                    .register();

    public static final RegistryObject<EntityType<LatexKaylaSharkEntity>> LATEX_KAYLA_SHARK =
            latex("latex_kayla_shark", LatexKaylaSharkEntity.class, LatexKaylaSharkEntity::new)
                    .clientFactory(LatexKaylaSharkEntity::new)
                    .loot(LatexKaylaSharkEntity::getLoot)
                    .attributes(LatexKaylaSharkEntity::createLatexAttributes)
                    .register();

    public static final RegistryObject<EntityType<PrototypeEntity>> PROTOTYPE =
            organic("prototype", PrototypeEntity.class, PrototypeEntity::new)
                    .attributes(PrototypeEntity::createAttributes)
                    .register();

    public static final RegistryObject<EntityType<LatexSnowFoxFoxyasEntity>> LATEX_SNOW_FOX_FOXYAS =
            latex("latex_snow_fox_foxyas", LatexSnowFoxFoxyasEntity.class, LatexSnowFoxFoxyasEntity::new)
                    .clientFactory(LatexSnowFoxFoxyasEntity::new)
                    .attributes(LatexSnowFoxFoxyasEntity::createAttributes)
                    .register();

    public static final RegistryObject<EntityType<LatexBorderCollieEntity>> LATEX_BORDER_COLLIE =
            latex("latex_border_collie", LatexBorderCollieEntity.class, LatexBorderCollieEntity::new)
                    .clientFactory(LatexBorderCollieEntity::new)
                    .attributes(LatexBorderCollieEntity::createLatexAttributes)
                    .register();

    public static final RegistryObject<EntityType<PhoenixFoxHybridEntity>> PHOENIX_FOX_HYBRID =
            organic("phoenix_fox_hybrid", PhoenixFoxHybridEntity.class, PhoenixFoxHybridEntity::new)
                    .clientFactory(PhoenixFoxHybridEntity::new)
                    .attributes(PhoenixFoxHybridEntity::createLatexAttributes)
                    .register();

    @SubscribeEvent
    public static void registerAttributes(@NotNull EntityAttributeCreationEvent event) {
        ENTITIES.registerAttributes(event);
    }

    @SubscribeEvent
    public static void init(@NotNull FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            //LatexSnowFoxMaleEntity.init();
            //LatexSnowFoxFemaleEntity.init();
            //DazedLatexEntity.init();
            //MirrorWhiteTigerEntity.init();
            //Exp1MaleEntity.init();
            //Exp1FemaleEntity.init();
            //LatexCheetahFemale.init();
            //LatexCheetahMale.init();
        });
    }

}