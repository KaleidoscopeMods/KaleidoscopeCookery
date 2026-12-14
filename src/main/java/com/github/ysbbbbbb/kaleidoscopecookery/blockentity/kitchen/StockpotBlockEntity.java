package com.github.ysbbbbbb.kaleidoscopecookery.blockentity.kitchen;

import com.github.ysbbbbbb.kaleidoscopecookery.advancements.critereon.ModEventTriggerType;
import com.github.ysbbbbbb.kaleidoscopecookery.api.blockentity.IStockpot;
import com.github.ysbbbbbb.kaleidoscopecookery.api.event.StockpotMatchRecipeEvent;
import com.github.ysbbbbbb.kaleidoscopecookery.api.recipe.soupbase.ISoupBase;
import com.github.ysbbbbbb.kaleidoscopecookery.block.kitchen.StockpotBlock;
import com.github.ysbbbbbb.kaleidoscopecookery.blockentity.BaseBlockEntity;
import com.github.ysbbbbbb.kaleidoscopecookery.client.particle.StockpotParticleOptions;
import com.github.ysbbbbbb.kaleidoscopecookery.compat.tetra.TetraCompat;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.container.StockpotContainer;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.recipe.FlexStockpotRecipe;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.recipe.StockpotRecipe;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.recipe.StockpotVisuals;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.serializer.StockpotRecipeSerializer;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.soupbase.FluidSoupBase;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.soupbase.SoupBaseManager;
import com.github.ysbbbbbb.kaleidoscopecookery.init.*;
import com.github.ysbbbbbb.kaleidoscopecookery.init.tag.TagMod;
import com.github.ysbbbbbb.kaleidoscopecookery.inventory.itemhandler.StockpotInputHandler;
import com.github.ysbbbbbb.kaleidoscopecookery.item.quality.Quality;
import com.github.ysbbbbbb.kaleidoscopecookery.item.quality.QualityEvaluator;
import com.github.ysbbbbbb.kaleidoscopecookery.item.quality.QualityUtils;
import com.github.ysbbbbbb.kaleidoscopecookery.util.BlockDrop;
import com.github.ysbbbbbb.kaleidoscopecookery.util.ItemUtils;
import com.mojang.datafixers.util.Either;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.SoundActions;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.List;

public class StockpotBlockEntity extends BaseBlockEntity implements IStockpot {
    public static final int MAX_TAKEOUT_COUNT = 9;

    private static final String INPUTS = "Inputs";
    private static final String RECIPE_ID = "RecipeId";
    private static final String SOUP_BASE_ID = "SoupBaseId";
    private static final String RESULT = "Result";
    private static final String STATUS = "Status";
    private static final String CURRENT_TICK = "CurrentTick";
    private static final String TAKEOUT_COUNT = "TakeoutCount";
    private static final String SYRUP_USES = "SyrupUses";
    private static final String LID_ITEM = "LidItem";
    private static final String QUALITY = "Quality";

    private final RecipeManager.CachedCheck<StockpotContainer, StockpotRecipe> quickCheck = RecipeManager.createCheck(ModRecipes.STOCKPOT_RECIPE);
    private final RecipeManager.CachedCheck<StockpotContainer, FlexStockpotRecipe> flexQuickCheck = RecipeManager.createCheck(ModRecipes.FLEX_STOCKPOT_RECIPE);

    /**
     * 仅用于客户端渲染的字段，缓存了数据包中定义的部分客户端渲染需要的东西
     */
    public @Nullable StockpotVisuals visuals;
    public @Nullable Entity renderEntity = null;

    private NonNullList<ItemStack> inputs = NonNullList.withSize(StockpotRecipe.RECIPES_SIZE, ItemStack.EMPTY);
    private ResourceLocation recipeId = StockpotRecipeSerializer.EMPTY_ID;
    private ResourceLocation soupBaseId = ModSoupBases.WATER;
    private ItemStack result = ItemStack.EMPTY;
    private int status = PUT_SOUP_BASE;
    private int currentTick = -1;
    private int takeoutCount = 0;
    private int syrupUses = 0;
    private @Nullable Quality quality = null; // 仅用于提示玩家出锅时的品质等级
    /**
     * 盖子，因为盖子可以当做盾牌，所以会记录很多额外内容，需要专门保存
     */
    private ItemStack lidItem = ItemStack.EMPTY;
    private @Nullable LazyOptional<IItemHandler> inputHandler;

