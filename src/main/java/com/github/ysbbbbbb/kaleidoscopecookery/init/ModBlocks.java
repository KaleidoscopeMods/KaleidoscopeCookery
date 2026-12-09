package com.github.ysbbbbbb.kaleidoscopecookery.init;

import com.github.ysbbbbbb.kaleidoscopecookery.KaleidoscopeCookery;
import com.github.ysbbbbbb.kaleidoscopecookery.block.crop.*;
import com.github.ysbbbbbb.kaleidoscopecookery.block.decoration.*;
import com.github.ysbbbbbb.kaleidoscopecookery.block.drink.ClayPotMilkTeaBlock;
import com.github.ysbbbbbb.kaleidoscopecookery.block.drink.EmptyCupBlock;
import com.github.ysbbbbbb.kaleidoscopecookery.block.food.ColdCutHamSlicesBlock;
import com.github.ysbbbbbb.kaleidoscopecookery.block.food.FoodBiteThreeByThreeBlock;
import com.github.ysbbbbbb.kaleidoscopecookery.block.kitchen.*;
import com.github.ysbbbbbb.kaleidoscopecookery.block.misc.*;
import com.github.ysbbbbbb.kaleidoscopecookery.blockentity.decoration.*;
import com.github.ysbbbbbb.kaleidoscopecookery.blockentity.food.ColdCutHamSlicesBlockEntity;
import com.github.ysbbbbbb.kaleidoscopecookery.blockentity.kitchen.*;
import com.github.ysbbbbbb.kaleidoscopecookery.blockentity.misc.TrashCanBlockEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, KaleidoscopeCookery.MOD_ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, KaleidoscopeCookery.MOD_ID);

    public static RegistryObject<Block> STOVE = BLOCKS.register("stove", StoveBlock::new);
    public static RegistryObject<Block> POT = BLOCKS.register("pot", PotBlock::new);
    public static RegistryObject<Block> STOCKPOT = BLOCKS.register("stockpot", StockpotBlock::new);
    public static RegistryObject<Block> FRUIT_BASKET = BLOCKS.register("fruit_basket", FruitBasketBlock::new);
    public static RegistryObject<Block> CHOPPING_BOARD = BLOCKS.register("chopping_board", ChoppingBoardBlock::new);
    public static RegistryObject<Block> OIL_BLOCK = BLOCKS.register("oil_block", OilBlock::new);
    public static RegistryObject<Block> ENAMEL_BASIN = BLOCKS.register("enamel_basin", EnamelBasinBlock::new);
    public static RegistryObject<Block> KITCHENWARE_RACKS = BLOCKS.register("kitchenware_racks", KitchenwareRacksBlock::new);
    public static RegistryObject<Block> KITCHEN_SHELF = BLOCKS.register("kitchen_shelf", KitchenShelfBlock::new);
    public static RegistryObject<Block> BAMBOO_TRAY = BLOCKS.register("bamboo_tray", BambooTrayBlock::new);
    public static RegistryObject<Block> CHILI_RISTRA = BLOCKS.register("chili_ristra", ChiliRistraBlock::new);
    public static RegistryObject<Block> STRUNG_MUSHROOMS = BLOCKS.register("strung_mushrooms", StrungMushroomsBlock::new);
    public static RegistryObject<Block> STRAW_BLOCK = BLOCKS.register("straw_block", StrawBlocks::new);
    public static RegistryObject<Block> SHAWARMA_SPIT = BLOCKS.register("shawarma_spit", ShawarmaSpitBlock::new);
    public static RegistryObject<Block> MILLSTONE = BLOCKS.register("millstone", MillstoneBlock::new);
    public static RegistryObject<Block> STEAMER = BLOCKS.register("steamer", SteamerBlock::new);

    public static RegistryObject<Block> TEAPOT = BLOCKS.register("teapot", TeapotBlock::new);
    public static RegistryObject<Block> EMPTY_CUP = BLOCKS.register("empty_cup", EmptyCupBlock::new);
    public static RegistryObject<Block> CLAY_POT_MILK_TEA = BLOCKS.register("clay_pot_milk_tea", ClayPotMilkTeaBlock::new);

    public static RegistryObject<Block> TRASH_CAN = BLOCKS.register("trash_can", TrashCanBlock::new);

    public static RegistryObject<Block> OIL_POT = BLOCKS.register("oil_pot", OilPotBlock::new);
    public static RegistryObject<Block> RECIPE_BLOCK = BLOCKS.register("recipe_block", RecipeBlock::new);
    public static RegistryObject<Block> TEA_BANNER = BLOCKS.register("tea_banner", TeaBannerBlock::new);

    public static RegistryObject<Block> TOMATO_CROP = BLOCKS.register("tomato_crop", () -> new BaseCropBlock(ModItems.TOMATO, ModItems.TOMATO_SEED));
    public static RegistryObject<Block> CHILI_CROP = BLOCKS.register("chili_crop", ChiliCropBlock::new);
    public static RegistryObject<Block> LETTUCE_CROP = BLOCKS.register("lettuce_crop", LettuceCropBlock::new);
    public static RegistryObject<Block> RICE_CROP = BLOCKS.register("rice_crop", RiceCropBlock::new);
    public static RegistryObject<Block> TEA_TREE = BLOCKS.register("tea_tree", TeaTreeBlock::new);

    public static RegistryObject<Block> COOK_STOOL_OAK = BLOCKS.register("cook_stool_oak", CookStoolBlock::new);
    public static RegistryObject<Block> COOK_STOOL_SPRUCE = BLOCKS.register("cook_stool_spruce", CookStoolBlock::new);
    public static RegistryObject<Block> COOK_STOOL_ACACIA = BLOCKS.register("cook_stool_acacia", CookStoolBlock::new);
    public static RegistryObject<Block> COOK_STOOL_BAMBOO = BLOCKS.register("cook_stool_bamboo", CookStoolBlock::new);
    public static RegistryObject<Block> COOK_STOOL_BIRCH = BLOCKS.register("cook_stool_birch", CookStoolBlock::new);
    public static RegistryObject<Block> COOK_STOOL_CHERRY = BLOCKS.register("cook_stool_cherry", CookStoolBlock::new);
    public static RegistryObject<Block> COOK_STOOL_CRIMSON = BLOCKS.register("cook_stool_crimson", CookStoolBlock::new);
    public static RegistryObject<Block> COOK_STOOL_DARK_OAK = BLOCKS.register("cook_stool_dark_oak", CookStoolBlock::new);
    public static RegistryObject<Block> COOK_STOOL_JUNGLE = BLOCKS.register("cook_stool_jungle", CookStoolBlock::new);
    public static RegistryObject<Block> COOK_STOOL_MANGROVE = BLOCKS.register("cook_stool_mangrove", CookStoolBlock::new);
    public static RegistryObject<Block> COOK_STOOL_WARPED = BLOCKS.register("cook_stool_warped", CookStoolBlock::new);

    public static RegistryObject<Block> CHAIR_OAK = BLOCKS.register("chair_oak", ChairBlock::new);
    public static RegistryObject<Block> CHAIR_SPRUCE = BLOCKS.register("chair_spruce", ChairBlock::new);
    public static RegistryObject<Block> CHAIR_ACACIA = BLOCKS.register("chair_acacia", ChairBlock::new);
    public static RegistryObject<Block> CHAIR_BAMBOO = BLOCKS.register("chair_bamboo", ChairBlock::new);
    public static RegistryObject<Block> CHAIR_BIRCH = BLOCKS.register("chair_birch", ChairBlock::new);
    public static RegistryObject<Block> CHAIR_CHERRY = BLOCKS.register("chair_cherry", ChairBlock::new);
    public static RegistryObject<Block> CHAIR_CRIMSON = BLOCKS.register("chair_crimson", ChairBlock::new);
    public static RegistryObject<Block> CHAIR_DARK_OAK = BLOCKS.register("chair_dark_oak", ChairBlock::new);
    public static RegistryObject<Block> CHAIR_JUNGLE = BLOCKS.register("chair_jungle", ChairBlock::new);
    public static RegistryObject<Block> CHAIR_MANGROVE = BLOCKS.register("chair_mangrove", ChairBlock::new);
    public static RegistryObject<Block> CHAIR_WARPED = BLOCKS.register("chair_warped", ChairBlock::new);

    public static RegistryObject<Block> TABLE_OAK = BLOCKS.register("table_oak", TableBlock::new);
    public static RegistryObject<Block> TABLE_SPRUCE = BLOCKS.register("table_spruce", TableBlock::new);
    public static RegistryObject<Block> TABLE_ACACIA = BLOCKS.register("table_acacia", TableBlock::new);
    public static RegistryObject<Block> TABLE_BAMBOO = BLOCKS.register("table_bamboo", TableBlock::new);
    public static RegistryObject<Block> TABLE_BIRCH = BLOCKS.register("table_birch", TableBlock::new);
    public static RegistryObject<Block> TABLE_CHERRY = BLOCKS.register("table_cherry", TableBlock::new);
    public static RegistryObject<Block> TABLE_CRIMSON = BLOCKS.register("table_crimson", TableBlock::new);
    public static RegistryObject<Block> TABLE_DARK_OAK = BLOCKS.register("table_dark_oak", TableBlock::new);
    public static RegistryObject<Block> TABLE_JUNGLE = BLOCKS.register("table_jungle", TableBlock::new);
    public static RegistryObject<Block> TABLE_MANGROVE = BLOCKS.register("table_mangrove", TableBlock::new);
    public static RegistryObject<Block> TABLE_WARPED = BLOCKS.register("table_warped", TableBlock::new);

    public static RegistryObject<Block> LONG_BENCH = BLOCKS.register("long_bench", LongBenchBlock::new);
    public static RegistryObject<Block> RED_LANTERN = BLOCKS.register("red_lantern", RedLanternBlock::new);
    public static RegistryObject<Block> RED_LANTERN_STRING_ANCHOR = BLOCKS.register("red_lantern_string_anchor", RedLanternStringAnchorBlock::new);
    public static RegistryObject<Block> EIGHT_IMMORTALS_TABLE = BLOCKS.register("eight_immortals_table", EightImmortalsTableBlock::new);

    public static RegistryObject<Block> CANDIED_GLOW_BERRY_SKEWER_UPRIGHT = candiedSkewer(
            "candied_glow_berry_skewer_upright", 12, true,
            () -> ModItems.CANDIED_GLOW_BERRY_SKEWER.get(), 8
    );

    public static RegistryObject<Block> CANDIED_GLOW_BERRY_SKEWER_SIDE = candiedSkewer(
            "candied_glow_berry_skewer_side", 5, false,
            () -> ModItems.CANDIED_GLOW_BERRY_SKEWER.get(), 8
    );

    public static RegistryObject<Block> CANDIED_SWEET_BERRY_SKEWER_UPRIGHT = candiedSkewer(
            "candied_sweet_berry_skewer_upright", 12, true,
            () -> ModItems.CANDIED_SWEET_BERRY_SKEWER.get(), 0
    );

    public static RegistryObject<Block> CANDIED_SWEET_BERRY_SKEWER_SIDE = candiedSkewer(
            "candied_sweet_berry_skewer_side", 5, false,
            () -> ModItems.CANDIED_SWEET_BERRY_SKEWER.get(), 0
    );

    public static RegistryObject<Block> CANDIED_CHORUS_FRUIT_SKEWER_UPRIGHT = candiedSkewer(
            "candied_chorus_fruit_skewer_upright", 5, true,
            () -> ModItems.CANDIED_CHORUS_FRUIT_SKEWER.get(), 0
    );

    public static RegistryObject<Block> CANDIED_CHORUS_FRUIT_SKEWER_SIDE = candiedSkewer(
            "candied_chorus_fruit_skewer_side", 4, false,
            () -> ModItems.CANDIED_CHORUS_FRUIT_SKEWER.get(), 0
    );

    public static RegistryObject<Block> CANDIED_APPLE_SKEWER_UPRIGHT = candiedSkewer(
            "candied_apple_skewer_upright", 5, true,
            () -> ModItems.CANDIED_APPLE_SKEWER.get(), 0
    );

    public static RegistryObject<Block> CANDIED_APPLE_SKEWER_SIDE = candiedSkewer(
            "candied_apple_skewer_side", 4, false,
            () -> ModItems.CANDIED_APPLE_SKEWER.get(), 0
    );

    public static RegistryObject<Block> CANDIED_CATERPILLAR_SKEWER_UPRIGHT = candiedSkewer(
            "candied_caterpillar_skewer_upright", 12, true,
            () -> ModItems.CANDIED_CATERPILLAR_SKEWER.get(), 0
    );

    public static RegistryObject<Block> CANDIED_CATERPILLAR_SKEWER_SIDE = candiedSkewer(
            "candied_caterpillar_skewer_side", 5, false,
            () -> ModItems.CANDIED_CATERPILLAR_SKEWER.get(), 0
    );

    public static RegistryObject<Block> COLD_CUT_HAM_SLICES = BLOCKS.register(
            "cold_cut_ham_slices", () -> new ColdCutHamSlicesBlock(
            ModFoods.COLD_CUT_HAM_SLICES_BLOCK, 8, null
    ));

    public static RegistryObject<Block> HERCULES_HAM_BAT = BLOCKS.register(
            "hercules_ham_bat", () -> new FoodBiteThreeByThreeBlock(
            ModFoods.HERCULES_HAM_BAT_BLOCK, 8, null
    ));

    public static RegistryObject<Block> BAMBOO_TUBE_RICE = BLOCKS.register("bamboo_tube_rice", StackableFoodBlock.create()
            .maxCount(4)
            .item(() -> ModItems.BAMBOO_TUBE_RICE.get())
            .shapes(
                    Block.box(4, 0, 4, 12, 10, 12),
                    Shapes.or(
                            Block.box(7, 0, 1, 15, 10, 9),
                            Block.box(1, 0, 7, 9, 10, 15)
                    ),
                    Shapes.or(
                            Block.box(0, 0, 6, 16, 10, 15),
                            Block.box(4, 0, 0, 12, 10, 15)
                    ),
                    Block.box(0, 0, 0, 16, 10, 16)
            ).build());

    public static RegistryObject<BlockEntityType<PotBlockEntity>> POT_BE = BLOCK_ENTITIES.register("pot",
            () -> BlockEntityType.Builder.of(PotBlockEntity::new, POT.get()).build(null));

    public static RegistryObject<BlockEntityType<StockpotBlockEntity>> STOCKPOT_BE = BLOCK_ENTITIES.register("stockpot",
            () -> BlockEntityType.Builder.of(StockpotBlockEntity::new, STOCKPOT.get()).build(null));

    public static RegistryObject<BlockEntityType<FruitBasketBlockEntity>> FRUIT_BASKET_BE = BLOCK_ENTITIES.register("fruit_basket",
            () -> BlockEntityType.Builder.of(FruitBasketBlockEntity::new, FRUIT_BASKET.get()).build(null));

    public static RegistryObject<BlockEntityType<ChoppingBoardBlockEntity>> CHOPPING_BOARD_BE = BLOCK_ENTITIES.register("chopping_board",
            () -> BlockEntityType.Builder.of(ChoppingBoardBlockEntity::new, CHOPPING_BOARD.get()).build(null));

    public static RegistryObject<BlockEntityType<KitchenwareRacksBlockEntity>> KITCHENWARE_RACKS_BE = BLOCK_ENTITIES.register("kitchenware_racks",
            () -> BlockEntityType.Builder.of(KitchenwareRacksBlockEntity::new, KITCHENWARE_RACKS.get()).build(null));

    public static RegistryObject<BlockEntityType<KitchenShelfBlockEntity>> KITCHEN_SHELF_BE = BLOCK_ENTITIES.register("kitchen_shelf",
            () -> BlockEntityType.Builder.of(KitchenShelfBlockEntity::new, KITCHEN_SHELF.get()).build(null));

    public static RegistryObject<BlockEntityType<BambooTrayBlockEntity>> BAMBOO_TRAY_BE = BLOCK_ENTITIES.register("bamboo_tray",
            () -> BlockEntityType.Builder.of(BambooTrayBlockEntity::new, BAMBOO_TRAY.get()).build(null));

    public static RegistryObject<BlockEntityType<ShawarmaSpitBlockEntity>> SHAWARMA_SPIT_BE = BLOCK_ENTITIES.register("shawarma_spit",
            () -> BlockEntityType.Builder.of(ShawarmaSpitBlockEntity::new, SHAWARMA_SPIT.get()).build(null));

    public static RegistryObject<BlockEntityType<MillstoneBlockEntity>> MILLSTONE_BE = BLOCK_ENTITIES.register("millstone",
            () -> BlockEntityType.Builder.of(MillstoneBlockEntity::new, MILLSTONE.get()).build(null));

    public static RegistryObject<BlockEntityType<RecipeBlockEntity>> RECIPE_BLOCK_BE = BLOCK_ENTITIES.register("recipe_block",
            () -> BlockEntityType.Builder.of(RecipeBlockEntity::new, RECIPE_BLOCK.get()).build(null));

    public static RegistryObject<BlockEntityType<TeaBannerBlockEntity>> TEA_BANNER_BE = BLOCK_ENTITIES.register("tea_banner",
            () -> BlockEntityType.Builder.of(TeaBannerBlockEntity::new, TEA_BANNER.get()).build(null));

    public static RegistryObject<BlockEntityType<RedLanternStringAnchorBlockEntity>> RED_LANTERN_STRING_ANCHOR_BE = BLOCK_ENTITIES.register("red_lantern_string_anchor",
            () -> BlockEntityType.Builder.of(RedLanternStringAnchorBlockEntity::new, RED_LANTERN_STRING_ANCHOR.get()).build(null));

    public static RegistryObject<BlockEntityType<SteamerBlockEntity>> STEAMER_BE = BLOCK_ENTITIES.register("steamer",
            () -> BlockEntityType.Builder.of(SteamerBlockEntity::new, STEAMER.get()).build(null));

    public static RegistryObject<BlockEntityType<TeapotBlockEntity>> TEAPOT_BE = BLOCK_ENTITIES.register("teapot",
            () -> BlockEntityType.Builder.of(TeapotBlockEntity::new, TEAPOT.get()).build(null));

    public static RegistryObject<BlockEntityType<OilPotBlockEntity>> OIL_POT_BE = BLOCK_ENTITIES.register("oil_pot",
            () -> BlockEntityType.Builder.of(OilPotBlockEntity::new, OIL_POT.get()).build(null));

    public static RegistryObject<BlockEntityType<TrashCanBlockEntity>> TRASH_CAN_BE = BLOCK_ENTITIES.register("trash_can",
            () -> BlockEntityType.Builder.of(TrashCanBlockEntity::new, TRASH_CAN.get()).build(null));

    public static RegistryObject<BlockEntityType<ColdCutHamSlicesBlockEntity>> COLD_CUT_HAM_SLICES_BE = BLOCK_ENTITIES.register("cold_cut_ham_slices",
            () -> BlockEntityType.Builder.of(ColdCutHamSlicesBlockEntity::new, COLD_CUT_HAM_SLICES.get()).build(null));

    public static RegistryObject<BlockEntityType<ChairBlockEntity>> CHAIR_BE = BLOCK_ENTITIES.register("chair", () -> BlockEntityType.Builder.of(ChairBlockEntity::new,
            CHAIR_OAK.get(), CHAIR_SPRUCE.get(), CHAIR_ACACIA.get(), CHAIR_BAMBOO.get(),
            CHAIR_BIRCH.get(), CHAIR_CHERRY.get(), CHAIR_CRIMSON.get(), CHAIR_DARK_OAK.get(),
            CHAIR_JUNGLE.get(), CHAIR_MANGROVE.get(), CHAIR_WARPED.get()
    ).build(null));

    public static RegistryObject<BlockEntityType<TableBlockEntity>> TABLE_BE = BLOCK_ENTITIES.register("table", () -> BlockEntityType.Builder.of(TableBlockEntity::new,
            TABLE_OAK.get(), TABLE_SPRUCE.get(), TABLE_ACACIA.get(), TABLE_BAMBOO.get(),
            TABLE_BIRCH.get(), TABLE_CHERRY.get(), TABLE_CRIMSON.get(), TABLE_DARK_OAK.get(),
            TABLE_JUNGLE.get(), TABLE_MANGROVE.get(), TABLE_WARPED.get()
    ).build(null));

    private static RegistryObject<Block> candiedSkewer(String name, int maxCount, boolean upright, Supplier<Item> item, int lightLevel) {
        return BLOCKS.register(name, () -> new CandiedSkewerBlock(maxCount, item, lightLevel, upright));
    }
}
