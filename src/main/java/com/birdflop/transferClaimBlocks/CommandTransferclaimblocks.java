package com.birdflop.transferClaimBlocks;

import me.ryanhamshire.GriefPrevention.DataStore;
import me.ryanhamshire.GriefPrevention.GriefPrevention;
import me.ryanhamshire.GriefPrevention.PlayerData;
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
        if (!command.testPermission(sender)) { // sends the permission message itself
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
        if (player.getUniqueId().equals(getter.getUniqueId())) {
            sender.sendMessage(ChatColor.DARK_RED + "You cannot send blocks to yourself");
            return true;
        }
        if (!getter.isOnline() && !getter.hasPlayedBefore()) {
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
        DataStore dataStore = GriefPrevention.instance.dataStore;
        PlayerData senderData = dataStore.getPlayerData(player.getUniqueId());
        PlayerData getterData = dataStore.getPlayerData(getter.getUniqueId());
        if (sent > senderData.getRemainingClaimBlocks()) {
            sender.sendMessage(ChatColor.DARK_RED + "You do not have enough claim blocks for that");
            return true;
        }
        int senderBonus;
        int getterBonus;
        try {
            senderBonus = Math.subtractExact(senderData.getBonusClaimBlocks(), sent);
            getterBonus = Math.addExact(getterData.getBonusClaimBlocks(), sent);
        } catch (ArithmeticException e) {
            sender.sendMessage(ChatColor.DARK_RED + "That player cannot receive that many claim blocks");
            return true;
        }
        senderData.setBonusClaimBlocks(senderBonus);
        getterData.setBonusClaimBlocks(getterBonus);
        // Save both now, or a restart loses an offline player's blocks and a crash can duplicate them
        dataStore.savePlayerDataSync(player.getUniqueId(), senderData);
        dataStore.savePlayerDataSync(getter.getUniqueId(), getterData);

        sender.sendMessage(ChatColor.GREEN + "You sent " + sent + " claim blocks to " + getter.getName());
        Player rec = getter.getPlayer();
        if (rec != null) {
            rec.sendMessage(ChatColor.GREEN + "You received " + sent + " claim blocks from " + player.getName());
        }
        return true;
    }
}