    public StockpotBlockEntity(BlockPos pPos, BlockState pBlockState) {
        super(ModBlocks.STOCKPOT_BE.get(), pPos, pBlockState);
    }

    public void clientTick() {
        if (this.renderEntity != null) {
            this.renderEntity.tickCount++;
        }
    }

    @Override
    public boolean hasHeatSource(Level level) {
        BlockState belowState = level.getBlockState(worldPosition.below());
        if (belowState.hasProperty(BlockStateProperties.LIT)) {
            return belowState.getValue(BlockStateProperties.LIT);
        }
        return belowState.is(TagMod.HEAT_SOURCE_BLOCKS_WITHOUT_LIT);
    }

    @Override
    public boolean hasLid() {
        if (level == null) {
            return false;
        }
        BlockState blockState = level.getBlockState(worldPosition);
        return level != null && blockState.hasProperty(StockpotBlock.HAS_LID)
               && blockState.getValue(StockpotBlock.HAS_LID);
    }

    public void tick(Level level) {
        // 没放入汤底时，不进行任何 tick
        if (this.status == PUT_SOUP_BASE) {
            return;
        }
        // 下方没有火源
        if (!this.hasHeatSource(level)) {
            return;
        }

        boolean hasLid = this.hasLid();
        // 音效播放
        if (level.getGameTime() % 15 == 0) {
            float volume = hasLid ? 0.075f : 0.2f;
            float pitch = hasLid ? 0.1f + level.random.nextFloat() * 0.05f : 1f + level.random.nextFloat() * 0.1f;
            level.playSound(null,
                    worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5,
                    ModSounds.BLOCK_STOCKPOT.get(), SoundSource.BLOCKS, volume, pitch);
        }
        // 没有盖子时，不进行任何 tick，只生成粒子
        if (!hasLid) {
            this.spawnParticleWithoutLid(level);
            // 不在进行后续逻辑计算
            return;
        } else {
            // 有盖子时，生成白色粒子
            this.spawnParticleWithLid(level);
        }

        // 如果当前状态是放入素材，且素材不为空
        // 因为 isEmpty() 可能耗时，所以每隔 5 tick 检查一次
        if (status == PUT_INGREDIENT && level.getGameTime() % 5 == 0 && !this.isEmpty()) {
            this.setRecipe(level);
            status = COOKING;
            this.refresh();
            return;
        }

        // 如果当前状态是烹饪中，递减当前 tick
        if (status == COOKING) {
            if (currentTick > 0) {
                currentTick--;
                return;
            }
            status = FINISHED;
            currentTick = -1;
            this.inputs.clear();
            this.refresh();
        }
    }

    private void spawnParticleWithLid(Level level) {
        if (level instanceof ServerLevel serverLevel && level.random.nextFloat() < 0.05F) {
            RandomSource random = serverLevel.random;
            serverLevel.sendParticles(ModParticles.COOKING.get(),
                    worldPosition.getX() + 0.5 + random.nextDouble() / 3 * (random.nextBoolean() ? 1 : -1),
                    worldPosition.getY() + 0.375 + random.nextDouble() / 3,
                    worldPosition.getZ() + 0.5 + random.nextDouble() / 3 * (random.nextBoolean() ? 1 : -1),
                    1, 0, 0, 0, 0.05);
        }
    }

    private void spawnParticleWithoutLid(Level level) {
        if (level instanceof ServerLevel serverLevel && serverLevel.random.nextFloat() < 0.25F) {
            int color = this.getBubbleColor();
            serverLevel.sendParticles(new StockpotParticleOptions(Vec3.fromRGB24(color).toVector3f(), 1f),
                    worldPosition.getX() + 0.25 + (level.random.nextFloat() * 0.5F),
                    worldPosition.getY() + 0.375,
                    worldPosition.getZ() + 0.25 + (level.random.nextFloat() * 0.5F),
                    2,
                    (level.random.nextFloat() - 0.5) * 0.1F,
                    0,
                    (level.random.nextFloat() - 0.5) * 0.1F,
                    0);
        }
    }

