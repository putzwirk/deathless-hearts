package com.putzwirk.deathless_hearts;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.Collection;

public class DeathlessCommands {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("deathless")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("grant")
                        .then(Commands.argument("target", EntityArgument.player())
                                .executes(context -> grant(context.getSource(), EntityArgument.getPlayer(context, "target")))))
                .then(Commands.literal("clear")
                        .executes(context -> clearAll(context.getSource()))
                        .then(Commands.argument("targets", EntityArgument.players())
                                .executes(context -> clearTargets(context.getSource(), EntityArgument.getPlayers(context, "targets"))))));
    }

    private static int grant(CommandSourceStack source, ServerPlayer player) {
        if (DeathlessHeartsLogic.grantBonus(player)) {
            source.sendSuccess(() -> Component.translatable("message.deathless_hearts.grant", player.getGameProfile().getName()), true);
            return 1;
        }
        source.sendFailure(Component.translatable("message.deathless_hearts.grant_max", player.getGameProfile().getName()));
        return 0;
    }

    private static int clearAll(CommandSourceStack source) {
        Collection<ServerPlayer> players = source.getServer().getPlayerList().getPlayers();
        for (ServerPlayer player : players) {
            DeathlessHeartsLogic.clearBonus(player);
        }
        int count = players.size();
        source.sendSuccess(() -> Component.translatable("message.deathless_hearts.cleared_all", count), true);
        return count;
    }

    private static int clearTargets(CommandSourceStack source, Collection<ServerPlayer> targets) {
        for (ServerPlayer player : targets) {
            DeathlessHeartsLogic.clearBonus(player);
        }
        int count = targets.size();
        source.sendSuccess(() -> Component.translatable("message.deathless_hearts.cleared_all", count), true);
        return count;
    }
}
