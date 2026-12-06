package quiz;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class GeminiConfig {

	private static final String MODEL = "gemini-3.8-flash";

    private static final String API_URL =
            "https://generativelanguage.googleapis.com/v1beta/models/"
            + MODEL + ":generateContent";

    public static String getApiKey() {

        String apiKey = System.getenv("GEMINI_API_KEY");

        if (apiKey != null && !apiKey.trim().isEmpty()) {
            return apiKey.trim();
        }

        Path envPath = Path.of(".env");

        if (!Files.exists(envPath)) {
            return null;
        }

        try (BufferedReader reader = Files.newBufferedReader(envPath)) {

            String line;

            while ((line = reader.readLine()) != null) {

                line = line.trim();

                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }

                if (line.startsWith("GEMINI_API_KEY=")) {

                    String value = line.substring(
                            "GEMINI_API_KEY=".length()
                    ).trim();

                    if (value.length() >= 2
                            && value.startsWith("\"")
                            && value.endsWith("\"")) {
                        value = value.substring(1, value.length() - 1);
                    }

                    if (!value.isEmpty()) {
                        return value;
                    }
                }
            }

        } catch (IOException e) {
            System.err.println(
                    "Unable to read .env file: " + e.getMessage()
            );
        }

        return null;
    }

    public static String getApiUrl() {
        return API_URL;
    }

    public static boolean isConfigured() {
        return getApiKey() != null;
    }
}