    private int getBubbleColor() {
        // 需要检查下 recipe 是否更新
        if (this.level != null && this.recipeId != StockpotRecipeSerializer.EMPTY_ID && this.visuals == null) {
            var recipe = this.getRecipeById(this.level, this.recipeId);
            if (recipe != null) {
                recipe.ifLeft(r -> this.visuals = r.visuals())
                        .ifRight(r -> this.visuals = r.visuals());
            }
        }
        if (this.visuals == null) {
            this.visuals = StockpotVisuals.DEFAULT;
        }
        if (status == COOKING) {
            return this.visuals.cookingBubbleColor();
        }
        if (status == FINISHED) {
            return this.visuals.finishedBubbleColor();
        }
        ISoupBase soup = this.getSoupBase();
        if (soup != null) {
            return soup.getBubbleColor();
        }
        return 0xffffff;
    }

    @Override
    public boolean onLitClick(Level level, LivingEntity user, ItemStack stack) {
        BlockState blockState = level.getBlockState(worldPosition);
        boolean hasLid = this.hasLid();

        // 第一种情况，放上盖子
        if (!hasLid && stack.is(ModItems.STOCKPOT_LID.get())) {
            this.setLidItem(stack.split(1));
            this.setChanged();
            level.setBlockAndUpdate(worldPosition, blockState.setValue(StockpotBlock.HAS_LID, true));
            user.playSound(SoundEvents.LANTERN_PLACE, 0.5F, 0.5F);
            ModTrigger.EVENT.trigger(user, ModEventTriggerType.USE_LID_ON_STOCKPOT);
            return true;
        }

        // 第二种情况，取下盖子
        if (hasLid) {
            ItemStack lid = this.getLidItem().isEmpty() ? ModItems.STOCKPOT_LID.get().getDefaultInstance() : this.getLidItem().copy();
            this.setLidItem(ItemStack.EMPTY);
            if (stack.isEmpty()) {
                user.setItemInHand(InteractionHand.MAIN_HAND, lid);
            } else {
                BlockDrop.popResource(level, worldPosition, 0.5, lid);
            }
            this.setChanged();
            level.setBlockAndUpdate(worldPosition, blockState.setValue(StockpotBlock.HAS_LID, false));
            user.playSound(SoundEvents.LANTERN_BREAK, 0.5F, 0.5F);
            return true;
        }

        return false;
    }

    public boolean putLidByDispenser(Level level, ItemStack stack) {
        if (this.hasLid() || !stack.is(ModItems.STOCKPOT_LID.get())) {
            return false;
        }
        BlockState blockState = level.getBlockState(worldPosition);
        this.setLidItem(stack.split(1));
        this.setChanged();
        level.setBlockAndUpdate(worldPosition, blockState.setValue(StockpotBlock.HAS_LID, true));
        level.playSound(null, worldPosition, SoundEvents.LANTERN_PLACE, SoundSource.BLOCKS, 0.5F, 0.5F);
        return true;
    }

    public void popLid(Level level) {
        if (!this.hasLid()) {
            return;
        }
        BlockState blockState = level.getBlockState(worldPosition);
        ItemStack lid = this.getLidItem().isEmpty() ? ModItems.STOCKPOT_LID.get().getDefaultInstance() : this.getLidItem().copy();
        this.setLidItem(ItemStack.EMPTY);
        this.setChanged();
        level.setBlockAndUpdate(worldPosition, blockState.setValue(StockpotBlock.HAS_LID, false));
        BlockDrop.popResource(level, worldPosition, 0.5, lid);
        level.playSound(null, worldPosition, SoundEvents.LANTERN_BREAK, SoundSource.BLOCKS, 0.5F, 0.5F);
    }

    public StockpotContainer getContainer() {
        return new StockpotContainer(this.inputs, this.soupBaseId);
    }

