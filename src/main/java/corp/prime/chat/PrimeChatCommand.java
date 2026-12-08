package corp.prime.chat;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class PrimeChatCommand implements CommandExecutor {
    private final PrimeChat plugin;

    public PrimeChatCommand(PrimeChat plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0 || args[0].equalsIgnoreCase("help")) {
            sendHelp(sender);
            return true;
        }

        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("primechat.admin")) {
                sender.sendMessage("§cУ вас нет прав на выполнение этой команды.");
                return true;
            }
            plugin.reloadPrimeChat();
            sender.sendMessage("§aPrimeChat: конфигурация, каналы и команды перезагружены!");
            return true;
        }

        if (args.length == 1 && args[0].equalsIgnoreCase("version")) {
            sender.sendMessage("§b§lPrimeChat");
            sender.sendMessage("§7Версия: §f" + plugin.getDescription().getVersion());
            sender.sendMessage("§7Разработчик: §fPrimeDev");
            return true;
        }

        sendHelp(sender);
        return true;
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage("§b§lPrimeChat §8— §7помощь");
        sender.sendMessage("§fОсновные команды:");
        sender.sendMessage("§b/primechat help §8(§b/pchat help§8, §b/pc help§8) §7— показать эту справку");
        sender.sendMessage("§b/primechat version §8(§b/pchat version§8, §b/pc version§8) §7— версия плагина");
        sender.sendMessage("§b/primechat reload §8(§b/pchat reload§8, §b/pc reload§8) §7— перезагрузить настройки");

        sender.sendMessage("§fЧат и каналы:");
        sender.sendMessage("§b/ac <сообщение> §8(§b/adminchat§8) §7— отправить сообщение в админ-чат");
        sender.sendMessage("§b/dc <сообщение> §8(§b/donatechat§8) §7— отправить сообщение в Donate-чат");
        sender.sendMessage("§b/chat <on|off> §8(§b/ch§8) §7— включить или выключить общий чат");
        sender.sendMessage("§7Каналы с mode: command и их aliases задаются в config.yml.");

        sender.sendMessage("§fЛичные сообщения:");
        sender.sendMessage("§b/msg <игрок> <сообщение> §8(§b/m§8, §b/message§8) §7— отправить личное сообщение");
        sender.sendMessage("§b/r <сообщение> §8(§b/reply§8) §7— ответить последнему собеседнику");

        sender.sendMessage("§fИнструменты и модерация:");
        sender.sendMessage("§b/afk §7— включить или выключить статус AFK");
        sender.sendMessage("§b/socialspy §8(§b/ss§8) §7— включить или выключить просмотр личных сообщений");
        sender.sendMessage("§b/commandspy §8(§b/cs§8) §7— включить или выключить просмотр команд игроков");
        sender.sendMessage("§b/clearchat §8(§b/cc§8) §7— очистить чат");

        sender.sendMessage("§fДополнительно:");
        sender.sendMessage("§7Цвета и форматирование: MiniMessage/HEX при наличии permission.");
        sender.sendMessage("§7Упоминания: @ник; каналы, whitelist/blacklist и задержки настраиваются в конфигурации.");
        sender.sendMessage("§8Некоторые команды доступны только при наличии соответствующего permission.");
    }
}
