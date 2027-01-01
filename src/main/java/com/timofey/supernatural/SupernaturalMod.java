package com.timofey.supernatural;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(SupernaturalMod.ID)
public class SupernaturalMod {
    public static final String ID = "supernatural";

    private static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ID);
    private static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, ID);

    public static final RegistryObject<EntityType<HunterEntity>> DEAN = hunter("dean");
    public static final RegistryObject<EntityType<HunterEntity>> SAM = hunter("sam");

    public static final RegistryObject<Item> DEAN_EGG = ITEMS.register("dean_spawn_egg",
            () -> new ForgeSpawnEggItem(DEAN, 0x4a3b2a, 0x8a9a5b, new Item.Properties()));
    public static final RegistryObject<Item> SAM_EGG = ITEMS.register("sam_spawn_egg",
            () -> new ForgeSpawnEggItem(SAM, 0x2f4050, 0xb08050, new Item.Properties()));

    private static RegistryObject<EntityType<HunterEntity>> hunter(String name) {
        return ENTITIES.register(name, () -> EntityType.Builder
                .of(HunterEntity::new, MobCategory.CREATURE)
                .sized(0.6F, 1.8F)
                .clientTrackingRange(10)
                .build(ID + ":" + name));
    }

    public SupernaturalMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ENTITIES.register(bus);
        ITEMS.register(bus);
        bus.addListener(this::attributes);
        bus.addListener(this::creativeTab);
        MinecraftForge.EVENT_BUS.addListener(this::noFriendlyFire);
    }

    private void attributes(EntityAttributeCreationEvent event) {
        event.put(DEAN.get(), HunterEntity.createAttributes().build());
        event.put(SAM.get(), HunterEntity.createAttributes().build());
    }

    private void creativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            event.accept(DEAN_EGG.get());
            event.accept(SAM_EGG.get());
        }
    }

    // Стрелы и удары братьев не задевают игроков и друг друга
    private void noFriendlyFire(LivingAttackEvent event) {
        if (event.getSource().getEntity() instanceof HunterEntity
                && (event.getEntity() instanceof Player || event.getEntity() instanceof HunterEntity)) {
            event.setCanceled(true);
        }
    }
}