    public void setRecipe(Level levelIn) {
        StockpotContainer container = this.getContainer();

        // 触发事件，允许其他 mod 修改配方
        StockpotMatchRecipeEvent.Pre preEvent = new StockpotMatchRecipeEvent.Pre(levelIn, this, container);
        MinecraftForge.EVENT_BUS.post(preEvent);
        if (preEvent.getOutput() != null) {
            this.applyRecipe(levelIn, container, preEvent.getOutput());
        }

        var stockpotRecipe = this.quickCheck.getRecipeFor(container, levelIn);
        if (stockpotRecipe.isPresent()) {
            this.applyRecipe(levelIn, container, stockpotRecipe.get());
            this.postEvent(levelIn, container);
            return;
        }

        var flexStockpotRecipe = this.flexQuickCheck.getRecipeFor(container, levelIn);
        if (flexStockpotRecipe.isPresent()) {
            this.applyFlexRecipe(levelIn, container, flexStockpotRecipe.get());
            this.postEvent(levelIn, container);
            return;
        }

        this.applySuspiciousRecipe();
        this.postEvent(levelIn, container);
    }

    private void postEvent(Level levelIn, StockpotContainer container) {
        // 触发事件，允许其他 mod 在配方匹配后进行操作
        StockpotMatchRecipeEvent.Post postEvent = new StockpotMatchRecipeEvent.Post(levelIn, this, container, this.recipeId);
        MinecraftForge.EVENT_BUS.post(postEvent);
        if (postEvent.getOutput() != null) {
            this.applyRecipe(levelIn, container, postEvent.getOutput());
        }
    }

    private void applySuspiciousRecipe() {
        this.recipeId = StockpotRecipeSerializer.EMPTY_ID;
        this.visuals = StockpotVisuals.DEFAULT;
        this.result = Items.SUSPICIOUS_STEW.getDefaultInstance();
        this.currentTick = StockpotRecipeSerializer.DEFAULT_TIME;
        this.takeoutCount = 1;
        this.syrupUses = 0;
        this.quality = null;
    }

    private void applyRecipe(Level level, StockpotContainer container, StockpotRecipe recipe) {
        this.recipeId = recipe.getId();
        this.visuals = recipe.visuals();
        this.result = recipe.assemble(container, level.registryAccess());
        this.currentTick = recipe.time();
        this.syrupUses = recipe.syrup() ? this.countIngredients() : 0;
        this.takeoutCount = recipe.syrup()
                ? this.syrupUses
                : Math.min(this.result.getCount(), MAX_TAKEOUT_COUNT);
        this.quality = null;
    }

    private void applyFlexRecipe(Level level, StockpotContainer container, FlexStockpotRecipe recipe) {
        this.recipeId = recipe.getId();
        this.visuals = recipe.visuals();
        this.result = recipe.assemble(container, level.registryAccess());
        this.currentTick = recipe.time();
        this.syrupUses = 0;
        this.quality = null;

        // 计算评分并按倍率调整产出数量
        if (level instanceof ServerLevel serverLevel) {
            // 计算品质
            Quality quality = QualityEvaluator.evaluate(this.inputs, recipe.ingredients(), recipe.getId(), serverLevel.getSeed());
            int finalCount = Math.min(this.result.getCount() * quality.getOutputMultiplier(), MAX_TAKEOUT_COUNT);
            this.result.setCount(finalCount);
            this.quality = quality;
        }
        this.takeoutCount = Math.min(this.result.getCount(), MAX_TAKEOUT_COUNT);
    }

    @Nullable
    private Either<StockpotRecipe, FlexStockpotRecipe> getRecipeById(Level level, ResourceLocation recipeId) {
        RecipeManager manager = level.getRecipeManager();
        StockpotRecipe stockpotRecipe = manager.byType(ModRecipes.STOCKPOT_RECIPE).get(recipeId);
        if (stockpotRecipe != null) {
            return Either.left(stockpotRecipe);
        }
        FlexStockpotRecipe flexStockpotRecipe = manager.byType(ModRecipes.FLEX_STOCKPOT_RECIPE).get(recipeId);
        if (flexStockpotRecipe != null) {
            return Either.right(flexStockpotRecipe);
        }
        return null;
    }

