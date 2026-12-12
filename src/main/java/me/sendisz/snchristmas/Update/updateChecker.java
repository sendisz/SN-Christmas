package me.sendisz.snchristmas.Update;

import me.sendisz.snchristmas.Files.getValues;
import me.sendisz.snchristmas.Files.langFile;
import me.sendisz.snchristmas.SNChristmas;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

public class updateChecker {
    private static final String VERSION_URL_SETTING = "updater.version-url";
    private static final String SPIGOT_VERSION_URL = "https://api.spigotmc.org/legacy/update.php?resource=121114";
    private static final String OLD_GITHUB_BASE = "https://raw.githubusercontent.com/sendisz/latest-version.txt/";
    private static final Pattern VERSION_FORMAT = Pattern.compile(
            "(?i)v?([0-9]{1,9})\\.([0-9]{1,9})(?:\\.([0-9]{1,9}))?(?:\\+[0-9a-z.-]+)?");
    private static final int MAX_RESPONSE_BYTES = 256;

    private final SNChristmas plugin;
    private final String installedVersion;
    private final Set<UUID> waitingAdmins = new HashSet<>();
    private String versionUrl;
    private String availableVersion;
    private String lastConsoleNotice;
    private long nextCheckAt;
    private boolean checking;
    private int settingsRevision;

    public updateChecker(SNChristmas plugin) {
        this.plugin = plugin;
        this.installedVersion = plugin.getDescription().getVersion();
    }

    public void reload() {
        settingsRevision++;
        waitingAdmins.clear();
        checking = false;
        nextCheckAt = 0;
        availableVersion = null;
        String configuredUrl = plugin.getConfig().getString(VERSION_URL_SETTING, SPIGOT_VERSION_URL);
        versionUrl = resolveVersionUrl(configuredUrl);
        if (isLegacyVersionUrl(configuredUrl.strip())) {
            plugin.getConfig().set(VERSION_URL_SETTING, versionUrl);
            plugin.saveConfig();
        }
        checkForUpdates(null);
    }

    public void checkForUpdates(Player player) {
        if (!plugin.getConfig().getBoolean("updater.enabled", true)) return;
        if (player != null && !canNotify(player)) return;
        if (System.currentTimeMillis() < nextCheckAt) {
            if (player != null && availableVersion != null) notifyPlayer(player);
            return;
        }

        if (player != null) waitingAdmins.add(player.getUniqueId());
        if (checking) return;
        checking = true;
        int revision = settingsRevision;
        String url = versionUrl;
        plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () -> {
            String newerVersion = null;
            String error = null;
            try {
                String latest = fetchLatestVersion(url);
                if (isNewerVersion(latest, installedVersion)) newerVersion = latest;
            } catch (IOException | IllegalArgumentException exception) {
                error = exception.getMessage();
            }

            String result = newerVersion;
            String failure = error;
            if (plugin.isEnabled()) {
                plugin.getServer().getScheduler().runTask(plugin, () -> finishCheck(revision, result, failure));
            }
        });
    }

    private void finishCheck(int revision, String newerVersion, String error) {
        if (revision != settingsRevision) return;
        checking = false;
        int cacheMinutes = Math.max(1, plugin.getConfig().getInt("updater.cache-minutes", 30));
        nextCheckAt = System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(cacheMinutes);
        availableVersion = newerVersion;

        if (error != null) {
            plugin.getLogger().warning("Could not check for updates: " + error);
        } else if (availableVersion != null) {
            if (!availableVersion.equals(lastConsoleNotice)) {
                plugin.getLogger().info(ChatColor.stripColor(availableMessage()));
                String link = downloadMessage();
                if (!link.isBlank()) plugin.getLogger().info(ChatColor.stripColor(link));
                lastConsoleNotice = availableVersion;
            }
            for (UUID id : waitingAdmins) {
                Player player = plugin.getServer().getPlayer(id);
                if (player != null && canNotify(player)) notifyPlayer(player);
            }
        }
        waitingAdmins.clear();
    }

    private boolean canNotify(Player player) {
        return player.hasPermission("sn-christmas.admin")
                && plugin.getConfig().getBoolean("updater.notify-admins-on-join", true);
    }

    private void notifyPlayer(Player player) {
        String prefix = new getValues().getPrefix();
        player.sendMessage(prefix + availableMessage());
        String link = downloadMessage();
        if (!link.isBlank()) player.sendMessage(prefix + link);
    }

    private String availableMessage() {
        return new langFile().getMessage("UPDATE-AVAILABLE")
                .replace("%latest%", availableVersion).replace("%current%", installedVersion);
    }

    private String downloadMessage() {
        String url = plugin.getConfig().getString("updater.resource-url", "");
        return url.isBlank() ? "" : new langFile().getMessage("UPDATE-DOWNLOAD").replace("%url%", url);
    }

    static String resolveVersionUrl(String configuredUrl) {
        String url = configuredUrl.strip();
        return url.isEmpty() || isLegacyVersionUrl(url) ? SPIGOT_VERSION_URL : url;
    }

    private static boolean isLegacyVersionUrl(String url) {
        return url.equals(OLD_GITHUB_BASE + "refs/heads/main/sn-christmas")
                || url.equals(OLD_GITHUB_BASE + "main/sn-christmas");
    }

    static String fetchLatestVersion(String versionUrl) throws IOException {
        URI uri;
        try {
            uri = URI.create(versionUrl);
        } catch (IllegalArgumentException exception) {
            throw new IOException("Invalid updater.version-url.");
        }
        if (uri.getHost() == null || !("https".equalsIgnoreCase(uri.getScheme())
                || "http".equalsIgnoreCase(uri.getScheme()))) {
            throw new IOException("updater.version-url must be an HTTP or HTTPS URL.");
        }

        HttpURLConnection connection = (HttpURLConnection) uri.toURL().openConnection();
        connection.setConnectTimeout(5000);
        connection.setReadTimeout(5000);
        try {
            int status = connection.getResponseCode();
            if (status != HttpURLConnection.HTTP_OK) throw new IOException("Version endpoint returned HTTP " + status + ".");
            try (InputStream stream = connection.getInputStream()) {
                byte[] response = stream.readNBytes(MAX_RESPONSE_BYTES + 1);
                if (response.length > MAX_RESPONSE_BYTES) throw new IOException("Version response is too long.");
                String version = new String(response, StandardCharsets.UTF_8).strip();
                if (version.startsWith("\uFEFF")) version = version.substring(1).strip();
                if (!VERSION_FORMAT.matcher(version).matches()) {
                    throw new IOException("Version endpoint must return a plain version number such as 2.0.1.");
                }
                return version;
            }
        } finally {
            connection.disconnect();
        }
    }

    static boolean isNewerVersion(String latestVersion, String currentVersion) {
        var latest = VERSION_FORMAT.matcher(latestVersion);
        var current = VERSION_FORMAT.matcher(currentVersion);
        if (!latest.matches() || !current.matches()) return false;

        for (int part = 1; part <= 3; part++) {
            int latestPart = latest.group(part) == null ? 0 : Integer.parseInt(latest.group(part));
            int currentPart = current.group(part) == null ? 0 : Integer.parseInt(current.group(part));
            if (latestPart != currentPart) return latestPart > currentPart;
        }
        return false;
    }
}
