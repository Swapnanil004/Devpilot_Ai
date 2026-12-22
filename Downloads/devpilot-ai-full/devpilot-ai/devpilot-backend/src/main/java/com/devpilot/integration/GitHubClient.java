package com.devpilot.integration;

import com.devpilot.analysis.ZipSources;
import com.devpilot.common.error.ApiException;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.regex.Pattern;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

/** Public repositories only; no token is sent. The strict pattern prevents requests to other hosts. */
@Component
public class GitHubClient {
    private static final Pattern URL = Pattern.compile(
            "https://github\\.com/([A-Za-z0-9-]+)/([A-Za-z0-9_][A-Za-z0-9_.-]*?)(?:\\.git)?/?");
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10))
            .followRedirects(HttpClient.Redirect.NORMAL).build();

    public ZipSources.Result download(String repositoryUrl, String branch) {
        var match = URL.matcher(repositoryUrl);
        if (!match.matches()) throw new ApiException(HttpStatus.BAD_REQUEST, "Use https://github.com/owner/repo");
        String ref = URLEncoder.encode(branch, StandardCharsets.UTF_8).replace("+", "%20").replace("%2F", "/");
        HttpRequest request = HttpRequest.newBuilder(URI.create("https://api.github.com/repos/" + match.group(1)
                        + "/" + match.group(2) + "/zipball/" + ref))
                .header("User-Agent", "devpilot").timeout(Duration.ofSeconds(60)).build();
        try {
            HttpResponse<InputStream> response = http.send(request, HttpResponse.BodyHandlers.ofInputStream());
            try (InputStream body = response.body()) {
                if (response.statusCode() != 200) {
                    throw new ApiException(HttpStatus.BAD_GATEWAY, "GitHub returned " + response.statusCode()
                            + " (check the URL and branch, that it is public, and the rate limit)");
                }
                return ZipSources.read(body);
            }
        } catch (IOException e) {
            throw new ApiException(HttpStatus.BAD_GATEWAY, "Download failed: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "Download interrupted");
        }
    }
}
