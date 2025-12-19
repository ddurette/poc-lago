package org.example;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Instant;
import java.util.Locale;
import java.util.Random;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicLong;
import java.util.logging.Logger;

public class EventFreeRunnable implements Runnable {
    private HttpClient client;
    private int i;
    private static final String EVENTS_URL = "https://api.danieldurette.com/api/v1/events/batch";
    CountDownLatch latch;
    private static final Logger logger = Logger.getAnonymousLogger();
    long startMillis = Instant.parse("2025-12-17T00:00:00Z").toEpochMilli();
    long endMillisExclusive = Instant.parse("2025-12-17T13:00:00Z").toEpochMilli(); // exclusive
    AtomicLong globalCounter;

    public EventFreeRunnable(HttpClient client, AtomicLong globalCounter, int count, CountDownLatch latch) {
        this.client = client;
        this.i = count;
        this.latch = latch;
        this.globalCounter = globalCounter;
    }

    @Override
    public void run() {
        try {
            final String json = buildBatchJson(100, globalCounter, startMillis, endMillisExclusive);

            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(EVENTS_URL))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer e1b091cd-88d0-467b-ba40-1c54f9a7f763") // add if required
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());
            //logger.info("Response: " + resp.body());
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            latch.countDown();
        }
    }

    private static String buildBatchJson(int size, AtomicLong globalCounter, long startMillis, long endMillisExclusive) {
        StringBuilder sb = new StringBuilder();
        sb.append("{\"events\":[");

        for (int i = 0; i < size; i++) {
            long id = globalCounter.getAndIncrement();
            String transactionId = "transaction_easyfree3333-E" + id + "-" + i;
            Random random = new Random();
            ;

            //String externalSubscriptionId = "frais_easyfreenow-" + id;
            String externalSubscriptionId = "frais_easyfreenow-2";

            long randomMillis = ThreadLocalRandom.current().nextLong(startMillis, endMillisExclusive);
            double timestampSeconds = randomMillis / 1000.0;
            // ensure dot as decimal separator
            String timestampStr = String.format(Locale.US, "%.3f", timestampSeconds);

            sb.append("{")
                    .append("\"transaction_id\":\"").append(escapeJson(transactionId)).append("\",")
                    .append("\"external_subscription_id\":\"").append(escapeJson(externalSubscriptionId)).append("\",")
                    .append("\"code\":\"retraitscb_easyfree\",")
                    .append("\"timestamp\":").append(timestampStr)
                    .append("}");

            if (i < size - 1) sb.append(",");
        }

        sb.append("]}");
        return sb.toString();
    }

    // minimal JSON string escaper for quotes/backslashes/newlines
    private static String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "\\r");
    }
}
