package org.dpdns.sazenice.fakeDeathBan.other;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.event.Listener;
import org.dpdns.sazenice.fakeDeathBan.FakeDeathBan;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class UpdateChecker implements Listener {

    // Modrinth API link, version pattern
    private static final String MODRINTH_API = "https://api.modrinth.com/v2/project/fakedeathban/version";
    private static final Pattern VERSION_PATTERN = Pattern.compile("\"version_number\"\\s*:\\s*\"([^\"]+)\"");
    // If update available; Update message
    public static boolean UPDATE_AVAILABLE = false;
    public static Component UPDATE_MESSAGE = Component.empty();

    // Plugin instance
    private final FakeDeathBan plugin;
    public UpdateChecker(FakeDeathBan plugin) {
        this.plugin = plugin;
    }

    // Check function called from main class, or join event handler
    public void check() {
        // Try to create a HTTP client
        try (HttpClient client = HttpClient.newHttpClient()) {
            // Request builder
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(MODRINTH_API)) // URI (modrinth.com/foo/bar)
                    // Header (UserAgent)
                    .header("User-Agent", "FakeDeathBan/" + plugin.getPluginMeta().getVersion())
                    .build();

            // Send the built request
            client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                    .thenAccept(response -> {
                        // Return if the http request is not returned with code 200
                        if (response.statusCode() != 200) { FakeDeathBan.sendDebug("Non-HTTP response code 200 returned"); return; }
                        // Get the response body and find the version with pattern
                        String body = response.body();
                        Matcher matcher = VERSION_PATTERN.matcher(body);
                        // If the finder finds a version
                        if (matcher.find()) {
                            // Assign the match to latestVersion
                            String latestVersion = matcher.group(1);
                            // Assign current plugin version to currentVersion
                            String currentVersion = plugin.getPluginMeta().getVersion();
                            // If current and latest versions aren't the same
                            if (!latestVersion.equals(currentVersion)) {
                                // Set update_available to true and set plugin update message
                                UPDATE_AVAILABLE = true;
                                // Build the localized update message (color codes come from the language file)
                                UPDATE_MESSAGE = Messages.getMessage("plugin.update-available", latestVersion, currentVersion)
                                        .appendNewline()
                                        .append(FakeDeathBan.prefix)
                                        .append(Messages.getMessage("plugin.update-download"));

                                // Schedule plugin update message
                                Bukkit.getScheduler().runTaskLater(plugin, () ->
                                        FakeDeathBan.sendMessage(UPDATE_MESSAGE), 20L);
                            }
                        }
                    })
                    .exceptionally(t -> null);
        }
    }
}
