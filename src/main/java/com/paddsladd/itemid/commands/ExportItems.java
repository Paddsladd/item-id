package com.paddsladd.itemid.commands;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.CommandDispatcher;
import com.paddsladd.itemid.utils.ItemTranslationKeys;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.network.chat.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.List;
import java.util.Locale;

import static com.paddsladd.itemid.ItemID.*;

public class ExportItems {
    public static void register(CommandDispatcher<FabricClientCommandSource> dispatcher, CommandBuildContext commandBuildContext) {
        dispatcher.register(ClientCommands.literal(COMMAND_BASE)
                .executes(ctx -> exportToFile(ctx, "items.json"))
                .then(ClientCommands.literal("file")
                        .then(ClientCommands.argument("path", StringArgumentType.greedyString())
                                .executes(ctx ->
                                        exportToFile(ctx, StringArgumentType.getString(ctx, "path"))))));
    }

    private static int exportToFile(CommandContext<FabricClientCommandSource> ctx, String path) {
        FabricClientCommandSource source = ctx.getSource();
        Path target;

        try {
            target = EXPORT_DIR.resolve(path.trim()).normalize();
        } catch (InvalidPathException e) {
            source.sendError(Component.literal("Invalid path: " + e.getReason()));
            return 0;
        }

        if (!target.startsWith(EXPORT_DIR) || target.equals(EXPORT_DIR)) {
            source.sendError(Component.literal("The path must be a file inside the exports folder"));
            return 0;
        }

        if (!target.getFileName().toString().contains(".")) {
            target = target.resolveSibling(target.getFileName() + ".json");
        }

        try {
            Files.createDirectories(target.getParent());

            if (!target.getParent().toRealPath().startsWith(EXPORT_DIR.toRealPath())) {
                source.sendError(Component.literal("The path must be a file inside the exports folder"));
                return 0;
            }

            final List<String> KEYS = ItemTranslationKeys.getAll();

            if (target.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".json")) {
                Gson gson = new GsonBuilder()
                        .setPrettyPrinting()
                        .create();

                Files.writeString(target, gson.toJson(KEYS), StandardCharsets.UTF_8);
            } else {
                Files.write(target, KEYS, StandardCharsets.UTF_8);
            }
        } catch (IOException e) {
            LOGGER.error("Failed to export item keys to {}", target, e);
            source.sendError(Component.literal("Failed to export: " + e.getMessage()));
            return 0;
        }

        return Command.SINGLE_SUCCESS;
    }
}
