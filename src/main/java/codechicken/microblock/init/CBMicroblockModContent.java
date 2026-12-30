package codechicken.microblock.init;

import codechicken.lib.config.ConfigCategory;
import codechicken.lib.config.ConfigSyncManager;
import codechicken.microblock.CBMicroblock;
import codechicken.microblock.api.BlockMicroMaterial;
import codechicken.microblock.api.MicroMaterial;
import codechicken.microblock.item.ItemMicroBlock;
import codechicken.microblock.item.MicroMaterialComponent;
import codechicken.microblock.item.SawComponent;
import codechicken.microblock.item.SawItem;
import codechicken.microblock.part.StandardMicroFactory;
import codechicken.microblock.part.corner.CornerMicroFactory;
import codechicken.microblock.part.edge.EdgeMicroFactory;
import codechicken.microblock.part.edge.PostMicroblockFactory;
import codechicken.microblock.part.face.FaceMicroFactory;
import codechicken.microblock.part.hollow.HollowMicroFactory;
import codechicken.microblock.recipe.MicroRecipe;
import codechicken.multipart.api.MultipartType;
import net.covers1624.quack.util.CrashLock;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CopperBulbBlock;
import net.minecraft.world.level.block.RedstoneLampBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.InterModProcessEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.RegisterEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.ApiStatus;

import java.nio.file.Paths;

/**
 * Created by covers1624 on 26/6/22.
 */
@ApiStatus.Internal
public class CBMicroblockModContent {

