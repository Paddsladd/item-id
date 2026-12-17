package com.paddsladd.itemid;

import com.paddsladd.itemid.commands.ExportItems;
import com.paddsladd.itemid.commands.WriteBactromodConfig;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;

public class ItemID implements ClientModInitializer {
    public final static String MOD_ID = "item-id";
    public final static Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final String COMMAND_BASE = "exportitems";
    public static final Path EXPORT_DIR = FabricLoader
            .getInstance()
            .getGameDir()
            .resolve("item_exports")
            .toAbsolutePath()
            .normalize();

    @Override
    public void onInitializeClient() {
        ClientCommandRegistrationCallback.EVENT.register(ExportItems::register);
        ClientCommandRegistrationCallback.EVENT.register(WriteBactromodConfig::register);
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}