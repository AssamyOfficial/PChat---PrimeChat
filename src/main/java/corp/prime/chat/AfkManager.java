package corp.prime.chat;

import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.RegisteredServiceProvider;

import java.lang.reflect.Method;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class AfkManager implements Listener {
    private final PrimeChat plugin;
    private final Set<UUID> afk = ConcurrentHashMap.newKeySet();
    private final ConcurrentHashMap<UUID, Long> combatUntil = new ConcurrentHashMap<>();

    public AfkManager(PrimeChat plugin) {
        this.plugin = plugin;
    }

    /**
     * Resolve the shared PrimeAPI contract first. The API is optional, so it is
     * loaded reflectively and never becomes a hard class-loading dependency.
     */
    private Object primeApiService() {
        Plugin apiPlugin = Bukkit.getPluginManager().getPlugin("PrimeAPI");
        if (apiPlugin == null || !apiPlugin.isEnabled()) return null;

        try {
            ClassLoader loader = apiPlugin.getClass().getClassLoader();
            Class<?> contract = Class.forName("corp.prime.api.afk.AfkService", true, loader);
            for (RegisteredServiceProvider<?> registration :
                    Bukkit.getServicesManager().getRegistrations(contract)) {
                Object provider = registration.getProvider();
                if (hasAfkContract(provider)) return provider;
            }
        } catch (ClassNotFoundException | LinkageError exception) {
            plugin.getLogger().warning("PrimeAPI обнаружен, но AFK-контракт недоступен: "
                    + exception.getClass().getSimpleName() + ": " + exception.getMessage()
                    + ". Проверяем legacy API P-AFK.");
        }
        return null;
    }

    /**
     * Backward-compatible fallback for P-AFK versions/providers that expose
     * only the historical service registration.
     */
    private Object legacyPAfkService() {
        Plugin owner = Bukkit.getPluginManager().getPlugin("P-AFK");
        if (owner == null || !owner.isEnabled()) return null;

        for (RegisteredServiceProvider<?> registration : Bukkit.getServicesManager().getRegistrations(owner)) {
            Object provider = registration.getProvider();
            if (hasAfkContract(provider)) return provider;
        }
        return null;
    }

    private boolean hasAfkContract(Object provider) {
        try {
            provider.getClass().getMethod("isAfk", Player.class);
            provider.getClass().getMethod("setAfk", Player.class, boolean.class);
            provider.getClass().getMethod("getCombatSecondsLeft", Player.class);
            return true;
        } catch (NoSuchMethodException exception) {
            return false;
        }
    }

    private Object externalService() {
        Object service = primeApiService();
        return service != null ? service : legacyPAfkService();
    }
    public boolean usesExternalService() {
        return externalService() != null;
    }

    private Object invokeExternal(String methodName, Class<?>[] parameterTypes, Object... args) {
        Object service = externalService();
        if (service == null) return null;
        try {
            Method method = service.getClass().getMethod(methodName, parameterTypes);
            method.setAccessible(true);
            return method.invoke(service, args);
        } catch (ReflectiveOperationException exception) {
            plugin.getLogger().warning("Не удалось обратиться к внешнему AFK-сервису (" + methodName + "): " + exception.getClass().getSimpleName() + ": " + exception.getMessage());
            return null;
        }
    }

    public boolean toggle(Player player) {
        if (usesExternalService()) {
            boolean next = !isAfk(player);
            Object result = invokeExternal("setAfk", new Class<?>[]{Player.class, boolean.class}, player, next);
            return Boolean.TRUE.equals(result) ? next : isAfk(player);
        }
        if (afk.remove(player.getUniqueId())) return false;
        afk.add(player.getUniqueId());
        return true;
    }

    public boolean isAfk(Player player) {
        if (usesExternalService()) {
            Object result = invokeExternal("isAfk", new Class<?>[]{Player.class}, player);
            if (result instanceof Boolean value) return value;
        }
        return afk.contains(player.getUniqueId());
    }

    public boolean isInCombat(Player player) {
        return getCombatSecondsLeft(player) > 0L;
    }

    public long getCombatSecondsLeft(Player player) {
        if (usesExternalService()) {
            Object result = invokeExternal("getCombatSecondsLeft", new Class<?>[]{Player.class}, player);
            if (result instanceof Number number) return number.longValue();
        }
        Long until = combatUntil.get(player.getUniqueId());
        if (until == null) return 0L;
        if (until <= System.currentTimeMillis()) {
            combatUntil.remove(player.getUniqueId(), until);
            return 0L;
        }
        return Math.max(1L, (until - System.currentTimeMillis() + 999L) / 1000L);
    }

    private boolean godModeEnabled() {
        return plugin.getCommandConfig().getBoolean("commands.afk.god-mode.enabled", false);
    }

    private long combatTagMillis() {
        long seconds = Math.max(0L, plugin.getCommandConfig().getLong("commands.afk.combat-tag-seconds", 10L));
        return seconds * 1000L;
    }

    private void tagCombat(Player player) {
        long duration = combatTagMillis();
        if (duration > 0L) combatUntil.put(player.getUniqueId(), System.currentTimeMillis() + duration);
    }

    private Player getPlayerDamager(Entity damager) {
        if (damager instanceof Player player) return player;
        if (damager instanceof Projectile projectile && projectile.getShooter() instanceof Player player) return player;
        return null;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onAfkDamage(EntityDamageEvent event) {
        if (event.getEntity() instanceof Player player && isAfk(player) && godModeEnabled()) event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onCombatDamage(EntityDamageByEntityEvent event) {
        Player attacker = getPlayerDamager(event.getDamager());
        if (attacker == null || !(event.getEntity() instanceof Player victim)) return;
        tagCombat(attacker);
        tagCombat(victim);
    }

    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        if (event.getTo() != null && !event.getFrom().toVector().equals(event.getTo().toVector())) becomeActive(event.getPlayer());
    }

    @EventHandler
    public void onChat(AsyncPlayerChatEvent event) {
        becomeActive(event.getPlayer());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        remove(event.getPlayer());
    }

    private void becomeActive(Player player) {
        if (!afk.remove(player.getUniqueId())) return;
        String message = plugin.getCommandConfig().getString("commands.afk.messages.disabled",
                "<green>◆</green> <gray>Вы снова активны.</gray>");
        plugin.getPrimeScheduler().run(player, () -> player.sendMessage(plugin.getChatFormatRenderer().parseFormat(message)));
    }

    public void remove(Player player) {
        afk.remove(player.getUniqueId());
        combatUntil.remove(player.getUniqueId());
    }

    public String getStatus(Player player) {
        if (!isAfk(player)) return "";
        return plugin.getCommandConfig().getString("commands.afk.status-suffix", " <gray>[AFK]</gray>");
    }
}