    @Override
    public boolean addSoupBase(Level level, LivingEntity user, ItemStack bucket) {
        // 必须打开盖子才能放入汤底
        if (this.hasLid()) {
            return false;
        }
        // 当前状态是放入汤底
        if (this.status != PUT_SOUP_BASE) {
            return false;
        }
        for (var entry : SoupBaseManager.getAllSoupBases().entrySet()) {
            ResourceLocation key = entry.getKey();
            ISoupBase soupBase = entry.getValue();
            if (soupBase.isSoupBase(bucket)) {
                this.soupBaseId = key;
                this.status = PUT_INGREDIENT;
                this.refresh();

                ItemStack container = soupBase.getReturnContainer(level, user, bucket);
                bucket.shrink(1);
                ItemUtils.getItemToLivingEntity(user, container);
                return true;
            }
        }
        return false;
    }

    @Nullable
    public ItemStack addSoupBaseByDispenser(Level level, ItemStack bucket) {
        // 必须打开盖子才能放入汤底
        if (this.hasLid()) {
            return null;
        }
        // 当前状态是放入汤底
        if (this.status != PUT_SOUP_BASE) {
            return null;
        }
        for (var entry : SoupBaseManager.getAllSoupBases().entrySet()) {
            ResourceLocation key = entry.getKey();
            ISoupBase soupBase = entry.getValue();
            if (soupBase.isSoupBase(bucket)) {
                this.soupBaseId = key;
                this.status = PUT_INGREDIENT;
                this.refresh();

                if (soupBase instanceof FluidSoupBase fluidSoupBase) {
                    SoundEvent sound = fluidSoupBase.getFluid().getFluidType().getSound(SoundActions.BUCKET_EMPTY);
                    if (sound != null) {
                        level.playSound(null, this.worldPosition, sound, SoundSource.BLOCKS, 1, 1);
                    }
                }
                return soupBase.getReturnContainer(level, null, bucket);
            }
        }
        return null;
    }

    @Override
    public boolean removeSoupBase(Level level, LivingEntity user, ItemStack bucket) {
        // 当前是放入食材，但是还没放
        if (this.status == PUT_INGREDIENT && this.isEmpty() && SoupBaseManager.containsSoupBase(this.soupBaseId)) {
            ISoupBase soupBase = this.getSoupBase();
            if (soupBase == null || !soupBase.isContainer(bucket)) {
                return false;
            }
            this.renderEntity = null;
            this.soupBaseId = ModSoupBases.WATER;
            this.status = PUT_SOUP_BASE;
            this.refresh();

            ItemStack container = soupBase.getReturnSoupBase(level, user, bucket);
            bucket.shrink(1);
            ItemUtils.getItemToLivingEntity(user, container);
            return true;
        }
        return false;
    }

    public boolean canInsertIngredient(ItemStack stack) {
        if (this.hasLid() || this.status != PUT_INGREDIENT || stack.isEmpty()) {
            return false;
        }
        if (stack.is(ModItems.STOCKPOT_LID.get()) || stack.is(TagMod.INGREDIENT_BLOCKLIST)) {
            return false;
        }
        return !TetraCompat.isModularItem(stack);
    }

    public void insertIngredient(int slot, ItemStack stack) {
        if (this.level == null || !this.canInsertIngredient(stack)) {
            return;
        }
        if (slot < 0 || slot >= this.inputs.size() || !this.inputs.get(slot).isEmpty()) {
            return;
        }
        this.inputs.set(slot, stack.copyWithCount(1));
        Item containerItem = ItemUtils.getContainerItem(stack);
        if (containerItem != Items.AIR) {
            Block.popResource(this.level, this.worldPosition.above(), containerItem.getDefaultInstance());
        }
        this.refresh();
    }

    public boolean absorbIngredient(Level level, ItemStack stack) {
        if (!this.canInsertIngredient(stack)) {
            return false;
        }

        boolean absorbed = false;
        for (int i = 0; i < this.inputs.size() && !stack.isEmpty(); i++) {
            if (!this.inputs.get(i).isEmpty()) {
                continue;
            }
            Item containerItem = ItemUtils.getContainerItem(stack);
            this.inputs.set(i, stack.split(1));
            if (containerItem != Items.AIR) {
                Block.popResource(level, this.worldPosition.above(), containerItem.getDefaultInstance());
            }
            absorbed = true;
        }

        if (absorbed) {
            level.playSound(null, this.worldPosition,
                    SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.2F,
                    ((level.random.nextFloat() - level.random.nextFloat()) * 0.7F + 1.0F) * 2.0F);
            this.refresh();
        }
        return absorbed;
    }

