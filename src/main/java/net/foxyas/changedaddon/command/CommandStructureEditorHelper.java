package net.foxyas.changedaddon.command;

import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.SectionPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.StructureBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.StructureMode;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;

/**
 * /changed-addon-admin debug structureEditorHelper ...
 * <p>
 * Spawns structures ready to be edited: the area is filled with structure voids first (so holes in the template stay
 * holes instead of turning into air), then the structure is placed, then a structure block in SAVE mode is placed
 * under the min corner with its offset and size already set to the structure.
 */
public class CommandStructureEditorHelper {

    /** Structure blocks clamp their size to 48 per axis when the block entity is loaded. */
    private static final int MAX_STRUCTURE_BLOCK_SIZE = 48;
    private static final int MAX_TEMPLATES_IN_GRID = 100;
    private static final int GRID_GAP = 6;

    private static final int PLACE_FLAGS = Block.UPDATE_CLIENTS;
    private static final int VOID_FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS;

    // ==========================================
    // SUGGESTIONS
    // ==========================================

    private static final SuggestionProvider<CommandSourceStack> SUGGEST_STRUCTURES = (ctx, builder) ->
            SharedSuggestionProvider.suggestResource(
                    ctx.getSource().registryAccess().registryOrThrow(Registries.STRUCTURE).keySet(), builder);

    private static final SuggestionProvider<CommandSourceStack> SUGGEST_TEMPLATES = (ctx, builder) ->
            SharedSuggestionProvider.suggestResource(
                    ctx.getSource().getLevel().getStructureManager().listTemplates(), builder);

    /** "namespace:" and "namespace:folder/" for every folder that contains a template. */
    private static final SuggestionProvider<CommandSourceStack> SUGGEST_TEMPLATE_FOLDERS = (ctx, builder) -> {
        Set<String> prefixes = new TreeSet<>();
        ctx.getSource().getLevel().getStructureManager().listTemplates().forEach(id -> {
            prefixes.add(id.getNamespace() + ":");
            String[] parts = id.getPath().split("/");
            StringBuilder path = new StringBuilder();
            for (int i = 0; i < parts.length - 1; i++) {
                path.append(parts[i]).append('/');
                prefixes.add(id.getNamespace() + ":" + path);
            }
        });
        return SharedSuggestionProvider.suggest(prefixes, builder);
    };

    // ==========================================
    // COMMAND TREE
    // ==========================================

    @FunctionalInterface
    private interface Action {
        int run(CommandContext<CommandSourceStack> ctx, boolean placeStructureBlock, boolean respectStructureVoids, BlockPos origin) throws CommandSyntaxException;
    }

    private static final String ARG_ORIGIN = "origin";
    private static final String ARG_PLACE_STRUCTURE_BLOCK = "placeStructureBlock";
    private static final String ARG_RESPECT_VOIDS = "respectStructureVoids";

    /** The position the command was run from (the player, or whatever /execute positioned changed it to). */
    private static BlockPos sourcePos(CommandContext<CommandSourceStack> ctx) {
        return BlockPos.containing(ctx.getSource().getPosition());
    }

    private static BlockPos originArg(CommandContext<CommandSourceStack> ctx) {
        return BlockPosArgument.getBlockPos(ctx, ARG_ORIGIN);
    }

