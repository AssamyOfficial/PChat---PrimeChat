package corp.prime.chat;

import corp.prime.lib.PrimeScheduler;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public final class PrimeChat extends JavaPlugin {
    private ChatChannelManager chatChannelManager;
    private ChatChannelRouter chatChannelRouter;
    private ChatFormatRenderer chatFormatRenderer;
    private ChatChannelFormatter chatChannelFormatter;
    private ChatChannelMessageSender chatChannelMessageSender;
    private CommandConfig commandConfig;
    private SpyManager spyManager;
    private AfkManager afkManager;
    private ChatManager chatManager;
    private PrimeScheduler primeScheduler;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        primeScheduler = new PrimeScheduler(this);
        chatChannelManager = new ChatChannelManager(this);
        chatChannelRouter = new ChatChannelRouter(this);
        chatFormatRenderer = new ChatFormatRenderer(this);
        chatChannelFormatter = new ChatChannelFormatter(this);
        chatChannelMessageSender = new ChatChannelMessageSender(this);
        commandConfig = new CommandConfig(this);
        spyManager = new SpyManager(this);
        afkManager = new AfkManager(this);
        chatManager = new ChatManager(this);

        getServer().getPluginManager().registerEvents(new ChatListener(this), this);
        getServer().getPluginManager().registerEvents(new ChatChannelCommandListener(this), this);
        getServer().getPluginManager().registerEvents(new ChatChannelTabCompleter(this), this);
        getServer().getPluginManager().registerEvents(spyManager, this);
        getServer().getPluginManager().registerEvents(new CommandControlManager(this), this);

        if (!afkManager.usesExternalService()) {
            getServer().getPluginManager().registerEvents(afkManager, this);
            getLogger().info("Локальная AFK-система PrimeChat активирована.");
        } else {
            getLogger().info("Обнаружен P-AFK: локальные AFK-обработчики отключены, используется единое AFK-состояние.");
        }

        getCommand("primechat").setExecutor(new PrimeChatCommand(this));
        getCommand("primechat").setTabCompleter(new PrimeChatTabCompleter());

        PrivateMessageCommand privateMessageCommand = new PrivateMessageCommand(this);
        getCommand("msg").setExecutor(privateMessageCommand);
        getCommand("msg").setTabCompleter(new PrivateMessageTabCompleter());
        getCommand("r").setExecutor(privateMessageCommand);

        getCommand("socialspy").setExecutor(new SpyCommand(this, spyManager, true));
        getCommand("commandspy").setExecutor(new SpyCommand(this, spyManager, false));
        getCommand("clearchat").setExecutor(new ClearChatCommand(this));

        if (afkManager.usesExternalService()) {
            getCommand("afk").setExecutor((sender, command, label, args) -> {
                Bukkit.dispatchCommand(sender, "afk");
                return true;
            });
        } else {
            getCommand("afk").setExecutor(new AfkCommand(this, afkManager));
        }
        getCommand("chat").setExecutor(new ChatCommand(this));

        if (Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI")) {
            getLogger().info("PlaceholderAPI найден. Интеграция активирована.");
        } else {
            getLogger().info("PlaceholderAPI не найден. Работаем в автономном режиме.");
        }

        getLogger().info("PrimeChat " + getDescription().getVersion() + " успешно запущен!");
    }

    @Override
    public void onDisable() {
        getLogger().info("PrimeChat выключен.");
    }

    public void reloadPrimeChat() {
        reloadConfig();
        chatChannelManager.loadChannels();
        commandConfig.reload();
        chatFormatRenderer.reloadSettings();
    }

    public ChatChannelManager getChatChannelManager() { return chatChannelManager; }
    public ChatChannelRouter getChatChannelRouter() { return chatChannelRouter; }
    public ChatFormatRenderer getChatFormatRenderer() { return chatFormatRenderer; }
    public ChatChannelFormatter getChatChannelFormatter() { return chatChannelFormatter; }
    public ChatChannelMessageSender getChatChannelMessageSender() { return chatChannelMessageSender; }
    public CommandConfig getCommandConfig() { return commandConfig; }
    public SpyManager getSpyManager() { return spyManager; }
    public AfkManager getAfkManager() { return afkManager; }
    public ChatManager getChatManager() { return chatManager; }
    public PrimeScheduler getPrimeScheduler() { return primeScheduler; }
}
