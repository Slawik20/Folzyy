package com.folzyy.profilesystem;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class BalanceCommand implements CommandExecutor {

    private final ProfilePlugin plugin;

    public BalanceCommand(ProfilePlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        // Перевірка, чи команду ввів гравець, а не консоль
        if (!(sender instanceof Player player)) {
            sender.sendMessage("§cЦя команда доступна тільки гравцям!");
            return true;
        }

        // Асинхронно отримуємо дані з DatabaseManager
        plugin.getDatabaseManager().getCoinsAsync(player.getUniqueId().toString())
                .thenAccept(coins -> {
                    // Повертаємося в основний потік сервера для безпечного відправлення повідомлення
                    plugin.getServer().getScheduler().runTask(plugin, () ->
                            player.sendMessage("§6[Економіка] §aВаш баланс: §f" + coins + " §aмонет."));
                });

        return true;
    }
}