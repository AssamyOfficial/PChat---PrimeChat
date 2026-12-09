package corp.prime.chat;

import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class PrimeChatCommand implements CommandExecutor {
    private final PrimeChat plugin;
    private final MiniMessage mini = MiniMessage.miniMessage();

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
        String border = plugin.getConfig().getString("branding.help-border",
                "<dark_gray><strikethrough>                                        </strikethrough>");
        String side = plugin.getConfig().getString("branding.help-side", "<dark_gray>│</dark_gray>");

        sender.sendMessage(mini.deserialize(border));
        sender.sendMessage(mini.deserialize(side + "  " + title + " " + separator + "•" + closingTag(separator) + " <white>ПОМОЩЬ</white>"));
        helpSpacer(sender, side);

        helpLine(sender, side, category, commandColor, description, "ОСНОВНЫЕ КОМАНДЫ", null);
        helpLine(sender, side, category, commandColor, description, "/primechat help", "показать эту справку");
        helpLine(sender, side, category, commandColor, description, "/primechat version", "версия плагина");
        helpLine(sender, side, category, commandColor, description, "/primechat reload", "перезагрузить настройки");
        helpSpacer(sender, side);

        helpLine(sender, side, category, commandColor, description, "ЧАТ И КАНАЛЫ", null);
        helpLine(sender, side, category, commandColor, description, "/ac <сообщение>", "отправить сообщение в админ-чат");
        helpLine(sender, side, category, commandColor, description, "/dc <сообщение>", "отправить сообщение в Donate-чат");
        helpLine(sender, side, category, commandColor, description, "/chat <on|off>", "включить или выключить общий чат");
        sender.sendMessage(mini.deserialize(side + "  " + description + "Каналы с mode: command и их aliases задаются в config.yml." + closingTag(description)));
        helpSpacer(sender, side);

        helpLine(sender, side, category, commandColor, description, "ЛИЧНЫЕ СООБЩЕНИЯ", null);
        helpLine(sender, side, category, commandColor, description, "/msg <игрок> <сообщение>", "отправить личное сообщение");
        helpLine(sender, side, category, commandColor, description, "/r <сообщение>", "ответить последнему собеседнику");
        helpSpacer(sender, side);

        helpLine(sender, side, category, commandColor, description, "ИНСТРУМЕНТЫ И МОДЕРАЦИЯ", null);
        helpLine(sender, side, category, commandColor, description, "/afk", "включить или выключить статус AFK");
        helpLine(sender, side, category, commandColor, description, "/socialspy", "просмотр личных сообщений");
        helpLine(sender, side, category, commandColor, description, "/commandspy", "просмотр команд игроков");
        helpLine(sender, side, category, commandColor, description, "/clearchat", "очистить чат");
        helpSpacer(sender, side);

        sender.sendMessage(mini.deserialize(side + "  " + description + "Цвета, упоминания, каналы и ограничения настраиваются в конфигурации." + closingTag(description)));
        sender.sendMessage(mini.deserialize(border));
    }

    private void helpSpacer(CommandSender sender, String side) {
        sender.sendMessage(mini.deserialize(side));
    }

    private String closingTag(String openingTag) {
        String tag = openingTag.replace("<", "").replace(">", "").trim();
        return "</" + tag + ">";
    }

    private void helpLine(CommandSender sender, String side, String category, String commandColor,
                          String description, String command, String text) {
        if (text == null) {
            sender.sendMessage(mini.deserialize(side + "  " + category + "<bold>" + command + "</bold>" + closingTag(category)));
            return;
        }
        sender.sendMessage(mini.deserialize(side + "  " + commandColor + command + closingTag(commandColor)
                + " <dark_gray>—</dark_gray> " + description + text + closingTag(description)));
    }
}
