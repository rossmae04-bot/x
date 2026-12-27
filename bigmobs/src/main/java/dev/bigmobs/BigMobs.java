package dev.bigmobs;

import com.mojang.brigadier.context.CommandContext;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class BigMobs implements ModInitializer {
    public static volatile boolean enabled = false;
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("bigmobs.txt");

    @Override
    public void onInitialize() {
        try {
            if (Files.exists(FILE)) enabled = Files.readString(FILE).contains("enabled=true");
        } catch (IOException ignored) {}

        CommandRegistrationCallback.EVENT.register((dispatcher, registries, environment) ->
            dispatcher.register(Commands.literal("bigmobs")
                .requires(source -> source.hasPermission(2))
                .executes(context -> report(context))
                .then(Commands.literal("toggle").executes(context -> set(context, !enabled)))
                .then(Commands.literal("on").executes(context -> set(context, true)))
                .then(Commands.literal("off").executes(context -> set(context, false)))
                .then(Commands.literal("status").executes(context -> report(context)))));
    }

    private static int set(CommandContext<CommandSourceStack> context, boolean value) {
        enabled = value;
        try {
            Files.writeString(FILE, "enabled=" + value);
        } catch (IOException ignored) {}
        return report(context);
    }

    private static int report(CommandContext<CommandSourceStack> context) {
        context.getSource().sendSuccess(
            () -> Component.literal("Big mobs: " + (enabled ? "ON" : "OFF")), false);
        return 1;
    }
}
