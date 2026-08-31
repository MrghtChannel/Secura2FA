package org.mrghtchannel.secura2fa.Updater;

import org.json.JSONArray;
import org.json.JSONException;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.function.Consumer;
import java.util.logging.Logger;

public class UpdateChecker {

    private final String projectId;
    private final HttpClient httpClient;
    private final Logger logger;

    public UpdateChecker(String projectId, Logger logger) {
        this.projectId = projectId;
        this.httpClient = HttpClient.newHttpClient();
        this.logger = logger;
    }

    public void getVersion(Consumer<String> consumer) {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(
                        "https://api.modrinth.com/v2/project/"
                                + projectId
                                + "/version"
                ))
                .header("User-Agent", "Secura2FA/1.0")
                .GET()
                .build();

        httpClient.sendAsync(
                request,
                HttpResponse.BodyHandlers.ofString()
        ).thenAccept(response -> {

            if (response.statusCode() != 200) {
                logger.warning("Modrinth API returned HTTP " + response.statusCode());
                return;
            }

            try {
                JSONArray versions = new JSONArray(response.body());
                if (versions.isEmpty()) {
                    logger.warning("Modrinth returned an empty version list.");
                    return;
                }
                
                String version = versions.getJSONObject(0).getString("version_number");
                consumer.accept(version);
            } catch (JSONException e) {
                logger.warning("Could not parse Modrinth response: " + e.getMessage());
            }

        }).exceptionally(error -> {
            logger.warning("Error while checking for updates: " + error.getMessage());
            return null;
        });
    }
}