    public void addAllIngredients(List<ItemStack> ingredients, LivingEntity user) {
        if (this.level == null) {
            return;
        }
        if (this.hasLid()) {
            return;
        }
        if (this.status != PUT_INGREDIENT) {
            return;
        }
        for (int i = 0; i < Math.min(ingredients.size(), this.inputs.size()); i++) {
            ItemStack stack = ingredients.get(i);
            if (stack.isEmpty()) {
                continue;
            }
            // 如果带有容器，此时返还容器
            Item containerItem = ItemUtils.getContainerItem(stack);
            if (containerItem != Items.AIR) {
                ItemUtils.getItemToLivingEntity(user, containerItem.getDefaultInstance());
            }
            this.inputs.set(i, stack.copyWithCount(1));
        }
        level.playSound(null, this.worldPosition,
                SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.2F,
                ((level.random.nextFloat() - level.random.nextFloat()) * 0.7F + 1.0F) * 2.0F);
        this.refresh();
    }

    @Override
    public boolean addIngredient(Level level, LivingEntity user, ItemStack itemStack) {
        if (this.hasLid()) {
            return false;
        }
        if (this.status != PUT_INGREDIENT) {
            return false;
        }
        if (itemStack.is(TagMod.INGREDIENT_BLOCKLIST)) {
            return false;
        }
        // Tetra 兼容
        if (TetraCompat.isModularItem(itemStack)) {
            return false;
        }
        // 检查是否有足够的空间放入食材
        for (int i = 0; i < this.inputs.size(); i++) {
            if (!this.inputs.get(i).isEmpty()) {
                continue;
            }
            // 如果带有容器，此时返还容器
            Item containerItem = ItemUtils.getContainerItem(itemStack);
            if (containerItem != Items.AIR) {
                ItemUtils.getItemToLivingEntity(user, containerItem.getDefaultInstance());
            }
            this.inputs.set(i, itemStack.split(1));
            level.playSound(null, user.getX(), user.getY() + 0.5, user.getZ(),
                    SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.2F,
                    ((level.random.nextFloat() - level.random.nextFloat()) * 0.7F + 1.0F) * 2.0F);
            this.refresh();
            return true;
        }
        return false;
    }

    @Override
    public boolean removeIngredient(Level level, LivingEntity user) {
        if (hasLid()) {
            return false;
        }
        if (status != PUT_INGREDIENT) {
            return false;
        }
        for (int i = this.inputs.size() - 1; i >= 0; i--) {
            ItemStack stack = this.inputs.get(i);
            if (stack.isEmpty()) {
                continue;
            }
            // 检查容器是否符合取出条件
            if (!containerIsMatch(user, stack)) {
                return false;
            }
            this.inputs.set(i, ItemStack.EMPTY);
            ItemUtils.getItemToLivingEntity(user, stack.copy());
            // 如果是流体汤底，且温度过高，玩家会受到伤害
            ISoupBase soupBase = this.getSoupBase();
            if (soupBase instanceof FluidSoupBase fluidSoupBase && fluidSoupBase.getFluid().getFluidType().getTemperature() > 500) {
                user.hurt(level.damageSources().inFire(), 1);
                ModTrigger.EVENT.trigger(user, ModEventTriggerType.HURT_WHEN_TAKEOUT_FROM_STOCKPOT);
            }
            this.refresh();
            return true;
        }
        return false;
    }

    private boolean containerIsMatch(LivingEntity user, ItemStack stack) {
        Item containerItem = ItemUtils.getContainerItem(stack);
        if (containerItem == Items.AIR) {
            return true;
        }
        if (user.getMainHandItem().is(containerItem)) {
            user.getMainHandItem().shrink(1);
            return true;
        }
        sendActionBarMessage(user, "tip.kaleidoscope_cookery.kitchen.remove_ingredient.need_container",
                containerItem.getDefaultInstance().getHoverName());
        return false;
    }