    /**
     * Adds the optional arguments to an argument. Everything is optional, and the origin falls back to the executor's position:
     * <pre>
     * &lt;name&gt;
     * &lt;name&gt; &lt;origin&gt; [placeStructureBlock] [respectStructureVoids]
     * &lt;name&gt; [placeStructureBlock] [respectStructureVoids] [origin]
     * </pre>
     * placeStructureBlock and respectStructureVoids default to true. The origin accepts ~ and ^ coordinates.
     */
    private static ArgumentBuilder<CommandSourceStack, ?> withOptions(ArgumentBuilder<CommandSourceStack, ?> parent, Action action) {
        // <origin> [placeStructureBlock] [respectStructureVoids]
        var originFirst = Commands.argument(ARG_ORIGIN, BlockPosArgument.blockPos())
                .executes(ctx -> action.run(ctx, true, true, originArg(ctx)))
                .then(Commands.argument(ARG_PLACE_STRUCTURE_BLOCK, BoolArgumentType.bool())
                        .executes(ctx -> action.run(ctx, BoolArgumentType.getBool(ctx, ARG_PLACE_STRUCTURE_BLOCK), true, originArg(ctx)))
                        .then(Commands.argument(ARG_RESPECT_VOIDS, BoolArgumentType.bool())
                                .executes(ctx -> action.run(ctx,
                                        BoolArgumentType.getBool(ctx, ARG_PLACE_STRUCTURE_BLOCK),
                                        BoolArgumentType.getBool(ctx, ARG_RESPECT_VOIDS),
                                        originArg(ctx)))));

        // [placeStructureBlock] [respectStructureVoids] [origin]
        var flagsFirst = Commands.argument(ARG_PLACE_STRUCTURE_BLOCK, BoolArgumentType.bool())
                .executes(ctx -> action.run(ctx, BoolArgumentType.getBool(ctx, ARG_PLACE_STRUCTURE_BLOCK), true, sourcePos(ctx)))
                .then(Commands.argument(ARG_RESPECT_VOIDS, BoolArgumentType.bool())
                        .executes(ctx -> action.run(ctx,
                                BoolArgumentType.getBool(ctx, ARG_PLACE_STRUCTURE_BLOCK),
                                BoolArgumentType.getBool(ctx, ARG_RESPECT_VOIDS),
                                sourcePos(ctx)))
                        .then(Commands.argument(ARG_ORIGIN, BlockPosArgument.blockPos())
                                .executes(ctx -> action.run(ctx,
                                        BoolArgumentType.getBool(ctx, ARG_PLACE_STRUCTURE_BLOCK),
                                        BoolArgumentType.getBool(ctx, ARG_RESPECT_VOIDS),
                                        originArg(ctx)))));

        return parent
                .executes(ctx -> action.run(ctx, true, true, sourcePos(ctx)))
                .then(originFirst)
                .then(flagsFirst);
    }

    public static LiteralArgumentBuilder<CommandSourceStack> build() {
        return Commands.literal("structureEditorHelper")
                .then(Commands.literal("spawnSingle")
                        .then(withOptions(
                                Commands.argument("structure", ResourceLocationArgument.id()).suggests(SUGGEST_STRUCTURES),
                                CommandStructureEditorHelper::spawnSingle)))
                .then(Commands.literal("spawnAllFrom")
                        .then(withOptions(
                                Commands.argument("folder", ResourceLocationArgument.id()).suggests(SUGGEST_TEMPLATE_FOLDERS),
                                CommandStructureEditorHelper::spawnAllFrom)))
                .then(Commands.literal("spawnSingleTemplate")
                        .then(withOptions(
                                Commands.argument("template", ResourceLocationArgument.id()).suggests(SUGGEST_TEMPLATES),
                                CommandStructureEditorHelper::spawnSingleTemplate)));
    }

    // ==========================================
    // spawnSingleTemplate  ("/place template", but editable)
    // ==========================================

    private static int spawnSingleTemplate(CommandContext<CommandSourceStack> ctx, boolean placeStructureBlock, boolean respectVoids, BlockPos origin) {
        CommandSourceStack source = ctx.getSource();
        ServerLevel level = source.getLevel();
        ResourceLocation id = ResourceLocationArgument.getId(ctx, "template");
        if (!originInWorld(source, level, origin)) return 0;

        Optional<StructureTemplate> template = level.getStructureManager().get(id);
        if (template.isEmpty()) {
            source.sendFailure(Component.literal("Template not found: " + id));
            return 0;
        }

        BoundingBox box = placeTemplate(level, id, template.get(), origin, placeStructureBlock, respectVoids);

        source.sendSuccess(() -> Component.literal("Placed template " + id + " " + describe(box) + warnIfTooBig(box)), true);
        return 1;
    }

    // ==========================================
    // spawnSingle  ("/place structure", but editable)
    // ==========================================

