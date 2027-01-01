package com.capcutlite.editor;

import android.os.Handler;
import android.os.Looper;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class GeminiAssistant {

    public interface Callback {
        void onSuccess(String reply);
        void onError(String error);
    }

    private static final String BACKEND_URL =
            "http://127.0.0.1:8765/chat";

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    private final Handler mainHandler =
            new Handler(Looper.getMainLooper());

    public void sendMessage(String message, Callback callback) {
        executor.execute(() -> {
            HttpURLConnection connection = null;

            try {
                URL url = new URL(BACKEND_URL);
                connection = (HttpURLConnection) url.openConnection();

                connection.setRequestMethod("POST");
                connection.setConnectTimeout(10000);
                connection.setReadTimeout(30000);
                connection.setDoOutput(true);
                connection.setRequestProperty(
                        "Content-Type", "application/json; charset=UTF-8"
                );

                JSONObject request = new JSONObject();
                request.put("message", message);

                byte[] data = request.toString()
                        .getBytes(StandardCharsets.UTF_8);

                try (OutputStream output = connection.getOutputStream()) {
                    output.write(data);
                }

                int status = connection.getResponseCode();

                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(
                                status >= 200 && status < 300
                                        ? connection.getInputStream()
                                        : connection.getErrorStream(),
                                StandardCharsets.UTF_8
                        )
                );

                StringBuilder response = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                reader.close();

                JSONObject result =
                        new JSONObject(response.toString());

                if (status >= 200 && status < 300) {
                    String reply = result.optString("reply", "");
                    mainHandler.post(() -> callback.onSuccess(reply));
                } else {
                    String error = result.optString(
                            "error", "Server error: " + status
                    );
                    mainHandler.post(() -> callback.onError(error));
                }

            } catch (Exception e) {
                String error = e.getMessage() == null
                        ? "Connection failed"
                        : e.getMessage();

                mainHandler.post(() -> callback.onError(error));

            } finally {
                if (connection != null) {
                    connection.disconnect();
                }
            }
        });
    }

    public void shutdown() {
        executor.shutdown();
    }
}
