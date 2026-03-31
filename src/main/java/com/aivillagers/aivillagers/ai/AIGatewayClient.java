package com.aivillagers.aivillagers.ai;

import com.aivillagers.aivillagers.util.LoggerHelper;

import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/**
 * HTTP client that forwards prompts to the external AI backend and returns
 * parsed {@link AIResponse} objects.
 *
 * <p>The gateway URL is read from the system property
 * {@code aivillagers.gateway.url} (default: {@value #DEFAULT_URL}).
 * A POST request is sent with the prompt as plain text; the response is
 * expected to be a JSON string matching the {@link AIResponseParser} schema.</p>
 *
 * <p>This class is designed to be called from a background thread only –
 * never from the main server tick thread.</p>
 */
public class AIGatewayClient {

    private static final String DEFAULT_URL =
            "http://localhost:5000/api/npc/decide";

    private static final int CONNECT_TIMEOUT_MS = 3_000;
    private static final int READ_TIMEOUT_MS    = 8_000;

    private final String gatewayUrl;

    public AIGatewayClient() {
        this(System.getProperty("aivillagers.gateway.url", DEFAULT_URL));
    }

    public AIGatewayClient(String gatewayUrl) {
        this.gatewayUrl = gatewayUrl;
    }

    /**
     * Sends {@code prompt} to the AI gateway and returns the parsed
     * response, or {@code null} if the call fails or the response cannot
     * be parsed.
     *
     * @param prompt the plain-text prompt assembled by {@link PromptBuilder}
     * @return a valid {@link AIResponse} or {@code null}
     */
    public AIResponse sendPrompt(String prompt) {
        try {
            URL url = URI.create(gatewayUrl).toURL();
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "text/plain; charset=UTF-8");
            conn.setRequestProperty("Accept", "application/json");
            conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
            conn.setReadTimeout(READ_TIMEOUT_MS);
            conn.setDoOutput(true);

            byte[] body = prompt.getBytes(StandardCharsets.UTF_8);
            conn.setRequestProperty("Content-Length", String.valueOf(body.length));

            try (OutputStream os = conn.getOutputStream()) {
                os.write(body);
            }

            int status = conn.getResponseCode();
            if (status != 200) {
                LoggerHelper.warn("AI gateway returned HTTP " + status);
                return null;
            }

            String responseBody = new String(
                    conn.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            return AIResponseParser.parse(responseBody);

        } catch (IOException e) {
            LoggerHelper.warn("AI gateway unreachable: " + e.getMessage());
            return null;
        }
    }

    public String getGatewayUrl() {
        return gatewayUrl;
    }
}
