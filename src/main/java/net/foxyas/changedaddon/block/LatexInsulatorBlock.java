package net.foxyas.changedaddon.block;

import net.foxyas.changedaddon.init.ChangedAddonCriteriaTriggers;
import net.foxyas.changedaddon.init.ChangedAddonDamageSources;
import net.foxyas.changedaddon.init.ChangedAddonMobEffects;
import net.foxyas.changedaddon.network.ChangedAddonVariables;
import net.foxyas.changedaddon.util.ChangedEntityUtil;
import net.ltxprogrammer.changed.init.ChangedLatexTypes;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.ltxprogrammer.changed.world.LatexCoverState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;

import javax.annotation.ParametersAreNonnullByDefault;

import static net.foxyas.changedaddon.advancements.critereon.TouchLatexInsulatorTrigger.TriggerInstance.STEP_INTO;
import static net.foxyas.changedaddon.block.interfaces.ConditionalLatexCoverableBlock.NonLatexCoverableBlock;

/**
 * Solvent-like block: it wipes latex off itself and its 6 neighbours, and dissolves latex entities that touch it.
 */
@ParametersAreNonnullByDefault
public class LatexInsulatorBlock extends Block implements NonLatexCoverableBlock {

    /**
     * Ticks between two latex clean-ups.
     */
    private static final int CLEAN_INTERVAL = 10;
    private static final int GOO_SOLVENT_TICKS = 160;
    private static final int LATEX_PLAYER_SOLVENT_TICKS = 60;

    private static final VoxelShape COLLISION_SHAPE = Shapes.or(box(1, 1, 1, 15, 15, 15), box(4, 4, 4, 12, 12, 12));
    ;

    protected static final String STEP_ON = "stepOn";
    protected static final String ATTACK = "attack";
    protected static final String ENTITY_INSIDE = "entityInside";

    public LatexInsulatorBlock() {
        super(BlockBehaviour.Properties.copy(Blocks.CLAY)
                .sound(SoundType.SLIME_BLOCK)
                .strength(0.05f, 10f)
                .speedFactor(0.5f)
                .noOcclusion()
                .isRedstoneConductor((state, level, pos) -> false));
    }

    // ==========================================
    // CONTACT EFFECT
    // ==========================================

    /**
     * Damage source that ignores armor, like the other latex solvent damage.
     */
    private static class SolventDamageSource extends DamageSource {
        private SolventDamageSource(Holder<DamageType> type) {
            super(type);
        }

        @Override
        public boolean is(TagKey<DamageType> tag) {
            return DamageTypeTags.BYPASSES_ARMOR.equals(tag) || super.is(tag);
        }
    }

    private static void applyLatexSolvent(Entity entity, String context) {
        entity.fallDistance = 0;
        if (!(entity instanceof LivingEntity living)) return;

        boolean goo = ChangedEntityUtil.isGoo(living);
        boolean latexPlayer = living instanceof Player player
                && ProcessTransfur.getPlayerTransfurVariant(player) != null
                && ProcessTransfur.isPlayerLatex(player);

        if (goo || latexPlayer) {
            int solventTicks = goo ? GOO_SOLVENT_TICKS : LATEX_PLAYER_SOLVENT_TICKS /
                    switch (context) {
                        case ENTITY_INSIDE, ATTACK -> 2;
                        case STEP_ON -> 4;
                        default -> 1;
                    };

            if (dissolve(living, solventTicks)) {
                if (living instanceof ServerPlayer serverPlayer) {
                    String triggerContext = switch (context) {
                        case STEP_ON -> STEP_INTO;
                        case ATTACK -> "hit";
                        case ENTITY_INSIDE -> "into";
                        default -> context;
                    };
                    ChangedAddonCriteriaTriggers.TOUCH_LATEX_INSULATOR.trigger(serverPlayer, triggerContext);
                }
            }
        } else if (living instanceof Player player && ProcessTransfur.getPlayerTransfurVariant(player) != null) {
            // Transfurred into something that is not latex: the block does nothing to them
            warnImmune(player);
        }
    }

    private static boolean dissolve(LivingEntity living, int solventTicks) {
        Level level = living.level();
        if (level.isClientSide()) return false;

        living.addEffect(new MobEffectInstance(ChangedAddonMobEffects.LATEX_SOLVENT.get(), solventTicks, 0, false, false));
        if (living.getHealth() > 1) {
            Holder<DamageType> type = ChangedAddonDamageSources.LATEX_SOLVENT.source(level).typeHolder();
            return living.hurt(new SolventDamageSource(type), 1);
        }
        return false;
    }

    private static void warnImmune(Player player) {
        if (player.level().isClientSide()) return;

        boolean showWarns = player.getCapability(ChangedAddonVariables.PLAYER_VARIABLES_CAPABILITY, null)
                .orElse(new ChangedAddonVariables.PlayerVariables()).showWarns;
        if (showWarns) {
            // Translated on the client, so it uses the player's language
            player.displayClientMessage(Component.translatable("changed_addon.untransfur.Immune"), true);
        }
    }

    @Override
    public void attack(BlockState state, Level level, BlockPos pos, Player player) {
        applyLatexSolvent(player, ATTACK);
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        applyLatexSolvent(entity, ENTITY_INSIDE);
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        super.stepOn(level, pos, state, entity);
        applyLatexSolvent(entity, STEP_ON);

    }

    // ==========================================
    // LATEX CLEAN-UP
    // ==========================================

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean moving) {
        if (!level.isClientSide()) {
            level.scheduleTick(pos, this, CLEAN_INTERVAL);
        }
    }

    /**
     * Random ticks are a safety net that restarts the scheduled tick chain (e.g. for blocks placed before it was fixed).
     */
    @Override
    public boolean isRandomlyTicking(BlockState state) {
        return true;
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos origin, RandomSource random) {
        clearLatexAt(level, origin);

        BlockPos.MutableBlockPos neighbor = new BlockPos.MutableBlockPos();
        for (Direction direction : Direction.values()) {
            clearLatexAt(level, neighbor.setWithOffset(origin, direction));
        }

        level.scheduleTick(origin, this, CLEAN_INTERVAL);
    }

    private static void clearLatexAt(ServerLevel level, BlockPos pos) {
        if (!LatexCoverState.getAt(level, pos).is(ChangedLatexTypes.NONE.get())) {
            LatexCoverState.setAtAndUpdate(level, pos, ChangedLatexTypes.NONE.get().defaultCoverState());
        }
    }

    // ==========================================
    // APPEARANCE / SHAPES
    // ==========================================

    @Override
    public float[] getBeaconColorMultiplier(BlockState state, LevelReader level, BlockPos pos, BlockPos beaconPos) {
        return new float[]{0.6f, 0.6f, 0.6f};
    }

    @Override
    public boolean skipRendering(BlockState state, BlockState adjacentState, Direction side) {
        return adjacentState.getBlock() == this || super.skipRendering(state, adjacentState, side);
    }

    @Override
    public boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return true;
    }

    @Override
    public int getLightBlock(BlockState state, BlockGetter level, BlockPos pos) {
        return 0;
    }

    @Override
    public @NotNull VoxelShape getVisualShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.block();
    }

    @Override
    public @NotNull VoxelShape getInteractionShape(BlockState state, BlockGetter level, BlockPos pos) {
        return Shapes.block();
    }

    @Override
    public @NotNull VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return COLLISION_SHAPE;
    }
}