    private static final Logger LOGGER = LogManager.getLogger();
    private static final CrashLock LOCK = new CrashLock("Already initialized.");
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(CBMicroblock.MOD_ID);
    private static final DeferredRegister<DataComponentType<?>> DATA_COMPONENTS = DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, CBMicroblock.MOD_ID);
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, CBMicroblock.MOD_ID);
    private static final DeferredRegister<MultipartType<?>> MULTIPART_TYPES = DeferredRegister.create(MultipartType.REGISTRY, CBMicroblock.MOD_ID);
    private static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, CBMicroblock.MOD_ID);

    public static final DeferredItem<ItemMicroBlock> MICRO_BLOCK_ITEM = ITEMS.registerItem("microblock", ItemMicroBlock::new);

    public static final DeferredItem<Item> STONE_ROD_ITEM = ITEMS.registerItem("stone_rod", Item::new);

    public static final DeferredItem<SawItem> STONE_SAW = ITEMS.registerItem("stone_saw", p -> new SawItem(ToolMaterial.STONE, p.setNoCombineRepair()));
    public static final DeferredItem<SawItem> IRON_SAW = ITEMS.registerItem("iron_saw", p -> new SawItem(ToolMaterial.IRON, p.setNoCombineRepair()));
    public static final DeferredItem<SawItem> GOLD_SAW = ITEMS.registerItem("gold_saw", p -> new SawItem(ToolMaterial.GOLD, p.setNoCombineRepair()));
    public static final DeferredItem<SawItem> DIAMOND_SAW = ITEMS.registerItem("diamond_saw", p -> new SawItem(ToolMaterial.DIAMOND, p.setNoCombineRepair()));
    public static final DeferredItem<SawItem> NETHERITE_SAW = ITEMS.registerItem("netherite_saw", p -> new SawItem(ToolMaterial.NETHERITE, p.setNoCombineRepair()));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<MicroMaterialComponent>> MICRO_MATERIAL_COMPONENT = DATA_COMPONENTS.register("micro_material", () ->
            DataComponentType.<MicroMaterialComponent>builder()
                    .persistent(MicroMaterialComponent.CODEC)
                    .networkSynchronized(MicroMaterialComponent.STREAM_CODEC)
                    .build()
    );

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<SawComponent>> SAW_COMPONENT = DATA_COMPONENTS.register("saw", () ->
            DataComponentType.<SawComponent>builder()
                    .persistent(SawComponent.CODEC)
                    .networkSynchronized(SawComponent.STREAM_CODEC)
                    .build()
    );

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MICRO_TAB = TABS.register("microblocks", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.cb_microblock"))
            .icon(() -> ItemMicroBlock.create(1, 2, MicroMaterial.REGISTRY.getValue(BlockMicroMaterial.makeMaterialKey(Blocks.GRASS_BLOCK.defaultBlockState()))))
            .displayItems((p, o) -> {
                for (StandardMicroFactory factory : StandardMicroFactory.FACTORIES.values()) {
                    for (int size : new int[] { 1, 2, 4 }) {
                        for (MicroMaterial material : MicroMaterial.REGISTRY) {
                            o.accept(ItemMicroBlock.create(factory.factoryId, size, material));
                        }
                    }
                }
            })
            .withSearchBar()
            .build()
    );

    public static final DeferredHolder<MultipartType<?>, FaceMicroFactory> FACE_MICROBLOCK_PART = MULTIPART_TYPES.register("face", FaceMicroFactory::new);
    public static final DeferredHolder<MultipartType<?>, HollowMicroFactory> HOLLOW_MICROBLOCK_PART = MULTIPART_TYPES.register("hollow", HollowMicroFactory::new);
    public static final DeferredHolder<MultipartType<?>, CornerMicroFactory> CORNER_MICROBLOCK_PART = MULTIPART_TYPES.register("corner", CornerMicroFactory::new);
    public static final DeferredHolder<MultipartType<?>, EdgeMicroFactory> EDGE_MICROBLOCK_PART = MULTIPART_TYPES.register("edge", EdgeMicroFactory::new);
    public static final DeferredHolder<MultipartType<?>, PostMicroblockFactory> POST_MICROBLOCK_PART = MULTIPART_TYPES.register("post", PostMicroblockFactory::new);

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<MicroRecipe>> MICRO_RECIPE_SERIALIZER = RECIPE_SERIALIZERS.register("microblock", () ->
            new RecipeSerializer<>(
                    MicroRecipe.CODEC,
                    MicroRecipe.STREAM_CODEC
            ));

    public static boolean netheriteSawCutsEverything;

    public static void init(IEventBus modBus) {
        LOCK.lock();

        loadConfig();

        ITEMS.register(modBus);
        DATA_COMPONENTS.register(modBus);
        TABS.register(modBus);
        MULTIPART_TYPES.register(modBus);
        RECIPE_SERIALIZERS.register(modBus);
        modBus.addListener(CBMicroblockModContent::onCreativeTabBuild);
        modBus.addListener(CBMicroblockModContent::onRegisterMicroMaterials);
        modBus.addListener(CBMicroblockModContent::onProcessIMC);
    }

    private static void loadConfig() {
        ConfigCategory general = CBMicroblock.config.getCategory("general");

        general.getValue("netheriteSawCutsEverything")
                .setComment(
                        "If true, Netherite saws will cut any material without a tier check.",
                        "Useful if another mod adds materials above Netherite."
                )
                .setDefaultBoolean(true)
                .syncTagToClient()
                .onSync((tag, reason) -> netheriteSawCutsEverything = tag.getBoolean());

        general.save();
        general.forceSync();

        ConfigSyncManager.registerSync(Identifier.fromNamespaceAndPath(CBMicroblock.MOD_ID, "general"), general);
    }

    private static void onCreativeTabBuild(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(STONE_SAW.get());
            event.accept(IRON_SAW.get());
            event.accept(GOLD_SAW.get());
            event.accept(DIAMOND_SAW.get());
            event.accept(NETHERITE_SAW.get());
        }
        if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            event.accept(STONE_ROD_ITEM.get());
        }
    }

    private static void onProcessIMC(InterModProcessEvent event) {
        processIMC(event);
        MicroMaterialConfig.parse(Paths.get("config", "custom-micromaterials.cfg"));
    }

    private static void onRegisterMicroMaterials(RegisterEvent event) {
        // Note: Intentionally kept in same order as Blocks class
        event.register(MicroMaterial.MICRO_MATERIAL_TYPES, r -> {
            registerMaterial(r, new BlockMicroMaterial(Blocks.STONE));
            registerMaterial(r, new BlockMicroMaterial(Blocks.GRANITE));
            registerMaterial(r, new BlockMicroMaterial(Blocks.POLISHED_GRANITE));
            registerMaterial(r, new BlockMicroMaterial(Blocks.DIORITE));
            registerMaterial(r, new BlockMicroMaterial(Blocks.POLISHED_DIORITE));
            registerMaterial(r, new BlockMicroMaterial(Blocks.ANDESITE));
            registerMaterial(r, new BlockMicroMaterial(Blocks.POLISHED_ANDESITE));
            registerMaterial(r, new BlockMicroMaterial(Blocks.GRASS_BLOCK));
            registerMaterial(r, new BlockMicroMaterial(Blocks.DIRT));
            registerMaterial(r, new BlockMicroMaterial(Blocks.COARSE_DIRT));
            registerMaterial(r, new BlockMicroMaterial(Blocks.PODZOL));
            registerMaterial(r, new BlockMicroMaterial(Blocks.COBBLESTONE));
            registerMaterial(r, new BlockMicroMaterial(Blocks.OAK_PLANKS));
            registerMaterial(r, new BlockMicroMaterial(Blocks.SPRUCE_PLANKS));
            registerMaterial(r, new BlockMicroMaterial(Blocks.BIRCH_PLANKS));
            registerMaterial(r, new BlockMicroMaterial(Blocks.JUNGLE_PLANKS));
            registerMaterial(r, new BlockMicroMaterial(Blocks.ACACIA_PLANKS));
            registerMaterial(r, new BlockMicroMaterial(Blocks.CHERRY_PLANKS));
            registerMaterial(r, new BlockMicroMaterial(Blocks.DARK_OAK_PLANKS));
            registerMaterial(r, new BlockMicroMaterial(Blocks.MANGROVE_PLANKS));
            registerMaterial(r, new BlockMicroMaterial(Blocks.BAMBOO_PLANKS));
            registerMaterial(r, new BlockMicroMaterial(Blocks.BAMBOO_MOSAIC));
            registerMaterial(r, new BlockMicroMaterial(Blocks.SAND)); //TODO Gravity?
            registerMaterial(r, new BlockMicroMaterial(Blocks.RED_SAND)); //TODO Gravity?
            registerMaterial(r, new BlockMicroMaterial(Blocks.GRAVEL));
            registerMaterial(r, new BlockMicroMaterial(Blocks.GOLD_ORE));
            registerMaterial(r, new BlockMicroMaterial(Blocks.DEEPSLATE_GOLD_ORE));
            registerMaterial(r, new BlockMicroMaterial(Blocks.IRON_ORE));
            registerMaterial(r, new BlockMicroMaterial(Blocks.DEEPSLATE_IRON_ORE));
            registerMaterial(r, new BlockMicroMaterial(Blocks.COAL_ORE));
            registerMaterial(r, new BlockMicroMaterial(Blocks.DEEPSLATE_COAL_ORE));
            registerMaterial(r, new BlockMicroMaterial(Blocks.NETHER_GOLD_ORE));
            registerMaterial(r, new BlockMicroMaterial(Blocks.OAK_LOG));
            registerMaterial(r, new BlockMicroMaterial(Blocks.SPRUCE_LOG));
            registerMaterial(r, new BlockMicroMaterial(Blocks.BIRCH_LOG));
            registerMaterial(r, new BlockMicroMaterial(Blocks.JUNGLE_LOG));
            registerMaterial(r, new BlockMicroMaterial(Blocks.ACACIA_LOG));
            registerMaterial(r, new BlockMicroMaterial(Blocks.CHERRY_LOG));
            registerMaterial(r, new BlockMicroMaterial(Blocks.DARK_OAK_LOG));
            registerMaterial(r, new BlockMicroMaterial(Blocks.MANGROVE_LOG));
            registerMaterial(r, new BlockMicroMaterial(Blocks.MANGROVE_ROOTS));
            registerMaterial(r, new BlockMicroMaterial(Blocks.MUDDY_MANGROVE_ROOTS));
            registerMaterial(r, new BlockMicroMaterial(Blocks.BAMBOO_BLOCK));
            registerMaterial(r, new BlockMicroMaterial(Blocks.STRIPPED_SPRUCE_LOG));
            registerMaterial(r, new BlockMicroMaterial(Blocks.STRIPPED_BIRCH_LOG));
            registerMaterial(r, new BlockMicroMaterial(Blocks.STRIPPED_JUNGLE_LOG));
            registerMaterial(r, new BlockMicroMaterial(Blocks.STRIPPED_ACACIA_LOG));
            registerMaterial(r, new BlockMicroMaterial(Blocks.STRIPPED_CHERRY_LOG));
            registerMaterial(r, new BlockMicroMaterial(Blocks.STRIPPED_DARK_OAK_LOG));
            registerMaterial(r, new BlockMicroMaterial(Blocks.STRIPPED_OAK_LOG));
            registerMaterial(r, new BlockMicroMaterial(Blocks.STRIPPED_MANGROVE_LOG));
            registerMaterial(r, new BlockMicroMaterial(Blocks.STRIPPED_BAMBOO_BLOCK));
            registerMaterial(r, new BlockMicroMaterial(Blocks.OAK_WOOD));
            registerMaterial(r, new BlockMicroMaterial(Blocks.SPRUCE_WOOD));
            registerMaterial(r, new BlockMicroMaterial(Blocks.BIRCH_WOOD));
            registerMaterial(r, new BlockMicroMaterial(Blocks.JUNGLE_WOOD));
            registerMaterial(r, new BlockMicroMaterial(Blocks.ACACIA_WOOD));
            registerMaterial(r, new BlockMicroMaterial(Blocks.CHERRY_WOOD));
            registerMaterial(r, new BlockMicroMaterial(Blocks.DARK_OAK_WOOD));
            registerMaterial(r, new BlockMicroMaterial(Blocks.MANGROVE_WOOD));
            registerMaterial(r, new BlockMicroMaterial(Blocks.STRIPPED_OAK_WOOD));
            registerMaterial(r, new BlockMicroMaterial(Blocks.STRIPPED_SPRUCE_WOOD));
            registerMaterial(r, new BlockMicroMaterial(Blocks.STRIPPED_BIRCH_WOOD));
            registerMaterial(r, new BlockMicroMaterial(Blocks.STRIPPED_JUNGLE_WOOD));
            registerMaterial(r, new BlockMicroMaterial(Blocks.STRIPPED_ACACIA_WOOD));
            registerMaterial(r, new BlockMicroMaterial(Blocks.STRIPPED_CHERRY_WOOD));
            registerMaterial(r, new BlockMicroMaterial(Blocks.STRIPPED_DARK_OAK_WOOD));
            registerMaterial(r, new BlockMicroMaterial(Blocks.STRIPPED_MANGROVE_WOOD));
            registerMaterial(r, new BlockMicroMaterial(Blocks.OAK_LEAVES));
            registerMaterial(r, new BlockMicroMaterial(Blocks.SPRUCE_LEAVES));
            registerMaterial(r, new BlockMicroMaterial(Blocks.BIRCH_LEAVES));
            registerMaterial(r, new BlockMicroMaterial(Blocks.JUNGLE_LEAVES));
            registerMaterial(r, new BlockMicroMaterial(Blocks.ACACIA_LEAVES));
            registerMaterial(r, new BlockMicroMaterial(Blocks.CHERRY_LEAVES));
            registerMaterial(r, new BlockMicroMaterial(Blocks.DARK_OAK_LEAVES));
            registerMaterial(r, new BlockMicroMaterial(Blocks.MANGROVE_LEAVES));
            registerMaterial(r, new BlockMicroMaterial(Blocks.AZALEA_LEAVES));
            registerMaterial(r, new BlockMicroMaterial(Blocks.FLOWERING_AZALEA_LEAVES));
            registerMaterial(r, new BlockMicroMaterial(Blocks.SPONGE));
            registerMaterial(r, new BlockMicroMaterial(Blocks.WET_SPONGE));
            registerMaterial(r, new BlockMicroMaterial(Blocks.GLASS));
            registerMaterial(r, new BlockMicroMaterial(Blocks.LAPIS_ORE));
            registerMaterial(r, new BlockMicroMaterial(Blocks.DEEPSLATE_LAPIS_ORE));
            registerMaterial(r, new BlockMicroMaterial(Blocks.LAPIS_BLOCK));
            registerMaterial(r, new BlockMicroMaterial(Blocks.SANDSTONE));
            registerMaterial(r, new BlockMicroMaterial(Blocks.CHISELED_SANDSTONE));
            registerMaterial(r, new BlockMicroMaterial(Blocks.CUT_SANDSTONE));
            registerMaterial(r, new BlockMicroMaterial(Blocks.WOOL.white()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.WOOL.orange()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.WOOL.magenta()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.WOOL.lightBlue()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.WOOL.yellow()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.WOOL.lime()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.WOOL.pink()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.WOOL.gray()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.WOOL.lightGray()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.WOOL.cyan()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.WOOL.purple()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.WOOL.blue()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.WOOL.brown()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.WOOL.green()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.WOOL.red()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.WOOL.black()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.GOLD_BLOCK));
            registerMaterial(r, new BlockMicroMaterial(Blocks.IRON_BLOCK));
            registerMaterial(r, new BlockMicroMaterial(Blocks.BRICKS));
            registerMaterial(r, new BlockMicroMaterial(Blocks.TNT)); //TODO, make explode?
            registerMaterial(r, new BlockMicroMaterial(Blocks.BOOKSHELF));
            registerMaterial(r, new BlockMicroMaterial(Blocks.CHISELED_BOOKSHELF));
            registerMaterial(r, new BlockMicroMaterial(Blocks.MOSSY_COBBLESTONE));
            registerMaterial(r, new BlockMicroMaterial(Blocks.OBSIDIAN));
            registerMaterial(r, new BlockMicroMaterial(Blocks.DIAMOND_ORE));
            registerMaterial(r, new BlockMicroMaterial(Blocks.DEEPSLATE_DIAMOND_ORE));
            registerMaterial(r, new BlockMicroMaterial(Blocks.DIAMOND_BLOCK));
            registerMaterial(r, new BlockMicroMaterial(Blocks.CRAFTING_TABLE)); //TODO Actually function?
            registerMaterial(r, new BlockMicroMaterial(Blocks.REDSTONE_ORE));
            registerMaterial(r, new BlockMicroMaterial(Blocks.DEEPSLATE_REDSTONE_ORE));
            registerMaterial(r, new BlockMicroMaterial(Blocks.ICE));
            registerMaterial(r, new BlockMicroMaterial(Blocks.SNOW_BLOCK));
            registerMaterial(r, new BlockMicroMaterial(Blocks.CLAY));
            registerMaterial(r, new BlockMicroMaterial(Blocks.PUMPKIN));
            registerMaterial(r, new BlockMicroMaterial(Blocks.NETHERRACK));
            registerMaterial(r, new BlockMicroMaterial(Blocks.SOUL_SAND));
            registerMaterial(r, new BlockMicroMaterial(Blocks.SOUL_SOIL));
            registerMaterial(r, new BlockMicroMaterial(Blocks.BASALT));
            registerMaterial(r, new BlockMicroMaterial(Blocks.POLISHED_BASALT));
            registerMaterial(r, new BlockMicroMaterial(Blocks.GLOWSTONE));
            registerMaterial(r, new BlockMicroMaterial(Blocks.CARVED_PUMPKIN));
            registerMaterial(r, new BlockMicroMaterial(Blocks.JACK_O_LANTERN));
            registerMaterial(r, new BlockMicroMaterial(Blocks.STAINED_GLASS.white()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.STAINED_GLASS.orange()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.STAINED_GLASS.magenta()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.STAINED_GLASS.lightBlue()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.STAINED_GLASS.yellow()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.STAINED_GLASS.lime()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.STAINED_GLASS.pink()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.STAINED_GLASS.gray()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.STAINED_GLASS.lightGray()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.STAINED_GLASS.cyan()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.STAINED_GLASS.purple()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.STAINED_GLASS.blue()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.STAINED_GLASS.brown()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.STAINED_GLASS.green()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.STAINED_GLASS.red()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.STAINED_GLASS.black()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.STONE_BRICKS));
            registerMaterial(r, new BlockMicroMaterial(Blocks.MOSSY_STONE_BRICKS));
            registerMaterial(r, new BlockMicroMaterial(Blocks.CRACKED_STONE_BRICKS));
            registerMaterial(r, new BlockMicroMaterial(Blocks.CHISELED_STONE_BRICKS));
            registerMaterial(r, new BlockMicroMaterial(Blocks.PACKED_MUD));
            registerMaterial(r, new BlockMicroMaterial(Blocks.MUD_BRICKS));
            registerMaterial(r, new BlockMicroMaterial(Blocks.BROWN_MUSHROOM_BLOCK));
            registerMaterial(r, new BlockMicroMaterial(Blocks.RED_MUSHROOM_BLOCK));
            registerMaterial(r, new BlockMicroMaterial(Blocks.MUSHROOM_STEM));
            registerMaterial(r, new BlockMicroMaterial(Blocks.MELON));
            registerMaterial(r, new BlockMicroMaterial(Blocks.MYCELIUM));
            registerMaterial(r, new BlockMicroMaterial(Blocks.NETHER_BRICKS));
            registerMaterial(r, new BlockMicroMaterial(Blocks.END_STONE));
            registerMaterial(r, new BlockMicroMaterial(Blocks.REDSTONE_LAMP.defaultBlockState().setValue(RedstoneLampBlock.LIT, true))); //?
            registerMaterial(r, new BlockMicroMaterial(Blocks.EMERALD_ORE));
            registerMaterial(r, new BlockMicroMaterial(Blocks.DEEPSLATE_EMERALD_ORE));
            registerMaterial(r, new BlockMicroMaterial(Blocks.EMERALD_BLOCK));
            registerMaterial(r, new BlockMicroMaterial(Blocks.REDSTONE_BLOCK));
            registerMaterial(r, new BlockMicroMaterial(Blocks.NETHER_QUARTZ_ORE));
            registerMaterial(r, new BlockMicroMaterial(Blocks.QUARTZ_BLOCK));
            registerMaterial(r, new BlockMicroMaterial(Blocks.CHISELED_QUARTZ_BLOCK));
            registerMaterial(r, new BlockMicroMaterial(Blocks.QUARTZ_PILLAR));
            registerMaterial(r, new BlockMicroMaterial(Blocks.DYED_TERRACOTTA.white()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.DYED_TERRACOTTA.orange()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.DYED_TERRACOTTA.magenta()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.DYED_TERRACOTTA.lightBlue()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.DYED_TERRACOTTA.yellow()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.DYED_TERRACOTTA.lime()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.DYED_TERRACOTTA.pink()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.DYED_TERRACOTTA.gray()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.DYED_TERRACOTTA.lightGray()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.DYED_TERRACOTTA.cyan()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.DYED_TERRACOTTA.purple()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.DYED_TERRACOTTA.blue()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.DYED_TERRACOTTA.brown()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.DYED_TERRACOTTA.green()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.DYED_TERRACOTTA.red()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.DYED_TERRACOTTA.black()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.SLIME_BLOCK));
            registerMaterial(r, new BlockMicroMaterial(Blocks.PRISMARINE));
            registerMaterial(r, new BlockMicroMaterial(Blocks.PRISMARINE_BRICKS));
            registerMaterial(r, new BlockMicroMaterial(Blocks.DARK_PRISMARINE));
            registerMaterial(r, new BlockMicroMaterial(Blocks.SEA_LANTERN));
            registerMaterial(r, new BlockMicroMaterial(Blocks.HAY_BLOCK));
            registerMaterial(r, new BlockMicroMaterial(Blocks.TERRACOTTA));
            registerMaterial(r, new BlockMicroMaterial(Blocks.COAL_BLOCK));
            registerMaterial(r, new BlockMicroMaterial(Blocks.PACKED_ICE));
            registerMaterial(r, new BlockMicroMaterial(Blocks.RED_SANDSTONE));
            registerMaterial(r, new BlockMicroMaterial(Blocks.CHISELED_RED_SANDSTONE));
            registerMaterial(r, new BlockMicroMaterial(Blocks.CUT_RED_SANDSTONE));
            registerMaterial(r, new BlockMicroMaterial(Blocks.SMOOTH_STONE));
            registerMaterial(r, new BlockMicroMaterial(Blocks.SMOOTH_SANDSTONE));
            registerMaterial(r, new BlockMicroMaterial(Blocks.SMOOTH_QUARTZ));
            registerMaterial(r, new BlockMicroMaterial(Blocks.SMOOTH_RED_SANDSTONE));
            registerMaterial(r, new BlockMicroMaterial(Blocks.PURPUR_BLOCK));
            registerMaterial(r, new BlockMicroMaterial(Blocks.PURPUR_PILLAR));
            registerMaterial(r, new BlockMicroMaterial(Blocks.END_STONE_BRICKS));
            registerMaterial(r, new BlockMicroMaterial(Blocks.DIRT_PATH));
            registerMaterial(r, new BlockMicroMaterial(Blocks.MAGMA_BLOCK)); //TODO Burn?
            registerMaterial(r, new BlockMicroMaterial(Blocks.NETHER_WART_BLOCK));
            registerMaterial(r, new BlockMicroMaterial(Blocks.RED_NETHER_BRICKS));
            registerMaterial(r, new BlockMicroMaterial(Blocks.BONE_BLOCK));
            registerMaterial(r, new BlockMicroMaterial(Blocks.GLAZED_TERRACOTTA.white()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.GLAZED_TERRACOTTA.orange()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.GLAZED_TERRACOTTA.magenta()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.GLAZED_TERRACOTTA.lightBlue()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.GLAZED_TERRACOTTA.yellow()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.GLAZED_TERRACOTTA.lime()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.GLAZED_TERRACOTTA.pink()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.GLAZED_TERRACOTTA.gray()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.GLAZED_TERRACOTTA.lightGray()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.GLAZED_TERRACOTTA.cyan()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.GLAZED_TERRACOTTA.purple()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.GLAZED_TERRACOTTA.blue()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.GLAZED_TERRACOTTA.brown()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.GLAZED_TERRACOTTA.green()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.GLAZED_TERRACOTTA.red()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.GLAZED_TERRACOTTA.black()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.CONCRETE.white()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.CONCRETE.orange()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.CONCRETE.magenta()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.CONCRETE.lightBlue()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.CONCRETE.yellow()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.CONCRETE.lime()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.CONCRETE.pink()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.CONCRETE.gray()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.CONCRETE.lightGray()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.CONCRETE.cyan()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.CONCRETE.purple()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.CONCRETE.blue()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.CONCRETE.brown()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.CONCRETE.green()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.CONCRETE.red()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.CONCRETE.black()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.CONCRETE_POWDER.white())); //TODO Gravity -> Concrete?
            registerMaterial(r, new BlockMicroMaterial(Blocks.CONCRETE_POWDER.orange())); //TODO Gravity -> Concrete?
            registerMaterial(r, new BlockMicroMaterial(Blocks.CONCRETE_POWDER.magenta())); //TODO Gravity -> Concrete?
            registerMaterial(r, new BlockMicroMaterial(Blocks.CONCRETE_POWDER.lightBlue())); //TODO Gravity -> Concrete?
            registerMaterial(r, new BlockMicroMaterial(Blocks.CONCRETE_POWDER.yellow())); //TODO Gravity -> Concrete?
            registerMaterial(r, new BlockMicroMaterial(Blocks.CONCRETE_POWDER.lime())); //TODO Gravity -> Concrete?
            registerMaterial(r, new BlockMicroMaterial(Blocks.CONCRETE_POWDER.pink())); //TODO Gravity -> Concrete?
            registerMaterial(r, new BlockMicroMaterial(Blocks.CONCRETE_POWDER.gray())); //TODO Gravity -> Concrete?
            registerMaterial(r, new BlockMicroMaterial(Blocks.CONCRETE_POWDER.lightGray())); //TODO Gravity -> Concrete?
            registerMaterial(r, new BlockMicroMaterial(Blocks.CONCRETE_POWDER.cyan())); //TODO Gravity -> Concrete?
            registerMaterial(r, new BlockMicroMaterial(Blocks.CONCRETE_POWDER.purple())); //TODO Gravity -> Concrete?
            registerMaterial(r, new BlockMicroMaterial(Blocks.CONCRETE_POWDER.blue())); //TODO Gravity -> Concrete?
            registerMaterial(r, new BlockMicroMaterial(Blocks.CONCRETE_POWDER.brown())); //TODO Gravity -> Concrete?
            registerMaterial(r, new BlockMicroMaterial(Blocks.CONCRETE_POWDER.green())); //TODO Gravity -> Concrete?
            registerMaterial(r, new BlockMicroMaterial(Blocks.CONCRETE_POWDER.red())); //TODO Gravity -> Concrete?
            registerMaterial(r, new BlockMicroMaterial(Blocks.CONCRETE_POWDER.black())); //TODO Gravity -> Concrete?
            registerMaterial(r, new BlockMicroMaterial(Blocks.DRIED_KELP_BLOCK));
            registerMaterial(r, new BlockMicroMaterial(Blocks.DEAD_TUBE_CORAL_BLOCK));
            registerMaterial(r, new BlockMicroMaterial(Blocks.DEAD_BRAIN_CORAL_BLOCK));
            registerMaterial(r, new BlockMicroMaterial(Blocks.DEAD_BUBBLE_CORAL_BLOCK));
            registerMaterial(r, new BlockMicroMaterial(Blocks.DEAD_FIRE_CORAL_BLOCK));
            registerMaterial(r, new BlockMicroMaterial(Blocks.DEAD_HORN_CORAL_BLOCK));
            registerMaterial(r, new BlockMicroMaterial(Blocks.TUBE_CORAL_BLOCK)); //TODO Dies out of water
            registerMaterial(r, new BlockMicroMaterial(Blocks.BRAIN_CORAL_BLOCK)); //TODO Dies out of water
            registerMaterial(r, new BlockMicroMaterial(Blocks.BUBBLE_CORAL_BLOCK)); //TODO Dies out of water
            registerMaterial(r, new BlockMicroMaterial(Blocks.FIRE_CORAL_BLOCK)); //TODO Dies out of water
            registerMaterial(r, new BlockMicroMaterial(Blocks.HORN_CORAL_BLOCK)); //TODO Dies out of water
            registerMaterial(r, new BlockMicroMaterial(Blocks.BLUE_ICE)); //TODO speed
            registerMaterial(r, new BlockMicroMaterial(Blocks.WARPED_STEM));
            registerMaterial(r, new BlockMicroMaterial(Blocks.STRIPPED_WARPED_STEM));
            registerMaterial(r, new BlockMicroMaterial(Blocks.WARPED_HYPHAE));
            registerMaterial(r, new BlockMicroMaterial(Blocks.STRIPPED_WARPED_HYPHAE));
            registerMaterial(r, new BlockMicroMaterial(Blocks.WARPED_NYLIUM));
            registerMaterial(r, new BlockMicroMaterial(Blocks.WARPED_WART_BLOCK));
            registerMaterial(r, new BlockMicroMaterial(Blocks.CRIMSON_STEM));
            registerMaterial(r, new BlockMicroMaterial(Blocks.STRIPPED_CRIMSON_STEM));
            registerMaterial(r, new BlockMicroMaterial(Blocks.CRIMSON_HYPHAE));
            registerMaterial(r, new BlockMicroMaterial(Blocks.STRIPPED_CRIMSON_HYPHAE));
            registerMaterial(r, new BlockMicroMaterial(Blocks.CRIMSON_NYLIUM));
            registerMaterial(r, new BlockMicroMaterial(Blocks.CRIMSON_PLANKS));
            registerMaterial(r, new BlockMicroMaterial(Blocks.WARPED_PLANKS));
            registerMaterial(r, new BlockMicroMaterial(Blocks.HONEY_BLOCK));
            registerMaterial(r, new BlockMicroMaterial(Blocks.HONEYCOMB_BLOCK));
            registerMaterial(r, new BlockMicroMaterial(Blocks.NETHERITE_BLOCK));
            registerMaterial(r, new BlockMicroMaterial(Blocks.ANCIENT_DEBRIS));
            registerMaterial(r, new BlockMicroMaterial(Blocks.CRYING_OBSIDIAN));
            registerMaterial(r, new BlockMicroMaterial(Blocks.LODESTONE));
            registerMaterial(r, new BlockMicroMaterial(Blocks.BLACKSTONE));
            registerMaterial(r, new BlockMicroMaterial(Blocks.POLISHED_BLACKSTONE));
            registerMaterial(r, new BlockMicroMaterial(Blocks.POLISHED_BLACKSTONE_BRICKS));
            registerMaterial(r, new BlockMicroMaterial(Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS));
            registerMaterial(r, new BlockMicroMaterial(Blocks.CHISELED_POLISHED_BLACKSTONE));
            registerMaterial(r, new BlockMicroMaterial(Blocks.GILDED_BLACKSTONE));
            registerMaterial(r, new BlockMicroMaterial(Blocks.CHISELED_NETHER_BRICKS));
            registerMaterial(r, new BlockMicroMaterial(Blocks.CRACKED_NETHER_BRICKS));
            registerMaterial(r, new BlockMicroMaterial(Blocks.QUARTZ_BRICKS));
            registerMaterial(r, new BlockMicroMaterial(Blocks.AMETHYST_BLOCK));
            registerMaterial(r, new BlockMicroMaterial(Blocks.TUFF));
            registerMaterial(r, new BlockMicroMaterial(Blocks.POLISHED_TUFF));
            registerMaterial(r, new BlockMicroMaterial(Blocks.CHISELED_TUFF));
            registerMaterial(r, new BlockMicroMaterial(Blocks.TUFF_BRICKS));
            registerMaterial(r, new BlockMicroMaterial(Blocks.CHISELED_TUFF_BRICKS));
            registerMaterial(r, new BlockMicroMaterial(Blocks.SULFUR));
            registerMaterial(r, new BlockMicroMaterial(Blocks.POLISHED_SULFUR));
            registerMaterial(r, new BlockMicroMaterial(Blocks.SULFUR_BRICKS));
            registerMaterial(r, new BlockMicroMaterial(Blocks.CHISELED_SULFUR));
            registerMaterial(r, new BlockMicroMaterial(Blocks.CINNABAR));
            registerMaterial(r, new BlockMicroMaterial(Blocks.POLISHED_CINNABAR));
            registerMaterial(r, new BlockMicroMaterial(Blocks.CINNABAR_BRICKS));
            registerMaterial(r, new BlockMicroMaterial(Blocks.CHISELED_CINNABAR));
            registerMaterial(r, new BlockMicroMaterial(Blocks.CALCITE));
            registerMaterial(r, new BlockMicroMaterial(Blocks.TINTED_GLASS));
            registerMaterial(r, new BlockMicroMaterial(Blocks.SCULK));
            registerMaterial(r, new BlockMicroMaterial(Blocks.SCULK_CATALYST));
            registerMaterial(r, new BlockMicroMaterial(Blocks.COPPER_BLOCK.weathering().unaffected()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.COPPER_BLOCK.weathering().exposed()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.COPPER_BLOCK.weathering().weathered()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.COPPER_BLOCK.weathering().oxidized()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.COPPER_BLOCK.waxed().unaffected()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.COPPER_BLOCK.waxed().exposed()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.COPPER_BLOCK.waxed().weathered()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.COPPER_BLOCK.waxed().oxidized()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.COPPER_ORE));
            registerMaterial(r, new BlockMicroMaterial(Blocks.DEEPSLATE_COPPER_ORE));
            registerMaterial(r, new BlockMicroMaterial(Blocks.CUT_COPPER.weathering().unaffected()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.CUT_COPPER.weathering().exposed()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.CUT_COPPER.weathering().weathered()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.CUT_COPPER.weathering().oxidized()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.CUT_COPPER.waxed().unaffected()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.CUT_COPPER.waxed().exposed()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.CUT_COPPER.waxed().weathered()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.CUT_COPPER.waxed().oxidized()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.CHISELED_COPPER.weathering().unaffected()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.CHISELED_COPPER.weathering().exposed()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.CHISELED_COPPER.weathering().weathered()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.CHISELED_COPPER.weathering().oxidized()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.CHISELED_COPPER.waxed().unaffected()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.CHISELED_COPPER.waxed().exposed()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.CHISELED_COPPER.waxed().weathered()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.CHISELED_COPPER.waxed().oxidized()));
            registerMaterial(r, new BlockMicroMaterial(Blocks.COPPER_BULB.weathering().unaffected().defaultBlockState().setValue(CopperBulbBlock.LIT, true)));  //TODO Do these even make sense?
            registerMaterial(r, new BlockMicroMaterial(Blocks.COPPER_BULB.weathering().exposed().defaultBlockState().setValue(CopperBulbBlock.LIT, true)));
            registerMaterial(r, new BlockMicroMaterial(Blocks.COPPER_BULB.weathering().weathered().defaultBlockState().setValue(CopperBulbBlock.LIT, true)));
            registerMaterial(r, new BlockMicroMaterial(Blocks.COPPER_BULB.weathering().oxidized().defaultBlockState().setValue(CopperBulbBlock.LIT, true)));
            registerMaterial(r, new BlockMicroMaterial(Blocks.COPPER_BULB.waxed().unaffected().defaultBlockState().setValue(CopperBulbBlock.LIT, true)));
            registerMaterial(r, new BlockMicroMaterial(Blocks.COPPER_BULB.waxed().exposed().defaultBlockState().setValue(CopperBulbBlock.LIT, true)));
            registerMaterial(r, new BlockMicroMaterial(Blocks.COPPER_BULB.waxed().weathered().defaultBlockState().setValue(CopperBulbBlock.LIT, true)));
            registerMaterial(r, new BlockMicroMaterial(Blocks.COPPER_BULB.waxed().oxidized().defaultBlockState().setValue(CopperBulbBlock.LIT, true)));
            registerMaterial(r, new BlockMicroMaterial(Blocks.DRIPSTONE_BLOCK));
            registerMaterial(r, new BlockMicroMaterial(Blocks.ROOTED_DIRT));
            registerMaterial(r, new BlockMicroMaterial(Blocks.MUD));
            registerMaterial(r, new BlockMicroMaterial(Blocks.DEEPSLATE));
            registerMaterial(r, new BlockMicroMaterial(Blocks.COBBLED_DEEPSLATE));
            registerMaterial(r, new BlockMicroMaterial(Blocks.POLISHED_DEEPSLATE));
            registerMaterial(r, new BlockMicroMaterial(Blocks.DEEPSLATE_TILES));
            registerMaterial(r, new BlockMicroMaterial(Blocks.DEEPSLATE_BRICKS));
            registerMaterial(r, new BlockMicroMaterial(Blocks.CHISELED_DEEPSLATE));
            registerMaterial(r, new BlockMicroMaterial(Blocks.CRACKED_DEEPSLATE_BRICKS));
            registerMaterial(r, new BlockMicroMaterial(Blocks.CRACKED_DEEPSLATE_TILES));
            registerMaterial(r, new BlockMicroMaterial(Blocks.SMOOTH_BASALT));
            registerMaterial(r, new BlockMicroMaterial(Blocks.RAW_IRON_BLOCK));
            registerMaterial(r, new BlockMicroMaterial(Blocks.RAW_COPPER_BLOCK));
            registerMaterial(r, new BlockMicroMaterial(Blocks.RAW_GOLD_BLOCK));
            registerMaterial(r, new BlockMicroMaterial(Blocks.OCHRE_FROGLIGHT));
            registerMaterial(r, new BlockMicroMaterial(Blocks.VERDANT_FROGLIGHT));
            registerMaterial(r, new BlockMicroMaterial(Blocks.PEARLESCENT_FROGLIGHT));
            registerMaterial(r, new BlockMicroMaterial(Blocks.REINFORCED_DEEPSLATE));
        });
    }

    private static void registerMaterial(RegisterEvent.RegisterHelper<MicroMaterial> r, BlockMicroMaterial material) {
        r.register(BlockMicroMaterial.makeMaterialKey(material.state), material);
    }

    private static void processIMC(InterModProcessEvent event) {
        MappedRegistry<MicroMaterial> registry = (MappedRegistry<MicroMaterial>) MicroMaterial.REGISTRY;
        registry.unfreeze(false);
        event.getIMCStream().forEach(e -> {
            if (!e.method().equals("micro_material")) return;

            String sender = e.senderModId();
            Object sent = e.messageSupplier().get();
            BlockMicroMaterial material;
            if (sent instanceof Block b) {
                material = new BlockMicroMaterial(b);
            } else if (sent instanceof BlockState s) {
                material = new BlockMicroMaterial(s);
            } else {
                LOGGER.error(
                        "Mod {} tried to register a MicroMaterial with an invalid message. Object: '{}', Class: '{}'. IMC only supports Block or BlockState messages.",
                        sender,
                        sent,
                        sent != null ? sent.getClass().getName() : null
                );
                return;
            }

            Identifier key = BlockMicroMaterial.makeMaterialKey(material.state);
            if (registry.containsKey(key)) {
                LOGGER.warn("Mod '{}' tried to register a duplicate MicroMaterial. '{}'. Ignoring.", sender, key);
                return;
            }
            Registry.register(registry, key, material);
        });
        registry.freeze();
    }
}
