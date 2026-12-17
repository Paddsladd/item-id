package com.paddsladd.itemid.utils;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.List;
import java.util.stream.Stream;

public class ItemTranslationKeys {
    private static Stream<Item> get() {
        return BuiltInRegistries.ITEM.stream()
                .filter(item -> item != Items.AIR);
    }

    public static List<String> getAll() {
        return get()
                .map(Item::getDescriptionId)
                .sorted()
                .toList();
    }

    public static List<String> getNamespace(String namespace) {
        return get()
                .filter(item -> BuiltInRegistries.ITEM.getKey(item).getNamespace().equals(namespace))
                .map(Item::getDescriptionId)
                .sorted()
                .toList();
    }
}
