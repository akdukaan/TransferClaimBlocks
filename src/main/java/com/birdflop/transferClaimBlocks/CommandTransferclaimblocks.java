package com.birdflop.transferClaimBlocks;

import me.ryanhamshire.GriefPrevention.GriefPrevention;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class CommandTransferclaimblocks implements CommandExecutor {
    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!sender.hasPermission("transferclaimblocks.command.transferclaimblocks")) {
            sender.sendMessage(Bukkit.permissionMessage());
            return true;
        }
        if (args.length < 2) {
            return false;
        }
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.DARK_RED + "This command is for players only");
            return true;
        }
        Player player = (Player) sender;
        OfflinePlayer getter = Bukkit.getOfflinePlayer(args[0]);
        if (player.getName().equals(getter.getName())) {
            sender.sendMessage(ChatColor.DARK_RED + "You cannot send blocks to yourself");
            return true;
        }
        if (!getter.hasPlayedBefore()) {
            sender.sendMessage(ChatColor.DARK_RED + "That player does not exist");
            return true;
        }
        int sent;
        try {
            sent = Integer.parseInt(args[1]);
        } catch (NumberFormatException e) {
            sender.sendMessage(ChatColor.DARK_RED + "That is not a valid number");
            return true;
        }
        if (sent < 1) {
            sender.sendMessage(ChatColor.DARK_RED + "You must send a positive number of claim blocks");
            return true;
        }
        int remaining = GriefPrevention.instance.dataStore.getPlayerData(player.getUniqueId()).getRemainingClaimBlocks();
        if (sent > remaining) {
            sender.sendMessage(ChatColor.DARK_RED + "You do not have enough claim blocks for that");
            return true;
        }
        GriefPrevention.instance.dataStore.getPlayerData(player.getUniqueId()).setBonusClaimBlocks(GriefPrevention.instance.dataStore.getPlayerData(player.getUniqueId()).getBonusClaimBlocks() - sent);
        GriefPrevention.instance.dataStore.getPlayerData(getter.getUniqueId()).setBonusClaimBlocks(GriefPrevention.instance.dataStore.getPlayerData(getter.getUniqueId()).getBonusClaimBlocks() + sent);

        sender.sendMessage(ChatColor.GREEN + "You sent " + sent + " claim blocks to " + getter.getName());
        if (getter.isOnline()) {
            Player rec = (Player) getter;
            rec.sendMessage(ChatColor.GREEN + "You received " + sent + " claim blocks from " + player.getName());
        }
        return true;
    }
}