    @Override
    public boolean takeOutProduct(Level level, LivingEntity user, ItemStack stack) {
        if (this.hasLid()) {
            return false;
        }

        // 如果当前状态是烹饪完成
        if (status != FINISHED || this.result.isEmpty() || this.takeoutCount <= 0) {
            return false;
        }

        // 如果是糖浆
        if (this.syrupUses > 0) {
            ItemStack candiedSkewer = this.getSyrupResult(level, stack);
            if (candiedSkewer.isEmpty()) {
                this.sendActionBarMessage(user, "tip.kaleidoscope_cookery.stockpot.need_fruit_skewer");
                return false;
            }

            stack.shrink(1);
            ItemUtils.getItemToLivingEntity(user, candiedSkewer);

            this.syrupUses--;
            this.takeoutCount--;

            level.playSound(null, this.worldPosition, SoundEvents.HONEY_BLOCK_HIT, SoundSource.BLOCKS, 0.8F, 1.0F);
            if (this.syrupUses <= 0) {
                this.resetAfterTakeout();
            }
            this.refresh();
            return true;
        }

        Ingredient carrier = this.getCarrier(level);

        // 兼容容器是否正确
        if (!carrier.isEmpty() && !carrier.test(stack)) {
            Component carrierName = carrier.getItems()[0].getHoverName();
            this.sendActionBarMessage(user, "tip.kaleidoscope_cookery.pot.need_carrier", carrierName);
            return false;
        }
        if (!carrier.isEmpty()) {
            stack.shrink(1);
        }

        ItemStack resultCopy = this.result.copyWithCount(1);
        ItemUtils.getItemToLivingEntity(user, resultCopy);

        if (this.quality != null) {
            QualityUtils.sendFlexResultTip(user, this.quality, this.result.getCount());
            this.quality = null;
        }

        this.takeoutCount--;
        if (this.takeoutCount <= 0) {
            this.resetAfterTakeout();
        }
        this.refresh();
        return true;
    }

    public Ingredient getCarrier(Level level) {
        if (this.recipeId.equals(StockpotRecipeSerializer.EMPTY_ID)) {
            return StockpotRecipeSerializer.DEFAULT_CARRIER;
        }
        var recipe = this.getRecipeById(level, this.recipeId);
        if (recipe == null) {
            return StockpotRecipeSerializer.DEFAULT_CARRIER;
        }
        return recipe.map(StockpotRecipe::carrier, FlexStockpotRecipe::carrier);
    }

    public ItemStack takeOutProductByDispenser(Level level, ItemStack carrierStack) {
        if (this.hasLid() || this.status != FINISHED || this.result.isEmpty() || this.takeoutCount <= 0) {
            return ItemStack.EMPTY;
        }

        if (this.syrupUses > 0) {
            ItemStack candiedSkewer = this.getSyrupResult(level, carrierStack);
            if (candiedSkewer.isEmpty()) {
                return ItemStack.EMPTY;
            }
            carrierStack.shrink(1);
            this.syrupUses--;
            this.takeoutCount--;
            level.playSound(null, this.worldPosition, SoundEvents.HONEY_BLOCK_HIT, SoundSource.BLOCKS, 0.8F, 1.0F);
            if (this.syrupUses <= 0) {
                this.resetAfterTakeout();
            }
            this.refresh();
            return candiedSkewer;
        }

        Ingredient carrier = this.getCarrier(level);
        if (carrier.isEmpty() || !carrier.test(carrierStack)) {
            return ItemStack.EMPTY;
        }
        carrierStack.shrink(1);
        ItemStack resultCopy = this.result.copyWithCount(1);
        this.takeoutCount--;
        if (this.takeoutCount <= 0) {
            this.resetAfterTakeout();
        }
        this.refresh();
        return resultCopy;
    }

    private ItemStack getSyrupResult(Level level, ItemStack carrier) {
        for (StockpotRecipe recipe : level.getRecipeManager().getAllRecipesFor(ModRecipes.STOCKPOT_RECIPE)) {
            if (recipe.syrup()
                && recipe.soupBase().equals(this.soupBaseId)
                && recipe.carrier().test(carrier)) {
                return recipe.result().copyWithCount(1);
            }
        }
        return ItemStack.EMPTY;
    }

    public int countIngredients() {
        int count = 0;
        for (ItemStack input : this.inputs) {
            if (!input.isEmpty()) {
                count++;
            }
        }
        return Math.min(count, MAX_TAKEOUT_COUNT);
    }

