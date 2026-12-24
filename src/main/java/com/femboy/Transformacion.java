package com.femboy;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.ItemLike;

public class Transformacion {
    // Guarda lo que era antes, para devolverlo igual
    private static final AttachmentType<CompoundTag> ANTES =
            AttachmentRegistry.createPersistent(FemboyMod.id("antes"), CompoundTag.CODEC);

    static void registrar() {
    }

    static void poner(Villager v) {
        var ops = v.registryAccess().createSerializationContext(NbtOps.INSTANCE);
        CompoundTag antes = new CompoundTag();
        antes.putString("profesion", net.minecraft.core.registries.BuiltInRegistries.VILLAGER_PROFESSION
                .getKey(v.getVillagerData().getProfession()).toString());
        antes.putInt("nivel", v.getVillagerData().getLevel());
        antes.putInt("xp", v.getVillagerXp());
        MerchantOffers.CODEC.encodeStart(ops, v.getOffers()).result()
                .ifPresent(t -> antes.put("ofertas", t));
        v.setAttached(ANTES, antes);

        // Suelta su mesa de trabajo
        v.releasePoi(MemoryModuleType.JOB_SITE);
        v.releasePoi(MemoryModuleType.POTENTIAL_JOB_SITE);
        v.getBrain().eraseMemory(MemoryModuleType.JOB_SITE);
        v.getBrain().eraseMemory(MemoryModuleType.POTENTIAL_JOB_SITE);

        v.setVillagerData(v.getVillagerData().setProfession(FemboyMod.FEMBOY).setLevel(1));
        v.setVillagerXp(1); // con experiencia no pierde la profesión
        MerchantOffers ofertas = v.getOffers();
        ofertas.clear();
        ofertas.add(trato(1, Items.COOKIE, 4));
        ofertas.add(trato(2, Items.PINK_DYE, 8));
        ofertas.add(trato(2, Items.PINK_PETALS, 8));
        ofertas.add(trato(4, Items.CAKE, 1));
        ofertas.add(trato(5, FemboyMod.PELUCHE_ITEM, 1));
        ofertas.add(trato(6, Items.CHERRY_SAPLING, 3));
        ofertas.add(trato(8, Items.AXOLOTL_SPAWN_EGG, 1));
        ofertas.add(trato(10, FemboyMod.MONO_ROSA, 1));
        v.refreshBrain((ServerLevel) v.level());
        efectos(v);
    }

    static void quitar(Villager v) {
        var ops = v.registryAccess().createSerializationContext(NbtOps.INSTANCE);
        CompoundTag antes = v.getAttached(ANTES);
        VillagerProfession profesion = VillagerProfession.NONE;
        int nivel = 1;
        int xp = 0;
        MerchantOffers viejas = null;
        if (antes != null) {
            profesion = net.minecraft.core.registries.BuiltInRegistries.VILLAGER_PROFESSION.get(
                    net.minecraft.resources.ResourceLocation.parse(antes.getString("profesion")));
            nivel = antes.getInt("nivel");
            xp = antes.getInt("xp");
            Tag t = antes.get("ofertas");
            if (t != null) viejas = MerchantOffers.CODEC.parse(ops, t).result().orElse(null);
        }
        v.setVillagerData(v.getVillagerData().setProfession(profesion).setLevel(nivel));
        v.setVillagerXp(xp);
        if (viejas != null) {
            MerchantOffers ofertas = v.getOffers();
            ofertas.clear();
            ofertas.addAll(viejas);
        }
        v.removeAttached(ANTES);
        v.refreshBrain((ServerLevel) v.level());
        efectos(v);
    }

    private static MerchantOffer trato(int esmeraldas, ItemLike item, int cantidad) {
        return new MerchantOffer(new ItemCost(Items.EMERALD, esmeraldas),
                new ItemStack(item, cantidad), 9999, 1, 0f);
    }

    private static void efectos(Villager v) {
        ((ServerLevel) v.level()).sendParticles(ParticleTypes.HEART,
                v.getX(), v.getY() + 1.8, v.getZ(), 12, 0.4, 0.4, 0.4, 0);
        v.playSound(SoundEvents.VILLAGER_CELEBRATE, 1f, 1.4f);
    }
}
