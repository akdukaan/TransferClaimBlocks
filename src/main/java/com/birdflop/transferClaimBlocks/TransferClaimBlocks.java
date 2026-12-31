package com.birdflop.transferClaimBlocks;

import org.bstats.bukkit.Metrics;
import org.bukkit.plugin.java.JavaPlugin;

import me.ryanhamshire.GriefPrevention.GriefPrevention;

public final class TransferClaimBlocks extends JavaPlugin {

    @Override
    public void onEnable() {
        // Plugin startup logic
        UpdateChecker.run(this, "transferclaimblocks");
        getCommand("transferclaimblocks").setExecutor(new CommandTransferclaimblocks());

        new Metrics(this, 36388);
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }
}
