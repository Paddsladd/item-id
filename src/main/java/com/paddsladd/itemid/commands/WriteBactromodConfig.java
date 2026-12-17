package com.paddsladd.itemid.commands;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.CommandDispatcher;
import com.paddsladd.itemid.utils.ItemTranslationKeys;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.network.chat.Component;

import java.io.IOException;
import java.nio.file.*;

import static com.paddsladd.itemid.ItemID.*;

public class WriteBactromodConfig {
    static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("bactromod.json");

    public static void register(CommandDispatcher<FabricClientCommandSource> dispatcher, CommandBuildContext commandBuildContext) {
        dispatcher.register(ClientCommands.literal(COMMAND_BASE)
                .then(ClientCommands.literal("bactromod")
                        .then(ClientCommands.argument("item_scaling", IntegerArgumentType.integer(1, 100))
                                .executes(WriteBactromodConfig::writeConfig))));
    }

    private static int writeConfig(CommandContext<FabricClientCommandSource> ctx) {
        FabricClientCommandSource source = ctx.getSource();
        int itemScalingFactor = IntegerArgumentType.getInteger(ctx, "item_scaling");

        try {
            if (!Files.exists(CONFIG_PATH)) {
                source.sendError(Component.literal("BactroMod config not found."));
                LOGGER.warn("BactroMod config ({}) not found", CONFIG_PATH.toString());
                return 0;
            }

            Gson gson = new GsonBuilder().setPrettyPrinting().create();
            JsonObject json = JsonParser.parseString(Files.readString(CONFIG_PATH)).getAsJsonObject();
            JsonObject itemScalingFactors = new JsonObject();

            for (String item : ItemTranslationKeys.getAll()) {
                itemScalingFactors.addProperty(item, itemScalingFactor);
            }

            json.add("itemScalingFactors", itemScalingFactors);
            Files.writeString(CONFIG_PATH, gson.toJson(json));
        } catch (IOException e) {
            source.sendError(Component.literal("Failed to write to " + e.getMessage()));
            LOGGER.warn("Couldn't write to bactromod.json", e);
            return 0;
        }

        return Command.SINGLE_SUCCESS;
    }
}
