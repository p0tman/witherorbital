package dev.orbital;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.entity.Entity;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;

public final class OrbitalCommand {
    private OrbitalCommand() {}

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(CommandManager.literal("witherorbital")
                .requires(src -> src.hasPermissionLevel(2))
                .then(CommandManager.literal("flat")
                        .executes(c -> start(c, OrbitalManager.Mode.FLAT, OrbitalManager.DEFAULT_RADIUS))
                        .then(CommandManager.argument("radius", IntegerArgumentType.integer(5, OrbitalManager.MAX_RADIUS))
                                .executes(c -> start(c, OrbitalManager.Mode.FLAT, IntegerArgumentType.getInteger(c, "radius")))))
                .then(CommandManager.literal("circle")
                        .executes(c -> start(c, OrbitalManager.Mode.CIRCLE, OrbitalManager.DEFAULT_RADIUS))
                        .then(CommandManager.argument("radius", IntegerArgumentType.integer(5, OrbitalManager.MAX_RADIUS))
                                .executes(c -> start(c, OrbitalManager.Mode.CIRCLE, IntegerArgumentType.getInteger(c, "radius")))))
                .then(CommandManager.literal("stop")
                        .executes(c -> {
                            OrbitalManager.stopAll();
                            c.getSource().sendFeedback(() -> Text.literal("Wither orbital stopped."), true);
                            return 1;
                        })));
    }

    private static int start(CommandContext<ServerCommandSource> c, OrbitalManager.Mode mode, int radius)
            throws CommandSyntaxException {
        ServerCommandSource src = c.getSource();
        Entity owner = src.getEntity();
        OrbitalManager.start(src.getWorld(), src.getPosition(), mode, radius, owner);
        src.sendFeedback(() -> Text.literal("Wither orbital (" + mode.name().toLowerCase() + ", radius " + radius + ") incoming."), true);
        return 1;
    }
}
