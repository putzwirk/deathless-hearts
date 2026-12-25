package com.putzwirk.deathless_hearts;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.Collection;

public final class DeathlessCommands {
    private DeathlessCommands() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("deathless")
                .requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
                .then(Commands.literal("grant")
                        .then(Commands.argument("target", EntityArgument.player())
                                .executes(context -> grant(context.getSource(), EntityArgument.getPlayer(context, "target")))))
                .then(Commands.literal("clear")
                        .executes(context -> clear(context.getSource(), context.getSource().getServer().getPlayerList().getPlayers()))
                        .then(Commands.argument("targets", EntityArgument.players())
                                .executes(context -> clear(context.getSource(), EntityArgument.getPlayers(context, "targets"))))));
    }

    private static int grant(CommandSourceStack source, ServerPlayer player) {
        String playerName = player.getGameProfile().name();
        DeathlessHeartsLogic.GrantResult result = DeathlessHeartsLogic.grantBonus(player);
        if (result == DeathlessHeartsLogic.GrantResult.GRANTED) {
            source.sendSuccess(() -> Component.translatable("message.deathless_hearts.grant", playerName), true);
            return 1;
        }
        if (result == DeathlessHeartsLogic.GrantResult.AT_MAX) {
            source.sendFailure(Component.translatable("message.deathless_hearts.grant_max", playerName));
        } else {
            source.sendFailure(Component.literal("Bonus grant already pending for " + playerName));
        }
        return 0;
    }

    private static int clear(CommandSourceStack source, Collection<ServerPlayer> players) {
        for (ServerPlayer player : players) {
            DeathlessHeartsLogic.clearBonus(player);
        }
        int count = players.size();
        source.sendSuccess(() -> Component.literal("Cleared bonus hearts of " + count), true);
        return count;
    }
}
