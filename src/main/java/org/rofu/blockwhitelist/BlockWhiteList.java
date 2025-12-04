package org.rofu.blockwhitelist;

import java.util.List;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerLoginEvent;
import org.bukkit.event.player.PlayerLoginEvent.Result;
import org.bukkit.plugin.java.JavaPlugin;

public class BlockWhiteList extends JavaPlugin implements Listener {
    private ConfigManager configManager;

    public BlockWhiteList() {
    }

    public void onEnable() {
        this.configManager = new ConfigManager(this);
        this.configManager.loadConfig();
        this.getServer().getPluginManager().registerEvents(this, this);
        this.getLogger().info("BlockWhiteList успешно запущен!");
    }

    public void onDisable() {
        this.configManager.saveConfig();
        this.getLogger().info("BlockWhiteList выключен!");
    }

    @EventHandler
    public void onPlayerLogin(PlayerLoginEvent event) {
        if (this.configManager.isWhitelistEnabled()) {
            Player player = event.getPlayer();
            String playerName = player.getName();
            if (!this.configManager.isWhitelisted(playerName)) {
                String kickReason = this.configManager.getMessage("kick-reason").replace("{player}", playerName);
                event.setResult(Result.KICK_WHITELIST);
                event.setKickMessage(ChatColor.translateAlternateColorCodes('&', kickReason));
            }

        }
    }

    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            this.sendUsage(sender);
            return true;
        } else {
            switch (args[0].toLowerCase()) {
                case "on":
                    this.enableWhitelist(sender);
                    break;
                case "off":
                    this.disableWhitelist(sender);
                    break;
                case "add":
                    if (args.length < 2) {
                        this.configManager.sendMessage(sender, "usage", "{usage}", "/bwl add <игрок>");
                        return true;
                    }

                    this.addPlayer(sender, args[1]);
                    break;
                case "remove":
                    if (args.length < 2) {
                        this.configManager.sendMessage(sender, "usage", "{usage}", "/bwl remove <игрок>");
                        return true;
                    }

                    this.removePlayer(sender, args[1]);
                    break;
                case "reload":
                    this.reloadConfig(sender);
                    break;
                case "list":
                    this.listWhitelisted(sender);
                    break;
                case "status":
                    this.showStatus(sender);
                    break;
                default:
                    this.sendUsage(sender);
            }

            return true;
        }
    }

    private void sendUsage(CommandSender sender) {
        if (!sender.hasPermission("blockwl.admin")) {
            this.configManager.sendMessage(sender, "no-permission");
        } else {
            sender.sendMessage(ChatColor.translateAlternateColorCodes('&', "&e=== &6BlockWhiteList &e==="));
            this.configManager.sendMessage(sender, "usage", "{usage}", "/bwl on/off");
            this.configManager.sendMessage(sender, "usage", "{usage}", "/bwl add <игрок>");
            this.configManager.sendMessage(sender, "usage", "{usage}", "/bwl remove <игрок>");
            this.configManager.sendMessage(sender, "usage", "{usage}", "/bwl list/status");
            this.configManager.sendMessage(sender, "usage", "{usage}", "/bwl reload");
        }
    }

    private void enableWhitelist(CommandSender sender) {
        if (!sender.hasPermission("blockwl.admin")) {
            this.configManager.sendMessage(sender, "no-permission");
        } else if (this.configManager.isWhitelistEnabled()) {
            this.configManager.sendMessage(sender, "whitelist-already-enabled");
        } else {
            this.configManager.setWhitelistEnabled(true);
            this.configManager.sendMessage(sender, "whitelist-enabled");
        }
    }

    private void disableWhitelist(CommandSender sender) {
        if (!sender.hasPermission("blockwl.admin")) {
            this.configManager.sendMessage(sender, "no-permission");
        } else if (!this.configManager.isWhitelistEnabled()) {
            this.configManager.sendMessage(sender, "whitelist-already-disabled");
        } else {
            this.configManager.setWhitelistEnabled(false);
            this.configManager.sendMessage(sender, "whitelist-disabled");
        }
    }

    private void addPlayer(CommandSender sender, String playerName) {
        if (!sender.hasPermission("blockwl.admin")) {
            this.configManager.sendMessage(sender, "no-permission");
        } else if (this.configManager.isWhitelisted(playerName)) {
            this.configManager.sendMessage(sender, "player-already-whitelisted", "{player}", playerName);
        } else {
            this.configManager.addPlayer(playerName);
            this.configManager.sendMessage(sender, "player-added", "{player}", playerName);
        }
    }

    private void removePlayer(CommandSender sender, String playerName) {
        if (!sender.hasPermission("blockwl.admin")) {
            this.configManager.sendMessage(sender, "no-permission");
        } else if (!this.configManager.isWhitelisted(playerName)) {
            this.configManager.sendMessage(sender, "player-not-whitelisted", "{player}", playerName);
        } else {
            this.configManager.removePlayer(playerName);
            this.configManager.sendMessage(sender, "player-removed", "{player}", playerName);
        }
    }

    private void reloadConfig(CommandSender sender) {
        if (!sender.hasPermission("blockwl.reload")) {
            this.configManager.sendMessage(sender, "no-permission");
        } else {
            this.configManager.reloadConfig();
            this.configManager.sendMessage(sender, "config-reloaded");
        }
    }

    private void listWhitelisted(CommandSender sender) {
        if (!sender.hasPermission("blockwl.admin")) {
            this.configManager.sendMessage(sender, "no-permission");
        } else {
            List<String> players = this.configManager.getWhitelistedPlayers();
            String playerList = String.join(", ", players);
            this.configManager.sendMessage(sender, "whitelist-players", "{count}", String.valueOf(players.size()), "{players}", playerList);
        }
    }

    private void showStatus(CommandSender sender) {
        if (!sender.hasPermission("blockwl.admin")) {
            this.configManager.sendMessage(sender, "no-permission");
        } else {
            String status = this.configManager.isWhitelistEnabled() ? "&aВключен" : "&cВыключен";
            this.configManager.sendMessage(sender, "whitelist-status", "{status}", status);
        }
    }
}
