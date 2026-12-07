package net.foxyas.changedaddon.datagen;

import net.foxyas.changedaddon.ChangedAddonMod;
import net.foxyas.changedaddon.init.ChangedAddonBlocks;
import net.foxyas.changedaddon.init.ChangedAddonItems;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.model.generators.ItemModelBuilder;
import net.minecraftforge.client.model.generators.ModelFile;
import net.minecraftforge.client.model.generators.ModelProvider;
import net.minecraftforge.client.model.generators.loaders.ItemLayerModelBuilder;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.HashMap;
import java.util.List;

import static net.foxyas.changedaddon.init.ChangedAddonItems.*;

public class ItemModelProvider extends net.minecraftforge.client.model.generators.ItemModelProvider {

    public static final String CUSTOMS_ITEM_EMISSIVE_TEMPLATE_SPAWN_EGG = "customs/item/emissive_template_spawn_egg";

    public ItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, ChangedAddonMod.MODID, existingFileHelper);
    }

    private static ResourceLocation blockLoc(ResourceLocation loc) {
        return ResourceLocation.fromNamespaceAndPath(loc.getNamespace(), ModelProvider.BLOCK_FOLDER + "/" + loc.getPath());
    }

    private static ResourceLocation blockLoc(ResourceLocation loc, String path) {
        return ResourceLocation.fromNamespaceAndPath(loc.getNamespace(), ModelProvider.BLOCK_FOLDER + "/" + path + "/" + loc.getPath());
    }

    @Override
    protected void registerModels() {
        generateEmissiveSpawnEgg();
        basicSpawnEgg(PROTOGEN_0SENIA0_SPAWN_EGG);
        basicSpawnEgg(LATEX_KAYLA_SHARK_SPAWN_EGG);
        basicSpawnEgg(LATEX_BORDER_COLLIE_SPAWN_EGG);
        basicSpawnEgg(BUFF_DAZED_LATEX_SPAWN_EGG);
        basicSpawnEgg(LATEX_FERAL_SNEP_SPAWN_EGG);

        basicSpawnEgg(AVALI_ZERGODMASTER_SPAWN_EGG);
        basicSpawnEgg(WHITE_FOX_SPAWN_EGG);
        basicSpawnEgg(BIOSYNTH_SNOW_LEOPARD_MALE_SPAWN_EGG);
        basicSpawnEgg(BIOSYNTH_SNOW_LEOPARD_FEMALE_SPAWN_EGG);
        basicSpawnEgg(PHOENIX_FOX_HYBRID_SPAWN_EGG);
        emissiveSpawnEgg(LUMINARA_CRYSTAL_BEING_FEMALE_SPAWN_EGG);
        emissiveSpawnEgg(LUMINARA_CRYSTAL_BEING_MALE_SPAWN_EGG);

        basicItem(ALPHA_SERUM_SYRINGE.get());
        basicItem(TRANSLATOR.get());
        basicItem(LUMINARA_BASE.get());
        basicItem(STRANGE_COMPOUND_BASE.get());
        basicItem(BLUE_LATEX_GOO.get());

        layeredItemMirroredHands(KEYCARD_ITEM.get(),
                List.of(
                        ResourceLocation.fromNamespaceAndPath(KEYCARD_ITEM.getId().getNamespace(), "item/" + KEYCARD_ITEM.getId().getPath() + "_base"),
                        ResourceLocation.fromNamespaceAndPath(KEYCARD_ITEM.getId().getNamespace(), "item/" + KEYCARD_ITEM.getId().getPath() + "_top"),
                        ResourceLocation.fromNamespaceAndPath(KEYCARD_ITEM.getId().getNamespace(), "item/" + KEYCARD_ITEM.getId().getPath() + "_bottom")
                )
        );

        basicItem(CRAFTABLE_PROTOTYPE_SPAWN_EGG.get());

        luminaraBloom();

        ResourceLocation planksTex = blockLoc(LUMINARA_PLANKS.getId());
        ResourceLocation trapdoorTex = blockLoc(LUMINARA_TRAPDOOR.getId());
        basicBlockItem(ChangedAddonBlocks.LUMINARA_PLANKS);
        basicBlockItem(ChangedAddonBlocks.LUMINARA_STAIRS);
        basicBlockItem(ChangedAddonBlocks.LUMINARA_SLAB);
        basicItem(LUMINARA_DOOR.get());
        trapdoorBottom(LUMINARA_TRAPDOOR.getId().getPath(), trapdoorTex);
        fenceInventory(ChangedAddonBlocks.LUMINARA_FENCE.getId().getPath(), planksTex);
        fenceGate(ChangedAddonBlocks.LUMINARA_FENCE_GATE.getId().getPath(), planksTex);
        basicItem(LUMINARA_SIGN.getId());
        basicItem(LUMINARA_HANGING_SIGN.getId());
        buttonInventory(LUMINARA_BUTTON.getId().getPath(), planksTex);
        pressurePlate(LUMINARA_PRESSURE_PLATE.getId().getPath(), planksTex);

        basicBlockItem(ChangedAddonBlocks.LUMINARA_LEAVES);
        luminaraSapling();

        luminaraPetals();
        luminaraLichen();

        withExistingParent(ELECTRIC_KATANA.getId().toString(), ChangedAddonMod.resourceLoc("custom/remastered_electric_katana"))
                .texture("texture","item/remastered_electric_katana")
        ;

        withExistingParent(ELECTRIC_KATANA_RED.getId().toString(), ChangedAddonMod.resourceLoc("custom/remastered_electric_katana"))
                .texture("texture","item/remastered_electric_katana_red")
        ;
    }

    public void luminaraLichen() {
        ResourceLocation item = LUMINARA_LICHEN.getId();
        getBuilder(item.toString())
                .parent(new ModelFile.UncheckedModelFile("item/generated"))
                .texture("layer0", ResourceLocation.fromNamespaceAndPath(item.getNamespace(), "block/" + item.getPath()))
                .texture("layer1", ResourceLocation.fromNamespaceAndPath(item.getNamespace(), "block/" + item.getPath() + "_emissive"))
                .customLoader(ItemLayerModelBuilder::begin).emissive(15, 15, 1);
    }


    public void luminaraPetals() {
        ResourceLocation item = LUMINARA_PETALS.getId();
        getBuilder(item.toString())
                .parent(new ModelFile.UncheckedModelFile("item/generated"))
                .texture("layer0", ResourceLocation.fromNamespaceAndPath(item.getNamespace(), "item/" + item.getPath()))
                .texture("layer1", ResourceLocation.fromNamespaceAndPath(item.getNamespace(), "item/" + item.getPath() + "_emissive"))
                .customLoader(ItemLayerModelBuilder::begin).emissive(15, 15, 1);
    }

    public void luminaraBloom() {
        ResourceLocation item = LUMINARA_BLOOM.getId();
        getBuilder(item.toString())
                .parent(new ModelFile.UncheckedModelFile("item/generated"))
                .texture("layer0", ResourceLocation.fromNamespaceAndPath(item.getNamespace(), "block/" + item.getPath()))
                .texture("layer1", ResourceLocation.fromNamespaceAndPath(item.getNamespace(), "block/" + item.getPath() + "_emissive"))
                .customLoader(ItemLayerModelBuilder::begin).emissive(15, 15, 1);
    }

    public void luminaraSapling() {
        ResourceLocation item = LUMINARA_SAPLING.getId();
        getBuilder(item.toString())
                .parent(new ModelFile.UncheckedModelFile("item/generated"))
                .texture("layer0", ResourceLocation.fromNamespaceAndPath(item.getNamespace(), "block/" + item.getPath()))
                .texture("layer1", ResourceLocation.fromNamespaceAndPath(item.getNamespace(), "block/" + item.getPath() + "_emissive"))
                .customLoader(ItemLayerModelBuilder::begin).emissive(15, 15, 1);
    }

    private <T extends Block> ResourceLocation key(RegistryObject<T> block) {
        return ForgeRegistries.BLOCKS.getKey(block.get());
    }

    public <T extends Block> ItemModelBuilder basicBlockItem(RegistryObject<T> block) {
        ResourceLocation blockLoc = blockLoc(block.getId());

        ModelFile defaultModel = getExistingFile(blockLoc);

        return getBuilder(key(block).getPath()).parent(defaultModel);
    }

    public <T extends Block> ItemModelBuilder basicBlockItem(RegistryObject<T> block, ModelFile model) {
        return getBuilder(key(block).getPath()).parent(model);
    }

    public ItemModelBuilder layeredItem(Item item, HashMap<Integer, ResourceLocation> layerTextures) {
        ItemModelBuilder builder = getBuilder(item.toString());

        if (!layerTextures.isEmpty()) {
            layerTextures.forEach(((layer, texture) -> builder.parent(new ModelFile.UncheckedModelFile("item/generated"))
                    .texture("layer" + layer, texture)));
        }

        return builder;
    }

    public ItemModelBuilder layeredItem(ResourceLocation item, List<ResourceLocation> layersTextures) {
        ItemModelBuilder builder = getBuilder(item.toString());

        if (!layersTextures.isEmpty()) {
            for (int i = 0; i < layersTextures.size(); i++) {
                ResourceLocation texture = layersTextures.get(i);
                builder.parent(new ModelFile.UncheckedModelFile("item/generated"))
                        .texture("layer" + i, texture)
                ;
            }
        }

        return builder;
    }

    public ItemModelBuilder layeredItem(Item item, List<ResourceLocation> layersTextures) {
        ItemModelBuilder builder = getBuilder(item.toString());

        if (!layersTextures.isEmpty()) {
            for (int i = 0; i < layersTextures.size(); i++) {
                ResourceLocation texture = layersTextures.get(i);
                builder.parent(new ModelFile.UncheckedModelFile("item/generated"))
                        .texture("layer" + i, texture)
                ;
            }
        }

        return builder;
    }

    public ItemModelBuilder layeredItemMirroredHands(Item item, List<ResourceLocation> layersTextures) {
        ItemModelBuilder builder = getBuilder(item.toString());

        if (!layersTextures.isEmpty()) {
            for (int i = 0; i < layersTextures.size(); i++) {
                ResourceLocation texture = layersTextures.get(i);
                builder.parent(new ModelFile.UncheckedModelFile("item/generated"))
                        .texture("layer" + i, texture)
                ;
            }
        }

        // === Adds the transforms in the display JSON ===
        builder.transforms()
                // thirdperson_lefthand
                .transform(ItemDisplayContext.THIRD_PERSON_LEFT_HAND)
                .rotation(0, 180, 0)
                .translation(0f, 3.0f, 1.0f)
                .scale(0.55f, 0.55f, 0.55f)
                .end()

                // firstperson_lefthand
                .transform(ItemDisplayContext.FIRST_PERSON_LEFT_HAND)
                .rotation(0, 90, -25)
                .translation(1.13f, 3.2f, 1.13f)
                .scale(0.68f, 0.68f, 0.68f)
                .end()
        ;

        return builder;
    }

    public void generateEmissiveSpawnEgg() {
        getBuilder(CUSTOMS_ITEM_EMISSIVE_TEMPLATE_SPAWN_EGG)
                .parent(new ModelFile.UncheckedModelFile("item/generated"))
                .texture("layer0", ResourceLocation.withDefaultNamespace("item/spawn_egg"))
                .texture("layer1", ResourceLocation.withDefaultNamespace("item/spawn_egg_overlay"))
                .customLoader(ItemLayerModelBuilder::begin).emissive(15, 15, 1);
    }


    public ItemModelBuilder generateEmissiveSpawnEgg(ResourceLocation item) {
        return getBuilder(item.toString())
                .parent(new ModelFile.UncheckedModelFile("item/template_spawn_egg"))
                .customLoader(ItemLayerModelBuilder::begin).emissive(15, 15, 1).end();
    }

    public ItemModelBuilder generateEmissiveSpawnEggRaw(ResourceLocation item) { // THIS ONE WORKS ASWELL
        return getBuilder(item.toString())
                .parent(new ModelFile.UncheckedModelFile("item/generated"))
                .texture("layer0", ResourceLocation.withDefaultNamespace("item/spawn_egg"))
                .texture("layer1", ResourceLocation.withDefaultNamespace("item/spawn_egg_overlay"))
                .customLoader(ItemLayerModelBuilder::begin).emissive(15, 15, 1).end();
    }

    public ItemModelBuilder generateEmissiveSpawnEggWithColors(ResourceLocation item) {
        Item value = ForgeRegistries.ITEMS.getValue(item);
        ItemLayerModelBuilder<ItemModelBuilder> emissive = getBuilder(item.toString())
                .parent(new ModelFile.UncheckedModelFile("item/generated"))
                .texture("layer0", ResourceLocation.withDefaultNamespace("item/spawn_egg"))
                .texture("layer1", ResourceLocation.withDefaultNamespace("item/spawn_egg_overlay"))
                .customLoader(ItemLayerModelBuilder::begin).emissive(15, 15, 1);
        if (value instanceof ForgeSpawnEggItem eggItem) {
            int highlightColor = eggItem.getColor(1);

            int argbColor = 0xFF000000 | highlightColor;

            emissive.color(argbColor, 1);
        }
        return emissive.end();
    }

    public ItemModelBuilder basicSpawnEgg(RegistryObject<? extends Item> item) {
        return basicSpawnEgg(item.getId());
    }

    public ItemModelBuilder basicSpawnEgg(ResourceLocation item) {
        return getBuilder(item.toString())
                .parent(new ModelFile.UncheckedModelFile("item/template_spawn_egg"));
    }

    public ItemModelBuilder emissiveSpawnEgg(RegistryObject<? extends Item> item) {
        return emissiveSpawnEgg(item.getId());
    }

    public ItemModelBuilder emissiveSpawnEgg(ResourceLocation item) {
//        return getBuilder(item.toString())
//                .parent(new ModelFile.UncheckedModelFile(modid + ":" + CUSTOMS_ITEM_EMISSIVE_TEMPLATE_SPAWN_EGG));
        return generateEmissiveSpawnEgg(item);
    }
}
