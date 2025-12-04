package org.rofu.blockwhitelist;

import java.io.File;
import java.util.List;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

public class ConfigManager {
    private final JavaPlugin plugin;
    private FileConfiguration config;
    private FileConfiguration messages;
    private File messagesFile;

    public ConfigManager(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void loadConfig() {
        this.plugin.saveDefaultConfig();
        this.config = this.plugin.getConfig();
        this.messagesFile = new File(this.plugin.getDataFolder(), "messages.yml");
        if (!this.messagesFile.exists()) {
            this.plugin.saveResource("messages.yml", false);
        }

        this.messages = YamlConfiguration.loadConfiguration(this.messagesFile);
    }

    public void saveConfig() {
        this.plugin.saveConfig();
    }

    public void reloadConfig() {
        this.plugin.reloadConfig();
        this.config = this.plugin.getConfig();
        this.messages = YamlConfiguration.loadConfiguration(this.messagesFile);
    }

    public boolean isWhitelistEnabled() {
        return this.config.getBoolean("whitelist.enable", false);
    }

    public void setWhitelistEnabled(boolean enabled) {
        this.config.set("whitelist.enable", enabled);
        this.saveConfig();
    }

    public boolean isWhitelisted(String playerName) {
        List<String> players = this.config.getStringList("whitelist.players");
        return players.contains(playerName);
    }

    public void addPlayer(String playerName) {
        List<String> players = this.config.getStringList("whitelist.players");
        if (!players.contains(playerName)) {
            players.add(playerName);
            this.config.set("whitelist.players", players);
            this.saveConfig();
        }

    }

    public void removePlayer(String playerName) {
        List<String> players = this.config.getStringList("whitelist.players");
        players.remove(playerName);
        this.config.set("whitelist.players", players);
        this.saveConfig();
    }

    public List<String> getWhitelistedPlayers() {
        return this.config.getStringList("whitelist.players");
    }

    public String getMessage(String path) {
        String message = this.messages.getString(path);
        return message == null ? "&cСообщение не найдено: " + path : ChatColor.translateAlternateColorCodes('&', message);
    }

    public void sendMessage(CommandSender sender, String messagePath) {
        sender.sendMessage(this.getMessage("messages." + messagePath));
    }

    public void sendMessage(CommandSender sender, String messagePath, String placeholder, String replacement) {
        String message = this.getMessage("messages." + messagePath);
        message = message.replace(placeholder, replacement);
        sender.sendMessage(message);
    }

    public void sendMessage(CommandSender sender, String messagePath, String placeholder1, String replacement1, String placeholder2, String replacement2) {
        String message = this.getMessage("messages." + messagePath);
        message = message.replace(placeholder1, replacement1).replace(placeholder2, replacement2);
        sender.sendMessage(message);
    }
}
