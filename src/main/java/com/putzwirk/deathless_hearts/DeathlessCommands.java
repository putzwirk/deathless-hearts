package com.putzwirk.deathless_hearts;

import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextComponentTranslation;

import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class DeathlessCommands extends CommandBase {
    @Override
    public String getName() {
        return "deathless";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "deathless <grant|clear> [player]";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (args.length == 0) {
            sender.sendMessage(new TextComponentString("Usage: /" + getUsage(sender)));
            return;
        }
        String sub = args[0].toLowerCase(Locale.ROOT);
        if ("grant".equals(sub)) {
            if (args.length < 2) {
                sender.sendMessage(new TextComponentString("Usage: /deathless grant <player>"));
                return;
            }
            EntityPlayerMP target = CommandBase.getPlayer(server, sender, args[1]);
            String name = target.getGameProfile().getName();
            DeathlessHeartsLogic.GrantResult result = DeathlessHeartsLogic.grantBonus(target);
            if (result == DeathlessHeartsLogic.GrantResult.GRANTED) {
                sender.sendMessage(new TextComponentTranslation("message.deathless_hearts.grant", name));
                return;
            }
            if (result == DeathlessHeartsLogic.GrantResult.AT_MAX) {
                sender.sendMessage(new TextComponentTranslation("message.deathless_hearts.grant_max", name));
            } else {
                sender.sendMessage(new TextComponentString("Bonus grant already pending for " + name));
            }
            return;
        }
        if ("clear".equals(sub)) {
            if (args.length >= 2) {
                EntityPlayerMP target = CommandBase.getPlayer(server, sender, args[1]);
                DeathlessHeartsLogic.clearBonus(target);
                sender.sendMessage(new TextComponentString("Cleared bonus hearts of 1"));
                return;
            }
            List<EntityPlayerMP> players = server.getPlayerList().getPlayers();
            int count = 0;
            for (EntityPlayerMP player : players) {
                DeathlessHeartsLogic.clearBonus(player);
                count++;
            }
            sender.sendMessage(new TextComponentString("Cleared bonus hearts of " + count));
            return;
        }
        sender.sendMessage(new TextComponentString("Usage: /" + getUsage(sender)));
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args, BlockPos targetPos) {
        if (args.length == 1) {
            return CommandBase.getListOfStringsMatchingLastWord(args, "grant", "clear");
        }
        if (args.length == 2) {
            return CommandBase.getListOfStringsMatchingLastWord(args, server.getOnlinePlayerNames());
        }
        return Collections.emptyList();
    }
}
