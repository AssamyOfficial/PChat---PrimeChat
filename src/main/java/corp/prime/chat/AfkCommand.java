package corp.prime.chat;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class AfkCommand implements CommandExecutor {
    private final PrimeChat plugin;
    private final AfkManager afkManager;

    public AfkCommand(PrimeChat plugin, AfkManager afkManager) {
        this.plugin = plugin;
        this.afkManager = afkManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(plugin.getChatFormatRenderer().parseFormat(
                    plugin.getCommandConfig().getString("commands.afk.messages.player-only", "<red>Только игрок может использовать эту команду.</red>")));
            return true;
        }

        if (!plugin.getCommandConfig().getBoolean("commands.afk.enabled", true) && !afkManager.isAfk(player)) {
            player.sendMessage(plugin.getChatFormatRenderer().parseFormat(
                    plugin.getCommandConfig().getString("commands.afk.messages.feature-disabled", "<red>AFK временно отключён на сервере.</red>")));
            return true;
        }

        String permission = afkManager.usesExternalService() ? "pafk.use" : plugin.getCommandConfig().getString("commands.afk.permission", "primechat.afk");
        if (!permission.isEmpty() && !player.hasPermission(permission)) {
            player.sendMessage(plugin.getChatFormatRenderer().parseFormat(
                    plugin.getCommandConfig().getString("commands.afk.messages.no-permission", "<red>У вас нет прав.</red>")));
            return true;
        }

        boolean wasAfk = afkManager.isAfk(player);
        if (!wasAfk) {
            long seconds = afkManager.getCombatSecondsLeft(player);
            boolean combatBypass = afkManager.usesExternalService() && player.hasPermission("pafk.bypass.combat");
            if (seconds > 0L && !combatBypass) {
                String message = plugin.getCommandConfig().getString(
                        "commands.afk.messages.in-combat",
                        "<red>◆</red> <gray>Нельзя уйти в AFK во время боя. Подождите <white>%seconds%</white> сек.</gray>"
                ).replace("%seconds%", String.valueOf(seconds));
                player.sendMessage(plugin.getChatFormatRenderer().parseFormat(message));
                return true;
            }
        }

        boolean enabled = afkManager.toggle(player);
        if (afkManager.usesExternalService()) {
            if (!wasAfk && !enabled) {
                player.sendMessage(plugin.getChatFormatRenderer().parseFormat(
                        plugin.getCommandConfig().getString("commands.afk.messages.feature-disabled", "<red>AFK временно отключён на сервере.</red>")));
            }
            return true; // P-AFK owns successful transition messages and state.
        }
        String path = enabled ? "commands.afk.messages.enabled" : "commands.afk.messages.disabled";
        player.sendMessage(plugin.getChatFormatRenderer().parseFormat(
                plugin.getCommandConfig().getString(path, enabled
                        ? "<gradient:#00E5FF:#7C4DFF>◆</gradient> <gray>Вы отошли от клавиатуры.</gray>"
                        : "<gradient:#00E5FF:#7C4DFF>◆</gradient> <gray>Вы снова активны.</gray>")));
        return true;
    }
}
