package com.paddsladd.itemid.commands;

import com.mojang.brigadier.CommandDispatcher;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.commands.CommandBuildContext;

public class exportItems {
    public static void register(CommandDispatcher<FabricClientCommandSource> dispatcher, CommandBuildContext ctx) {
        dispatcher.register(ClientCommands.literal(""))
    }
}
