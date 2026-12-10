package corp.prime.chat;

import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class PrimeChatCommand implements CommandExecutor {
    private final PrimeChat plugin;
    private final MiniMessage mini = MiniMessage.miniMessage();

    public PrimeChatCommand(PrimeChat plugin) { this.plugin = plugin; }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0 || args[0].equalsIgnoreCase("help")) {
            sendHelp(sender);
            return true;
        }
        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("primechat.admin")) {
                sender.sendMessage(plugin.getChatFormatRenderer().parseFormat("<red>◆</red> <gray>У вас нет прав на перезагрузку.</gray>"));
                return true;
            }
            plugin.reloadPrimeChat();
            sender.sendMessage(plugin.getChatFormatRenderer().parseFormat("<#75DFFF>◆ PrimeChat</#75DFFF> <gray>конфигурация, каналы и команды перезагружены.</gray>"));
            return true;
        }
        if (args.length == 1 && args[0].equalsIgnoreCase("version")) {
            String title = plugin.getConfig().getString("branding.title", "<#75DFFF><bold>PrimeChat</bold></#75DFFF>");
            sender.sendMessage(mini.deserialize(title));
            sender.sendMessage(mini.deserialize("<gray>Версия: <white>" + plugin.getDescription().getVersion() + "</white></gray>"));
            sender.sendMessage(mini.deserialize("<gray>Разработчик: <white>PrimeDev</white></gray>"));
            sender.sendMessage(mini.deserialize("<dark_gray>Поддержка и контакты PrimeDev</dark_gray>"));
            sender.sendMessage(mini.deserialize("<gray>VK: <click:open_url:'https://vk.ru/pro100_3abei'><#75DFFF><underlined>vk.ru/pro100_3abei</underlined></#75DFFF></click></gray>"));
            sender.sendMessage(mini.deserialize("<gray>Telegram: <click:open_url:'https://t.me/pro100_3abei'><#75DFFF><underlined>t.me/pro100_3abei</underlined></#75DFFF></click></gray>"));
            sender.sendMessage(mini.deserialize("<gray>Discord: <click:open_url:'https://discord.gg/hy5MCU4pa'><#75DFFF><underlined>PrimeDev</underlined></#75DFFF></click> <dark_gray>|</dark_gray> <white>assamy_</white></gray>"));
            return true;
        }
        sendHelp(sender);
        return true;
    }

    private void sendHelp(CommandSender sender) {
        String title = plugin.getConfig().getString("branding.title", "<#75DFFF><bold>PrimeChat</bold></#75DFFF>");
        String category = plugin.getConfig().getString("branding.category-color", "<aqua>");
        String commandColor = plugin.getConfig().getString("branding.command-color", "<#75DFFF>");
        String description = plugin.getConfig().getString("branding.description-color", "<gray>");
        String separator = plugin.getConfig().getString("branding.separator-color", "<dark_gray>");
        sender.sendMessage(mini.deserialize(title + " " + separator + "—" + closingTag(separator) + " <white>ПОМОЩЬ</white>"));
        helpLine(sender, category, commandColor, description, "ОСНОВНЫЕ КОМАНДЫ", null);
        helpLine(sender, category, commandColor, description, "/primechat help", "показать эту справку");
        helpLine(sender, category, commandColor, description, "/primechat version", "версия плагина");
        helpLine(sender, category, commandColor, description, "/primechat reload", "перезагрузить настройки");
        sender.sendMessage(mini.deserialize(""));
        helpLine(sender, category, commandColor, description, "ЧАТ И КАНАЛЫ", null);
        helpLine(sender, category, commandColor, description, "/ac <сообщение>", "отправить сообщение в админ-чат");
        helpLine(sender, category, commandColor, description, "/dc <сообщение>", "отправить сообщение в Donate-чат");
        helpLine(sender, category, commandColor, description, "/chat <on|off>", "включить или выключить общий чат");
        sender.sendMessage(mini.deserialize(description + "Каналы с mode: command и их aliases задаются в config.yml." + closingTag(description)));
        sender.sendMessage(mini.deserialize(""));
        helpLine(sender, category, commandColor, description, "ЛИЧНЫЕ СООБЩЕНИЯ", null);
        helpLine(sender, category, commandColor, description, "/msg <игрок> <сообщение>", "отправить личное сообщение");
        helpLine(sender, category, commandColor, description, "/r <сообщение>", "ответить последнему собеседнику");
        sender.sendMessage(mini.deserialize(""));
        helpLine(sender, category, commandColor, description, "ИНСТРУМЕНТЫ И МОДЕРАЦИЯ", null);
        helpLine(sender, category, commandColor, description, "/afk", "включить или выключить статус AFK");
        helpLine(sender, category, commandColor, description, "/socialspy", "просмотр личных сообщений");
        helpLine(sender, category, commandColor, description, "/commandspy", "просмотр команд игроков");
        helpLine(sender, category, commandColor, description, "/clearchat", "очистить чат");
        sender.sendMessage(mini.deserialize(""));
        sender.sendMessage(mini.deserialize(description + "Цвета, упоминания, каналы и ограничения настраиваются в конфигурации." + closingTag(description)));
    }

    private String closingTag(String openingTag) {
        String tag = openingTag.replace("<", "").replace(">", "").trim();
        return "</" + tag + ">";
    }

    private void helpLine(CommandSender sender, String category, String commandColor, String description, String command, String text) {
        if (text == null) {
            sender.sendMessage(mini.deserialize(category + "<bold>" + command + "</bold>" + closingTag(category)));
            return;
        }
        sender.sendMessage(mini.deserialize(commandColor + command + closingTag(commandColor) + " <dark_gray>—</dark_gray> " + description + text + closingTag(description)));
    }
}