    private void resetAfterTakeout() {
        this.status = PUT_SOUP_BASE;
        this.inputs.clear();
        this.recipeId = StockpotRecipeSerializer.EMPTY_ID;
        this.soupBaseId = ModSoupBases.WATER;
        this.result = ItemStack.EMPTY;
        this.currentTick = -1;
        this.takeoutCount = 0;
        this.syrupUses = 0;
        this.quality = null;
        this.renderEntity = null;
    }

    private void sendActionBarMessage(LivingEntity user, String key, Object... args) {
        if (user instanceof ServerPlayer serverPlayer) {
            MutableComponent message = Component.translatable(key, args);
            serverPlayer.connection.send(new ClientboundSetActionBarTextPacket(message));
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put(INPUTS, ContainerHelper.saveAllItems(new CompoundTag(), this.inputs));
        tag.putString(RECIPE_ID, this.recipeId.toString());
        tag.putString(SOUP_BASE_ID, this.soupBaseId.toString());
        tag.put(RESULT, this.result.save(new CompoundTag()));
        tag.putInt(STATUS, this.status);
        tag.putInt(CURRENT_TICK, this.currentTick);
        tag.putInt(TAKEOUT_COUNT, this.takeoutCount);
        tag.putInt(SYRUP_USES, this.syrupUses);
        if (this.quality != null) {
            tag.putInt(QUALITY, this.quality.getId());
        }
        if (!this.lidItem.isEmpty()) {
            tag.put(LID_ITEM, this.lidItem.save(new CompoundTag()));
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        if (tag.contains(INPUTS)) {
            this.inputs = NonNullList.withSize(StockpotRecipe.RECIPES_SIZE, ItemStack.EMPTY);
            ContainerHelper.loadAllItems(tag.getCompound(INPUTS), this.inputs);
        }
        if (tag.contains(RECIPE_ID)) {
            this.recipeId = ResourceLocation.tryParse(tag.getString(RECIPE_ID));
            if (this.level != null && this.recipeId != null) {
                var recipe = this.getRecipeById(this.level, this.recipeId);
                if (recipe != null) {
                    recipe.ifLeft(r -> this.visuals = r.visuals())
                            .ifRight(r -> this.visuals = r.visuals());
                }
            }
        }
        if (tag.contains(SOUP_BASE_ID)) {
            this.soupBaseId = ResourceLocation.tryParse(tag.getString(SOUP_BASE_ID));
        }
        if (tag.contains(RESULT)) {
            this.result = ItemStack.of(tag.getCompound(RESULT));
        }
        this.status = tag.getInt(STATUS);
        this.currentTick = tag.getInt(CURRENT_TICK);
        this.takeoutCount = tag.getInt(TAKEOUT_COUNT);
        this.syrupUses = tag.getInt(SYRUP_USES);
        if (tag.contains(QUALITY, Tag.TAG_INT)) {
            this.quality = Quality.BY_ID.apply(tag.getInt(QUALITY));
        } else {
            this.quality = null;
        }
        if (tag.contains(LID_ITEM)) {
            this.lidItem = ItemStack.of(tag.getCompound(LID_ITEM));
        }
    }

    public boolean isEmpty() {
        for (ItemStack stack : this.inputs) {
            if (!stack.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    public NonNullList<ItemStack> getInputs() {
        return inputs;
    }

    @Override
    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public int getTakeoutCount() {
        return takeoutCount;
    }

    public int getSyrupUses() {
        return syrupUses;
    }

    public ItemStack getResult() {
        return result;
    }

    public ResourceLocation getSoupBaseId() {
        return soupBaseId;
    }

    @Nullable
    public ISoupBase getSoupBase() {
        return SoupBaseManager.getSoupBase(this.soupBaseId);
    }

    public ItemStack getLidItem() {
        return lidItem;
    }

    public void setLidItem(ItemStack lidItem) {
        this.lidItem = lidItem;
    }

    @Override
    @NotNull
    public <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.ITEM_HANDLER && !this.remove) {
            if (this.inputHandler == null) {
                this.inputHandler = LazyOptional.of(() -> new StockpotInputHandler(this));
            }
            return this.inputHandler.cast();
        }
        return super.getCapability(cap, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        if (this.inputHandler != null) {
            this.inputHandler.invalidate();
            this.inputHandler = null;
        }
    }
}