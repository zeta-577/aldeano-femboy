package com.femboy;

import com.google.common.collect.ImmutableSet;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class FemboyMod implements ModInitializer {
    public static final VillagerProfession FEMBOY = new VillagerProfession("femboy",
            poi -> false, poi -> false, ImmutableSet.of(), ImmutableSet.of(),
            SoundEvents.VILLAGER_CELEBRATE);

    public static final Item OREJAS = new Item(new Item.Properties().stacksTo(16));
    public static final Item MONO_ROSA = new MonoRosaItem(new Item.Properties().stacksTo(1));
    public static final Block PELUCHE = new Block(BlockBehaviour.Properties.of()
            .strength(0.5f).sound(SoundType.WOOL).noOcclusion());
    public static final Item PELUCHE_ITEM = new BlockItem(PELUCHE, new Item.Properties());

    @Override
    public void onInitialize() {
        Registry.register(BuiltInRegistries.VILLAGER_PROFESSION, id("femboy"), FEMBOY);
        Registry.register(BuiltInRegistries.ITEM, id("orejas"), OREJAS);
        Registry.register(BuiltInRegistries.ITEM, id("mono_rosa"), MONO_ROSA);
        Registry.register(BuiltInRegistries.BLOCK, id("peluche"), PELUCHE);
        Registry.register(BuiltInRegistries.ITEM, id("peluche"), PELUCHE_ITEM);
        Transformacion.registrar();

        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(e -> {
            e.accept(OREJAS);
            e.accept(MONO_ROSA);
            e.accept(PELUCHE_ITEM);
        });

        UseEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
            if (player.isSpectator() || !(entity instanceof Villager aldeano) || aldeano.isBaby()
                    || !aldeano.isAlive() || aldeano.isTrading() || aldeano.isSleeping()) {
                return InteractionResult.PASS;
            }
            ItemStack stack = player.getItemInHand(hand);
            boolean esFemboy = aldeano.getVillagerData().getProfession() == FEMBOY;

            if (!esFemboy && stack.is(OREJAS)) {
                if (!level.isClientSide()) {
                    Transformacion.poner(aldeano);
                    stack.consume(1, player);
                }
                return InteractionResult.sidedSuccess(level.isClientSide());
            }
            if (esFemboy && hand == InteractionHand.MAIN_HAND && stack.isEmpty()
                    && player.isShiftKeyDown()) {
                if (!level.isClientSide()) {
                    Transformacion.quitar(aldeano);
                    player.getInventory().placeItemBackInInventory(new ItemStack(OREJAS));
                }
                return InteractionResult.sidedSuccess(level.isClientSide());
            }
            return InteractionResult.PASS;
        });
    }

    public static ResourceLocation id(String nombre) {
        return ResourceLocation.fromNamespaceAndPath("femboy", nombre);
    }
}
