package com.birdflop.transferClaimBlocks;

import org.bukkit.plugin.java.JavaPlugin;

import me.ryanhamshire.GriefPrevention.GriefPrevention;

public final class TransferClaimBlocks extends JavaPlugin {

    @Override
    public void onEnable() {
        // Plugin startup logic
        UpdateChecker.run(this, "transferclaimblocks");
        getCommand("transferclaimblocks").setExecutor(new CommandTransferclaimblocks());

    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }
}