    private static int spawnSingle(CommandContext<CommandSourceStack> ctx, boolean placeStructureBlock, boolean respectVoids, BlockPos origin) {
        CommandSourceStack source = ctx.getSource();
        ServerLevel level = source.getLevel();
        ResourceLocation id = ResourceLocationArgument.getId(ctx, "structure");
        if (!originInWorld(source, level, origin)) return 0;

        Registry<Structure> registry = source.registryAccess().registryOrThrow(Registries.STRUCTURE);
        Optional<Holder.Reference<Structure>> holder = registry.getHolder(ResourceKey.create(Registries.STRUCTURE, id));
        if (holder.isEmpty()) {
            source.sendFailure(Component.literal("Structure not found: " + id));
            return 0;
        }

        ChunkGenerator generator = level.getChunkSource().getGenerator();

        // Generating only builds the StructureStart (the list of pieces); no block has been placed yet, so its
        // bounding box is known and can be filled with voids BEFORE the pieces are placed. No dynamic hooks needed.
        StructureStart start = holder.get().value().generate(
                source.registryAccess(), generator, generator.getBiomeSource(),
                level.getChunkSource().randomState(), level.getStructureManager(),
                // Like /place structure, the origin only picks the chunk: the structure's own placement logic decides the exact spot
                level.getSeed(), new ChunkPos(origin), 0, level, biome -> true);

        if (!start.isValid()) {
            source.sendFailure(Component.literal("The structure could not be generated here: " + id));
            return 0;
        }

        BoundingBox box = start.getBoundingBox();
        ChunkPos minChunk = new ChunkPos(SectionPos.blockToSectionCoord(box.minX()), SectionPos.blockToSectionCoord(box.minZ()));
        ChunkPos maxChunk = new ChunkPos(SectionPos.blockToSectionCoord(box.maxX()), SectionPos.blockToSectionCoord(box.maxZ()));
        ChunkPos.rangeClosed(minChunk, maxChunk).forEach(chunk -> level.getChunk(chunk.x, chunk.z)); // load them

        if (respectVoids) {
            fillWithVoids(level, box);
        }

        ChunkPos.rangeClosed(minChunk, maxChunk).forEach(chunk -> start.placeInChunk(
                level, level.structureManager(), generator, level.getRandom(),
                new BoundingBox(chunk.getMinBlockX(), level.getMinBuildHeight(), chunk.getMinBlockZ(),
                        chunk.getMaxBlockX(), level.getMaxBuildHeight(), chunk.getMaxBlockZ()),
                chunk));

        if (placeStructureBlock) {
            placeStructureBlock(level, id, box);
        }

        source.sendSuccess(() -> Component.literal("Placed structure " + id + " " + describe(box) + warnIfTooBig(box)), true);
        return 1;
    }

    // ==========================================
    // spawnAllFrom  (grid of templates)
    // ==========================================

    private static int spawnAllFrom(CommandContext<CommandSourceStack> ctx, boolean placeStructureBlock, boolean respectVoids, BlockPos origin) {
        CommandSourceStack source = ctx.getSource();
        ServerLevel level = source.getLevel();
        String prefix = ResourceLocationArgument.getId(ctx, "folder").toString();
        if (!originInWorld(source, level, origin)) return 0;

        List<ResourceLocation> ids = level.getStructureManager().listTemplates()
                .filter(id -> id.toString().startsWith(prefix))
                .sorted()
                .toList();

        if (ids.isEmpty()) {
            source.sendFailure(Component.literal("No templates start with '" + prefix + "'. Use 'namespace:' or 'namespace:folder/'."));
            return 0;
        }
        if (ids.size() > MAX_TEMPLATES_IN_GRID) {
            source.sendFailure(Component.literal("'" + prefix + "' matches " + ids.size() + " templates, the limit is "
                    + MAX_TEMPLATES_IN_GRID + ". Use a more specific folder."));
            return 0;
        }

        List<ResourceLocation> loadedIds = new ArrayList<>();
        List<StructureTemplate> templates = new ArrayList<>();
        int cellX = 0;
        int cellZ = 0;
        for (ResourceLocation id : ids) {
            Optional<StructureTemplate> template = level.getStructureManager().get(id);
            if (template.isEmpty()) continue;
            loadedIds.add(id);
            templates.add(template.get());
            cellX = Math.max(cellX, template.get().getSize().getX());
            cellZ = Math.max(cellZ, template.get().getSize().getZ());
        }
        cellX += GRID_GAP;
        cellZ += GRID_GAP;

        // the origin is the min corner of the first cell, the grid grows towards +X and +Z
        int columns = (int) Math.ceil(Math.sqrt(templates.size()));
        for (int i = 0; i < templates.size(); i++) {
            BlockPos cellOrigin = origin.offset((i % columns) * cellX, 0, (i / columns) * cellZ);
            placeTemplate(level, loadedIds.get(i), templates.get(i), cellOrigin, placeStructureBlock, respectVoids);
        }

        int count = templates.size();
        int rows = (int) Math.ceil(count / (double) columns);
        int finalCellX = cellX;
        int finalCellZ = cellZ;
        source.sendSuccess(() -> Component.literal("Placed " + count + " templates from '" + prefix + "' in a "
                + columns + "x" + rows + " grid (cells of " + (finalCellX - GRID_GAP) + "x" + (finalCellZ - GRID_GAP) + ")"), true);
        return count;
    }

