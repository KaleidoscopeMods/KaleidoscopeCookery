package com.github.ysbbbbbb.kaleidoscopecookery.datagen.model;

import com.github.ysbbbbbb.kaleidoscopecookery.KaleidoscopeCookery;
import com.github.ysbbbbbb.kaleidoscopecookery.init.ModItems;
import com.github.ysbbbbbb.kaleidoscopecookery.init.registry.FoodBiteRegistry;
import com.github.ysbbbbbb.kaleidoscopecookery.init.registry.PlateRegistry;
import com.github.ysbbbbbb.kaleidoscopecookery.init.registry.TeacupRegistry;
import com.github.ysbbbbbb.kaleidoscopecookery.item.*;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.neoforged.neoforge.client.model.generators.ItemModelBuilder;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.client.model.generators.loaders.SeparateTransformsModelBuilder;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import java.util.Objects;

public class ItemModelGenerator extends ItemModelProvider {
    public ItemModelGenerator(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, KaleidoscopeCookery.MOD_ID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        withExistingParent("stove", modLoc("block/stove"));
        withExistingParent("pot", modLoc("block/pot"));
        withExistingParent("stockpot", modLoc("block/stockpot"));

        handheldItem(ModItems.IRON_KITCHEN_KNIFE.get());
        handheldItem(ModItems.GOLD_KITCHEN_KNIFE.get());
        handheldItem(ModItems.DIAMOND_KITCHEN_KNIFE.get());
        handheldItem(ModItems.NETHERITE_KITCHEN_KNIFE.get());
        handheldItem(ModItems.SICKLE.get());

        basicItem(ModItems.OIL.get());
        basicItem(ModItems.FRIED_EGG.get());
        basicItem(ModItems.TEA_EGG.get());
        basicItem(ModItems.SCARECROW.get());
        basicItem(ModItems.TEA_BANNER.get());
        basicItem(ModItems.TOMATO.get());
        basicItem(ModItems.SCRAMBLE_EGG_WITH_TOMATOES.get());
        basicItem(ModItems.SCRAMBLE_EGG_WITH_TOMATOES_RICE_BOWL.get());
        basicItem(ModItems.BRAISED_BEEF.get());
        basicItem(ModItems.BRAISED_BEEF_RICE_BOWL.get());
        basicItem(ModItems.STIR_FRIED_PORK_WITH_PEPPERS.get());
        basicItem(ModItems.STIR_FRIED_PORK_WITH_PEPPERS_RICE_BOWL.get());
        basicItem(ModItems.SWEET_AND_SOUR_PORK.get());
        basicItem(ModItems.SWEET_AND_SOUR_PORK_RICE_BOWL.get());
        basicItem(ModItems.FISH_FLAVORED_SHREDDED_PORK.get());
        basicItem(ModItems.FISH_FLAVORED_SHREDDED_PORK_RICE_BOWL.get());
        basicItem(ModItems.EGG_FRIED_RICE.get());
        basicItem(ModItems.PORK_BONE_SOUP.get());
        basicItem(ModItems.SEAFOOD_MISO_SOUP.get());
        basicItem(ModItems.FEARSOME_THICK_SOUP.get());
        basicItem(ModItems.LAMB_AND_RADISH_SOUP.get());
        basicItem(ModItems.BRAISED_BEEF_WITH_POTATOES.get());
        basicItem(ModItems.WILD_MUSHROOM_RABBIT_SOUP.get());
        basicItem(ModItems.PUFFERFISH_SOUP.get());
        basicItem(ModItems.BORSCHT.get());
        basicItem(ModItems.BEEF_MEATBALL_SOUP.get());
        basicItem(ModItems.CHICKEN_AND_MUSHROOM_STEW.get());
        basicItem(ModItems.STRAW_HAT.get());
        basicItem(ModItems.STRAW_HAT_FLOWER.get());
        basicItem(ModItems.FARMER_CHEST_PLATE.get());
        basicItem(ModItems.FARMER_LEGGINGS.get());
        basicItem(ModItems.FARMER_BOOTS.get());
        basicItem(ModItems.TOMATO_SEED.get());
        basicItem(ModItems.TEA_SEED.get());
        basicItem(ModItems.FRESH_TEA_LEAVES.get());
        basicItem(ModItems.DRIED_TEA_LEAVES.get());
        basicItem(ModItems.TIEGUANYIN_TEA_BAG.get());
        basicItem(ModItems.BILUOCHUN_TEA_BAG.get());
        basicItem(ModItems.OOLONG_TEA_BAG.get());
        basicItem(ModItems.SAKURA_FUBUKI_TEA_BAG.get());
        basicItem(ModItems.BARLEY_TEA_BAG.get());
        basicItem(ModItems.BUTTER_TEA_BAG.get());
        basicItem(ModItems.CLAY_POT_MILK_TEA.get());
        basicItem(ModItems.RICE_SEED.get());
        basicItem(ModItems.WILD_RICE_SEED.get());
        basicItem(ModItems.RICE_PANICLE.get());
        basicItem(ModItems.SASHIMI.get());
        basicItem(ModItems.RAW_LAMB_CHOPS.get());
        basicItem(ModItems.RAW_COW_OFFAL.get());
        basicItem(ModItems.RAW_PORK_BELLY.get());
        basicItem(ModItems.COOKED_LAMB_CHOPS.get());
        basicItem(ModItems.COOKED_COW_OFFAL.get());
        basicItem(ModItems.COOKED_PORK_BELLY.get());
        basicItem(ModItems.COOKED_RICE.get());
        basicItem(ModItems.RED_CHILI.get());
        basicItem(ModItems.GREEN_CHILI.get());
        basicItem(ModItems.CHILI_SEED.get());
        basicItem(ModItems.LETTUCE.get());
        basicItem(ModItems.LETTUCE_SEED.get());
        basicItem(ModItems.CATERPILLAR.get());
        basicItem(ModItems.ENAMEL_BASIN.get());
        basicItem(ModItems.KITCHENWARE_RACKS.get());
        basicItem(ModItems.MILLSTONE.get());
        basicItem(ModItems.RAW_NOODLES.get());
        basicItem(ModItems.STUFFED_DOUGH_FOOD.get());
        basicItem(ModItems.DONKEY_BURGER.get());
        basicItem(ModItems.FLOUR.get());
        basicItem(ModItems.RAW_CUT_SMALL_MEATS.get());
        basicItem(ModItems.COOKED_CUT_SMALL_MEATS.get());
        basicItem(ModItems.RAW_MEATBALL.get());
        basicItem(ModItems.COOKED_MEATBALL.get());

        basicItem(ModItems.BAOZI.get());
        basicItem(ModItems.SHENGJIAN_MANTOU.get());
        basicItem(ModItems.DUMPLING.get());
        basicItem(ModItems.SAMSA.get());
        basicItem(ModItems.MANTOU.get());
        basicItem(ModItems.MEAT_PIE.get());
        basicItem(ModItems.STICKY_CANDY.get());
        basicItem(ModItems.STICKY_RICE_CAKE.get());
        basicItem(ModItems.QINGTUAN.get());
        basicItem(ModItems.RAW_ZONGZI.get());
        basicItem(ModItems.ZONGZI.get());
        basicItem(ModItems.RAW_BAMBOO_TUBE_RICE.get());
        basicItem(ModItems.BAMBOO_TUBE_RICE.get());

        basicItem(ModItems.BEEF_NOODLE.get());
        basicItem(ModItems.HUI_NOODLE.get());
        basicItem(ModItems.UDON_NOODLE.get());
        basicItem(ModItems.HOT_DRY_NOODLES.get());
        basicItem(ModItems.LABA_CONGEE.get());

        basicItem(ModItems.RED_LANTERN.get());
        basicItem(ModItems.RED_LANTERN_STRING.get());

        skewerItem(ModItems.GLOW_BERRY_SKEWER.get(), "glow_berry_skewer");
        skewerItem(ModItems.SWEET_BERRY_SKEWER.get(), "sweet_berry_skewer");
        skewerItem(ModItems.CHORUS_FRUIT_SKEWER.get(), "chorus_fruit_skewer");
        skewerItem(ModItems.APPLE_SKEWER.get(), "apple_skewer");
        skewerItem(ModItems.CATERPILLAR_SKEWER.get(), "caterpillar_skewer");
        skewerItem(ModItems.CANDIED_GLOW_BERRY_SKEWER.get(), "candied_glow_berry_skewer");
        skewerItem(ModItems.CANDIED_SWEET_BERRY_SKEWER.get(), "candied_sweet_berry_skewer");
        skewerItem(ModItems.CANDIED_CHORUS_FRUIT_SKEWER.get(), "candied_chorus_fruit_skewer");
        skewerItem(ModItems.CANDIED_APPLE_SKEWER.get(), "candied_apple_skewer");
        skewerItem(ModItems.CANDIED_CATERPILLAR_SKEWER.get(), "candied_caterpillar_skewer");

        basicItem(modLoc("honey"));
        basicItem(modLoc("egg"));
        basicItem(modLoc("oil_in_millstone"));

        withExistingParent("bamboo_tray", modLoc("block/bamboo_tray/base"));

        ResourceLocation chileRistra = BuiltInRegistries.ITEM.getKey(ModItems.CHILI_RISTRA.get());
        getBuilder(chileRistra.toString()).parent(new ModelFile.UncheckedModelFile("item/generated"))
                .texture("layer0", ResourceLocation.fromNamespaceAndPath(KaleidoscopeCookery.MOD_ID, "block/chili_ristra/head"));

        ResourceLocation strungMushrooms = BuiltInRegistries.ITEM.getKey(ModItems.STRUNG_MUSHROOMS.get());
        getBuilder(strungMushrooms.toString()).parent(new ModelFile.UncheckedModelFile("item/generated"))
                .texture("layer0", ResourceLocation.fromNamespaceAndPath(KaleidoscopeCookery.MOD_ID, "block/strung_mushrooms/head"));

        ResourceLocation shovel = BuiltInRegistries.ITEM.getKey(ModItems.KITCHEN_SHOVEL.get());
        ItemModelBuilder shovelNoOil = handheldItem(ResourceLocation.fromNamespaceAndPath(KaleidoscopeCookery.MOD_ID, "kitchen_shovel_no_oil"));
        ItemModelBuilder shovelHasOil = handheldItem(ResourceLocation.fromNamespaceAndPath(KaleidoscopeCookery.MOD_ID, "kitchen_shovel_has_oil"));
        getBuilder(shovel.toString())
                .override().model(shovelNoOil).predicate(KitchenShovelItem.HAS_OIL_PROPERTY, 0).end()
                .override().model(shovelHasOil).predicate(KitchenShovelItem.HAS_OIL_PROPERTY, 1).end();

        ResourceLocation stockpotLid = BuiltInRegistries.ITEM.getKey(ModItems.STOCKPOT_LID.get());
        ModelFile normal = new ModelFile.UncheckedModelFile(ResourceLocation.fromNamespaceAndPath(KaleidoscopeCookery.MOD_ID, "item/stockpot_lid_normal"));
        ModelFile using = new ModelFile.UncheckedModelFile(ResourceLocation.fromNamespaceAndPath(KaleidoscopeCookery.MOD_ID, "item/stockpot_lid_using"));
        getBuilder(stockpotLid.toString())
                .override().model(normal).predicate(StockpotLidItem.USING_PROPERTY, 0).end()
                .override().model(using).predicate(StockpotLidItem.USING_PROPERTY, 1).end();

        ResourceLocation oilPot = BuiltInRegistries.ITEM.getKey(ModItems.OIL_POT.get());
        if (oilPot != null) {
            ItemModelBuilder potNoOil = basicItem(ResourceLocation.fromNamespaceAndPath(KaleidoscopeCookery.MOD_ID, "pot_no_oil"));
            ItemModelBuilder potHasOil = basicItem(ResourceLocation.fromNamespaceAndPath(KaleidoscopeCookery.MOD_ID, "pot_has_oil"));
            getBuilder(oilPot.toString())
                    .override().model(potNoOil).predicate(OilPotItem.HAS_OIL_PROPERTY, 0).end()
                    .override().model(potHasOil).predicate(OilPotItem.HAS_OIL_PROPERTY, 1).end();
        }

        ResourceLocation recipeItem = BuiltInRegistries.ITEM.getKey(ModItems.RECIPE_ITEM.get());
        if (recipeItem != null) {
            ItemModelBuilder noRecipe = basicItem(ResourceLocation.fromNamespaceAndPath(KaleidoscopeCookery.MOD_ID, "recipe_item_no_recipe"));
            ItemModelBuilder hasRecipe = basicItem(ResourceLocation.fromNamespaceAndPath(KaleidoscopeCookery.MOD_ID, "recipe_item_has_recipe"));
            getBuilder(recipeItem.toString())
                    .override().model(noRecipe).predicate(RecipeItem.HAS_RECIPE_PROPERTY, 0).end()
                    .override().model(hasRecipe).predicate(RecipeItem.HAS_RECIPE_PROPERTY, 1).end();
        }

        ResourceLocation recipeBinder = BuiltInRegistries.ITEM.getKey(ModItems.RECIPE_BINDER.get());
        ItemModelBuilder normalBinder = basicItem(ResourceLocation.fromNamespaceAndPath(KaleidoscopeCookery.MOD_ID, "recipe_binder_normal"));
        ItemModelBuilder openBinder = basicItem(ResourceLocation.fromNamespaceAndPath(KaleidoscopeCookery.MOD_ID, "recipe_binder_open"));
        ItemModelBuilder selectedBinder = basicItem(ResourceLocation.fromNamespaceAndPath(KaleidoscopeCookery.MOD_ID, "recipe_binder_selected"));
        getBuilder(recipeBinder.toString())
                .override().model(normalBinder).predicate(RecipeBinderItem.RECIPE_BINDER_STATE_PROPERTY, RecipeBinderItem.NORMAL).end()
                .override().model(openBinder).predicate(RecipeBinderItem.RECIPE_BINDER_STATE_PROPERTY, RecipeBinderItem.OPEN).end()
                .override().model(selectedBinder).predicate(RecipeBinderItem.RECIPE_BINDER_STATE_PROPERTY, RecipeBinderItem.SELECTED).end();

        ResourceLocation bagItem = BuiltInRegistries.ITEM.getKey(ModItems.TRANSMUTATION_LUNCH_BAG.get());
        if (bagItem != null) {
            ItemModelBuilder noItems = basicItem(ResourceLocation.fromNamespaceAndPath(KaleidoscopeCookery.MOD_ID, "transmutation_lunch_bag_no_items"));
            ItemModelBuilder hasItems = basicItem(ResourceLocation.fromNamespaceAndPath(KaleidoscopeCookery.MOD_ID, "transmutation_lunch_bag_has_items"));
            getBuilder(bagItem.toString())
                    .override().model(noItems).predicate(TransmutationLunchBagItem.HAS_ITEMS_PROPERTY, 0).end()
                    .override().model(hasItems).predicate(TransmutationLunchBagItem.HAS_ITEMS_PROPERTY, 1).end();
        }

        ResourceLocation rawDough = BuiltInRegistries.ITEM.getKey(ModItems.RAW_DOUGH.get());
        if (rawDough != null) {
            ItemModelBuilder builder = getBuilder(rawDough.toString());
            ModelFile.UncheckedModelFile file0 = new ModelFile.UncheckedModelFile(ResourceLocation.fromNamespaceAndPath(KaleidoscopeCookery.MOD_ID, "item/raw_dough_0"));
            ModelFile.UncheckedModelFile file1 = new ModelFile.UncheckedModelFile(ResourceLocation.fromNamespaceAndPath(KaleidoscopeCookery.MOD_ID, "item/raw_dough_1"));
            ModelFile.UncheckedModelFile file2 = new ModelFile.UncheckedModelFile(ResourceLocation.fromNamespaceAndPath(KaleidoscopeCookery.MOD_ID, "item/raw_dough_2"));
            ModelFile.UncheckedModelFile file3 = new ModelFile.UncheckedModelFile(ResourceLocation.fromNamespaceAndPath(KaleidoscopeCookery.MOD_ID, "item/raw_dough_3"));
            ModelFile.UncheckedModelFile file4 = new ModelFile.UncheckedModelFile(ResourceLocation.fromNamespaceAndPath(KaleidoscopeCookery.MOD_ID, "item/raw_dough_4"));

            builder.override().model(file0).predicate(RawDoughItem.PULL_PROPERTY, 0).end();
            builder.override().model(file1).predicate(RawDoughItem.PULL_PROPERTY, 0.1f).end();
            builder.override().model(file2).predicate(RawDoughItem.PULL_PROPERTY, 1).end();
            builder.override().model(file3).predicate(RawDoughItem.PULL_PROPERTY, 2).end();
            builder.override().model(file4).predicate(RawDoughItem.PULL_PROPERTY, 3).end();
        }

        ResourceLocation steamerItem = BuiltInRegistries.ITEM.getKey(ModItems.STEAMER.get());
        if (steamerItem != null) {
            ItemModelBuilder noItems = basicItem(ResourceLocation.fromNamespaceAndPath(KaleidoscopeCookery.MOD_ID, "steamer_no_items"));
            ItemModelBuilder hasItems = basicItem(ResourceLocation.fromNamespaceAndPath(KaleidoscopeCookery.MOD_ID, "steamer_has_items"));
            getBuilder(steamerItem.toString())
                    .override().model(noItems).predicate(SteamerItem.HAS_ITEMS, 0).end()
                    .override().model(hasItems).predicate(SteamerItem.HAS_ITEMS, 1).end();
        }

        FoodBiteRegistry.FOOD_DATA_MAP.forEach((key, value) -> {
            Item item = BuiltInRegistries.ITEM.get(key);
            basicItem(item);
        });

        PlateRegistry.PLATE_DATA_MAP.forEach((key, value) -> {
            Item item = BuiltInRegistries.ITEM.get(key);
            basicItem(item);
        });

        basicItem(ModItems.EMPTY_CUP.get());
        TeacupRegistry.TEACUP_DATA_MAP.forEach((key, value) -> {
            Item item = BuiltInRegistries.ITEM.get(key);
            basicItem(item);
        });

        withExistingParent("cook_stool_oak", modLoc("block/cook_stool/oak"));
        withExistingParent("cook_stool_spruce", modLoc("block/cook_stool/spruce"));
        withExistingParent("cook_stool_acacia", modLoc("block/cook_stool/acacia"));
        withExistingParent("cook_stool_bamboo", modLoc("block/cook_stool/bamboo"));
        withExistingParent("cook_stool_birch", modLoc("block/cook_stool/birch"));
        withExistingParent("cook_stool_cherry", modLoc("block/cook_stool/cherry"));
        withExistingParent("cook_stool_crimson", modLoc("block/cook_stool/crimson"));
        withExistingParent("cook_stool_dark_oak", modLoc("block/cook_stool/dark_oak"));
        withExistingParent("cook_stool_jungle", modLoc("block/cook_stool/jungle"));
        withExistingParent("cook_stool_mangrove", modLoc("block/cook_stool/mangrove"));
        withExistingParent("cook_stool_warped", modLoc("block/cook_stool/warped"));

        withExistingParent("chair_oak", modLoc("block/chair/oak"));
        withExistingParent("chair_spruce", modLoc("block/chair/spruce"));
        withExistingParent("chair_acacia", modLoc("block/chair/acacia"));
        withExistingParent("chair_bamboo", modLoc("block/chair/bamboo"));
        withExistingParent("chair_birch", modLoc("block/chair/birch"));
        withExistingParent("chair_cherry", modLoc("block/chair/cherry"));
        withExistingParent("chair_crimson", modLoc("block/chair/crimson"));
        withExistingParent("chair_dark_oak", modLoc("block/chair/dark_oak"));
        withExistingParent("chair_jungle", modLoc("block/chair/jungle"));
        withExistingParent("chair_mangrove", modLoc("block/chair/mangrove"));
        withExistingParent("chair_warped", modLoc("block/chair/warped"));

        withExistingParent("long_bench", modLoc("block/long_bench/single"));

        withExistingParent("table_oak", modLoc("block/table/oak_single"));
        withExistingParent("table_spruce", modLoc("block/table/spruce_single"));
        withExistingParent("table_acacia", modLoc("block/table/acacia_single"));
        withExistingParent("table_bamboo", modLoc("block/table/bamboo_single"));
        withExistingParent("table_birch", modLoc("block/table/birch_single"));
        withExistingParent("table_cherry", modLoc("block/table/cherry_single"));
        withExistingParent("table_crimson", modLoc("block/table/crimson_single"));
        withExistingParent("table_dark_oak", modLoc("block/table/dark_oak_single"));
        withExistingParent("table_jungle", modLoc("block/table/jungle_single"));
        withExistingParent("table_mangrove", modLoc("block/table/mangrove_single"));
        withExistingParent("table_warped", modLoc("block/table/warped_single"));

        withExistingParent("chopping_board", modLoc("block/chopping_board"));
        withExistingParent("oil_block", modLoc("block/oil_block"));
        withExistingParent("straw_block", modLoc("block/straw_block"));

        ItemModelBuilder fruitBasketFull = new ItemModelBuilder(modLoc("fruit_basket"), this.existingFileHelper)
                .parent(new ModelFile.UncheckedModelFile(modLoc("item/fruit_basket_full")));
        ItemModelBuilder fruitBasketItem = new ItemModelBuilder(modLoc("fruit_basket"), this.existingFileHelper)
                .parent(new ModelFile.UncheckedModelFile("item/generated"))
                .texture("layer0", modLoc("item/fruit_basket"));
        ItemModelBuilder fruitBasketBlock = new ItemModelBuilder(modLoc("fruit_basket"), this.existingFileHelper)
                .parent(new ModelFile.UncheckedModelFile(modLoc("block/fruit_basket")));
        getBuilder("fruit_basket")
                .guiLight(BlockModel.GuiLight.FRONT)
                .customLoader(SeparateTransformsModelBuilder::begin).base(fruitBasketFull)
                .perspective(ItemDisplayContext.GROUND, fruitBasketBlock)
                .perspective(ItemDisplayContext.GUI, fruitBasketItem)
                .perspective(ItemDisplayContext.FIXED, fruitBasketItem)
                .perspective(ItemDisplayContext.GROUND, fruitBasketItem);

        ItemModelBuilder flatColdCutHamSlices = new ItemModelBuilder(modLoc("cold_cut_ham_slices"), this.existingFileHelper)
                .parent(new ModelFile.UncheckedModelFile("item/generated"))
                .texture("layer0", modLoc("item/cold_cut_ham_slices_gui"));
        ItemModelBuilder blockColdCutHamSlices = new ItemModelBuilder(modLoc("cold_cut_ham_slices"), this.existingFileHelper)
                .parent(new ModelFile.UncheckedModelFile(modLoc("item/cold_cut_ham_slices_block")));
        getBuilder("cold_cut_ham_slices")
                .guiLight(BlockModel.GuiLight.FRONT)
                .customLoader(SeparateTransformsModelBuilder::begin).base(blockColdCutHamSlices)
                .perspective(ItemDisplayContext.GUI, flatColdCutHamSlices)
                .perspective(ItemDisplayContext.FIXED, flatColdCutHamSlices);

        ItemModelBuilder flatHerculesHamBat = new ItemModelBuilder(modLoc("hercules_ham_bat"), this.existingFileHelper)
                .parent(new ModelFile.UncheckedModelFile("item/generated"))
                .texture("layer0", modLoc("item/hercules_ham_bat_gui"));
        ItemModelBuilder handheldHerculesHamBat = new ItemModelBuilder(modLoc("hercules_ham_bat"), this.existingFileHelper)
                .parent(new ModelFile.UncheckedModelFile(modLoc("item/hercules_ham_bat_handheld")));
        getBuilder("hercules_ham_bat")
                .guiLight(BlockModel.GuiLight.FRONT)
                .customLoader(SeparateTransformsModelBuilder::begin).base(handheldHerculesHamBat)
                .perspective(ItemDisplayContext.GUI, flatHerculesHamBat)
                .perspective(ItemDisplayContext.FIXED, flatHerculesHamBat)
                .perspective(ItemDisplayContext.GROUND, flatHerculesHamBat);

        ItemModelBuilder teapotItem = new ItemModelBuilder(modLoc("teapot"), this.existingFileHelper)
                .parent(new ModelFile.UncheckedModelFile("item/generated"))
                .texture("layer0", modLoc("item/teapot"));
        ItemModelBuilder teapotBlock = new ItemModelBuilder(modLoc("teapot"), this.existingFileHelper)
                .parent(new ModelFile.UncheckedModelFile(modLoc("item/teapot_3d")));
        getBuilder("teapot")
                .guiLight(BlockModel.GuiLight.FRONT)
                .customLoader(SeparateTransformsModelBuilder::begin).base(teapotBlock)
                .perspective(ItemDisplayContext.GUI, teapotItem)
                .perspective(ItemDisplayContext.FIXED, teapotItem)
                .perspective(ItemDisplayContext.GROUND, teapotItem);
    }

    @Override
    public ItemModelBuilder handheldItem(Item item) {
        return handheldItem(Objects.requireNonNull(BuiltInRegistries.ITEM.getKey(item)));
    }

    @Override
    public ItemModelBuilder handheldItem(ResourceLocation item) {
        return getBuilder(item.toString())
                .parent(new ModelFile.UncheckedModelFile("item/handheld"))
                .texture("layer0", ResourceLocation.fromNamespaceAndPath(item.getNamespace(), "item/" + item.getPath()));
    }

    private void skewerItem(Item item, String texture) {
        getBuilder(Objects.requireNonNull(BuiltInRegistries.ITEM.getKey(item)).toString())
                .parent(new ModelFile.UncheckedModelFile("item/handheld"))
                .texture("layer0", ResourceLocation.fromNamespaceAndPath(KaleidoscopeCookery.MOD_ID, "item/" + texture));
    }
}
