package com.upandaway.createupandaway;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModRegistry {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(UpAndAway.ID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(UpAndAway.ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, UpAndAway.ID);
    public static final DeferredRegister<ArmorMaterial> ARMOR_MATERIALS =
            DeferredRegister.create(Registries.ARMOR_MATERIAL, UpAndAway.ID);
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, UpAndAway.ID);

    public static final Supplier<Block> WIRE_MESH = BLOCKS.register("wire_mesh",
            () -> new WireMeshBlock(Block.Properties.of().strength(3.0f)
                    .sound(SoundType.CHAIN).noOcclusion()));
    public static final Supplier<Block> SPRING_MOTOR = BLOCKS.register("spring_motor",
            () -> new SpringMotorBlock(Block.Properties.of().strength(4.0f)
                    .sound(SoundType.COPPER).noOcclusion()));
    // Reserved for harvesting 0.0.2 saves only. No BlockItem or kinetic connections.
    public static final Supplier<Block> LEGACY_SPRING = BLOCKS.register("torsion_spring",
            () -> new Block(Block.Properties.of().strength(2.5f)
                    .sound(SoundType.COPPER).noOcclusion()));
    public static final Supplier<Block> PLACED_SUIT = BLOCKS.register("placed_flight_suit",
            () -> new FlightDockBlock(Block.Properties.of().strength(1.5f)
                    .sound(SoundType.WOOL).noOcclusion()));
    // Additional dock allows an actual equipped chestplate item to be charged by a kinetic shaft.
    public static final Supplier<Block> FLIGHT_DOCK = BLOCKS.register("flight_dock",
            () -> new FlightDockBlock(Block.Properties.of().strength(4.0f)
                    .sound(SoundType.METAL).noOcclusion()));

    public static final Holder<ArmorMaterial> HOOK_MATERIAL = ARMOR_MATERIALS.register("hook",
            () -> new ArmorMaterial(defense(0, 0, 0, 1), 9,
                    SoundEvents.ARMOR_EQUIP_IRON, () -> Ingredient.EMPTY,
                    List.of(new ArmorMaterial.Layer(id("hook"))), 0.0f, 0.0f));
    public static final Holder<ArmorMaterial> SUIT_MATERIAL = ARMOR_MATERIALS.register("flight_suit",
            () -> new ArmorMaterial(defense(0, 0, 6, 0), 15,
                    SoundEvents.ARMOR_EQUIP_NETHERITE, () -> Ingredient.EMPTY,
                    List.of(new ArmorMaterial.Layer(id("flight_suit"))), 2.0f, 0.0f));

    public static final Supplier<Item> NETHERITE_DUST = ITEMS.register("netherite_dust",
            () -> new Item(new Item.Properties().fireResistant()));
    public static final Supplier<Item> LEVITATION_CORE = ITEMS.register("levitation_core",
            () -> new Item(new Item.Properties().stacksTo(16).fireResistant()));
    public static final Supplier<Item> INCOMPLETE_CORE = ITEMS.register("incomplete_core",
            () -> new IncompleteCoreItem(new Item.Properties().stacksTo(1).fireResistant()));
    public static final Supplier<Item> TORSION_SPRING = ITEMS.register("torsion_spring",
            () -> new Item(new Item.Properties()));
    public static final Supplier<Item> HOOK_BOOTS = ITEMS.register("hook_boots",
            () -> new ArmorItem(HOOK_MATERIAL, ArmorItem.Type.BOOTS,
                    new Item.Properties().stacksTo(1)
                            .component(net.minecraft.core.component.DataComponents.UNBREAKABLE,
                                    new net.minecraft.world.item.component.Unbreakable(true))));
    public static final Supplier<Item> FLIGHT_SUIT = ITEMS.register("flight_suit",
            () -> new FlightSuitItem(SUIT_MATERIAL, new Item.Properties()
                    .stacksTo(1).fireResistant()));

    public static final Supplier<Item> WIRE_MESH_ITEM = ITEMS.register("wire_mesh",
            () -> new BlockItem(WIRE_MESH.get(), new Item.Properties()));
    public static final Supplier<Item> SPRING_MOTOR_ITEM = ITEMS.register("spring_motor",
            () -> new ChargedBlockItem(SPRING_MOTOR.get(), new Item.Properties().stacksTo(1)));
    public static final Supplier<Item> FLIGHT_DOCK_ITEM = ITEMS.register("flight_dock",
            () -> new BlockItem(FLIGHT_DOCK.get(), new Item.Properties()));

    public static final Supplier<BlockEntityType<?>> MOTOR_BE = BLOCK_ENTITIES.register("spring_motor",
            () -> BlockEntityType.Builder.of(SpringMotorBlockEntity::new, SPRING_MOTOR.get()).build(null));
    public static final Supplier<BlockEntityType<?>> DOCK_BE = BLOCK_ENTITIES.register("flight_dock",
            () -> BlockEntityType.Builder.of(FlightDockBlockEntity::new, FLIGHT_DOCK.get(), PLACED_SUIT.get()).build(null));

    public static final Supplier<CreativeModeTab> TAB = TABS.register("main", () ->
            CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.create_up_and_away"))
                    .icon(() -> new net.minecraft.world.item.ItemStack(LEVITATION_CORE.get()))
                    .displayItems((params, out) -> {
                        out.accept(NETHERITE_DUST.get());
                        out.accept(LEVITATION_CORE.get());
                        out.accept(INCOMPLETE_CORE.get());
                        out.accept(TORSION_SPRING.get());
                        out.accept(HOOK_BOOTS.get());
                        out.accept(WIRE_MESH_ITEM.get());
                        out.accept(SPRING_MOTOR_ITEM.get());
                        out.accept(FLIGHT_SUIT.get());
                        out.accept(FLIGHT_DOCK_ITEM.get());
                    }).build());

    private static Map<ArmorItem.Type, Integer> defense(int head, int legs, int chest, int feet) {
        EnumMap<ArmorItem.Type, Integer> map = new EnumMap<>(ArmorItem.Type.class);
        map.put(ArmorItem.Type.HELMET, head);
        map.put(ArmorItem.Type.LEGGINGS, legs);
        map.put(ArmorItem.Type.CHESTPLATE, chest);
        map.put(ArmorItem.Type.BOOTS, feet);
        map.put(ArmorItem.Type.BODY, 0);
        return map;
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(UpAndAway.ID, path);
    }

    private ModRegistry() {}
}