    // ==========================================
    // SHARED
    // ==========================================

    private static boolean originInWorld(CommandSourceStack source, ServerLevel level, BlockPos origin) {
        if (level.isInWorldBounds(origin)) return true;

        source.sendFailure(Component.literal("The origin " + origin.toShortString() + " is outside the world."));
        return false;
    }

    /** Voids first, then the template, then the structure block. Returns the area the template occupies. */
    private static BoundingBox placeTemplate(ServerLevel level, ResourceLocation id, StructureTemplate template, BlockPos origin,
                                             boolean placeStructureBlock, boolean respectVoids) {
        Vec3i size = template.getSize();
        BoundingBox box = BoundingBox.fromCorners(origin, origin.offset(size.getX() - 1, size.getY() - 1, size.getZ() - 1));

        if (respectVoids) {
            fillWithVoids(level, box);
        }

        template.placeInWorld(level, origin, origin, new StructurePlaceSettings().setIgnoreEntities(false), level.getRandom(), PLACE_FLAGS);

        if (placeStructureBlock) {
            placeStructureBlock(level, id, box);
        }
        return box;
    }

    /**
     * Templates only store the blocks they have, so after loading, every position they do NOT cover stays a void.
     * Saving skips voids, so the saved structure keeps its holes instead of turning them into air.
     */
    private static void fillWithVoids(ServerLevel level, BoundingBox box) {
        BlockState voidState = Blocks.STRUCTURE_VOID.defaultBlockState();
        int minY = Math.max(box.minY(), level.getMinBuildHeight());
        int maxY = Math.min(box.maxY(), level.getMaxBuildHeight() - 1);

        for (BlockPos pos : BlockPos.betweenClosed(box.minX(), minY, box.minZ(), box.maxX(), maxY, box.maxZ())) {
            level.setBlock(pos, voidState, VOID_FLAGS);
        }
    }

    /** A structure block in SAVE mode just under the min corner, already pointing at (and sized to) the box. */
    private static void placeStructureBlock(ServerLevel level, ResourceLocation id, BoundingBox box) {
        BlockPos blockPos = new BlockPos(box.minX(), box.minY() - 1, box.minZ());
        level.setBlock(blockPos, Blocks.STRUCTURE_BLOCK.defaultBlockState(), Block.UPDATE_ALL);

        if (level.getBlockEntity(blockPos) instanceof StructureBlockEntity structureBlock) {
            structureBlock.setMode(StructureMode.SAVE);
            structureBlock.setStructureName(id);
            structureBlock.setStructurePos(new BlockPos(0, 1, 0)); // the box starts right above the block
            structureBlock.setStructureSize(new Vec3i(box.getXSpan(), box.getYSpan(), box.getZSpan()));
            structureBlock.setIgnoreEntities(false);
            structureBlock.setShowBoundingBox(true);
            structureBlock.setChanged();

            BlockState state = level.getBlockState(blockPos);
            level.sendBlockUpdated(blockPos, state, state, Block.UPDATE_ALL);
        }
    }

    private static String describe(BoundingBox box) {
        return "(" + box.getXSpan() + "x" + box.getYSpan() + "x" + box.getZSpan() + ") at "
                + box.minX() + " " + box.minY() + " " + box.minZ();
    }

    private static String warnIfTooBig(BoundingBox box) {
        if (box.getXSpan() > MAX_STRUCTURE_BLOCK_SIZE || box.getYSpan() > MAX_STRUCTURE_BLOCK_SIZE || box.getZSpan() > MAX_STRUCTURE_BLOCK_SIZE) {
            return ". Warning: bigger than " + MAX_STRUCTURE_BLOCK_SIZE + " on some axis, a structure block clamps to that, so edit it in parts.";
        }
        return "";
    }
}