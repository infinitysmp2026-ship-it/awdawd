package com.pixy.respect.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.pixy.respect.RespectManager;
import com.pixy.respect.RespectPose;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import java.util.Collection;

import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

public final class RespectCommands {
    private RespectCommands() {}

    private static boolean isOp(ServerCommandSource src) {
        return src.hasPermissionLevel(2);
    }

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        registerPose(dispatcher, "bowdown", RespectPose.BOW_DOWN, "Bow Down");
        registerPose(dispatcher, "salute", RespectPose.SALUTE, "Salute");
        registerPose(dispatcher, "kneel", RespectPose.KNEEL, "Kneel");

        dispatcher.register(literal("respectreset")
                .executes(ctx -> resetSelf(ctx.getSource()))
                .then(argument("targets", EntityArgumentType.players())
                        .requires(RespectCommands::isOp)
                        .executes(ctx -> reset(ctx.getSource(),
                                EntityArgumentType.getPlayers(ctx, "targets")))));
    }

    private static void registerPose(CommandDispatcher<ServerCommandSource> dispatcher,
                                     String name, RespectPose pose, String label) {
        LiteralArgumentBuilder<ServerCommandSource> root = literal(name)
                .requires(RespectCommands::isOp)
                .then(argument("targets", EntityArgumentType.players())
                        .executes(ctx -> apply(ctx, pose, label, true)))
                .then(literal("on")
                        .then(argument("targets", EntityArgumentType.players())
                                .executes(ctx -> apply(ctx, pose, label, true))))
                .then(literal("off")
                        .then(argument("targets", EntityArgumentType.players())
                                .executes(ctx -> apply(ctx, pose, label, false))));
        dispatcher.register(root);
    }

    private static int apply(CommandContext<ServerCommandSource> ctx, RespectPose pose, String label, boolean on)
            throws CommandSyntaxException {
        Collection<ServerPlayerEntity> targets = EntityArgumentType.getPlayers(ctx, "targets");
        MinecraftServer server = ctx.getSource().getServer();
        int count = 0;
        for (ServerPlayerEntity p : targets) {
            if (on) {
                RespectManager.set(server, p.getUuid(), pose); // replaces any other pose
                count++;
            } else if (RespectManager.get(p.getUuid()) == pose) {
                RespectManager.set(server, p.getUuid(), RespectPose.NONE);
                count++;
            }
        }
        final int n = count;
        ctx.getSource().sendFeedback(() -> Text.literal(label + (on ? " ON for " : " OFF for ") + n + " player(s)"), false);
        return n;
    }

    private static int reset(ServerCommandSource src, Collection<ServerPlayerEntity> targets) {
        MinecraftServer server = src.getServer();
        for (ServerPlayerEntity p : targets) {
            RespectManager.set(server, p.getUuid(), RespectPose.NONE);
        }
        final int n = targets.size();
        src.sendFeedback(() -> Text.literal("Respect animations reset for " + n + " player(s)"), false);
        return n;
    }

    private static int resetSelf(ServerCommandSource src) throws CommandSyntaxException {
        ServerPlayerEntity p = src.getPlayerOrThrow();
        RespectManager.set(src.getServer(), p.getUuid(), RespectPose.NONE);
        src.sendFeedback(() -> Text.literal("Your respect animation was reset"), false);
        return 1;
    }
}
