package org.example;

import com.github.javafaker.Faker;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Instant;
import java.util.concurrent.CountDownLatch;
import java.util.logging.Logger;

public class EasyFreeCustomerRunnable implements Runnable {
    private HttpClient client;
    private int i;
    String url;
    CountDownLatch latch;
    private static final Logger logger =  Logger.getAnonymousLogger();

    public EasyFreeCustomerRunnable(HttpClient client, String url, int count, CountDownLatch latch ) {
        this.client = client;
        this.i = count;
        this.url = url;
        this.latch = latch;
    }

    @Override
    public void run() {
        try {
            String lagoId = "lago-free-" + i;
            createCustomer(client, lagoId, i);
            // subscription_at as ISO UTC timestamp (Instant.toString() -> 2025-12-01T12:34:56.123Z)
            String subscriptionAt = Instant.now().toString();
            //createSubscription(client, lagoId, "easyfree-" + i, subscriptionAt, i, "abonnement_easyfree");
            //createSubscription(client, lagoId, "frais_easyfree-" + i, subscriptionAt, i, "frais_retraitcb_easyfree");
            createSubscription(client, lagoId, "frais_easyfreenow-" + i, subscriptionAt, i, "frais_retraitcb_easyfree_now");
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            latch.countDown();
        }
    }

    private void createCustomer(HttpClient client, String externalId, int index) throws Exception {
        Faker faker = new Faker();

        String json = "{"
                + "\"customer\":{"
                + "\"external_id\":\"" + escape(externalId) + "\","
                + "\"name\":\"" + escape(faker.name().fullName()) + "\","
                + "\"firstname\":\"" + escape(faker.name().firstName()) + "\","
                + "\"lastname\":\"" + escape(faker.name().lastName()) + "\","
                + "\"external_id\":\"" + escape(externalId) + "\""
                + "}"
                + "}";

        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(url + "customers"))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer e1b091cd-88d0-467b-ba40-1c54f9a7f763") // add if required
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());
        //logger.info("Customer " + index + "-> " + resp.statusCode());
    }

    private void createSubscription(HttpClient client, String externalCustomerId, String externalId, String subscriptionAt, int index, String planCode) throws Exception {
        String json = "{"
                + "\"subscription\":{"
                + "\"billing_entity_code\":\"onepoint\","
                + "\"external_customer_id\":\"" + escape(externalCustomerId) + "\","
                + "\"plan_code\":\"" + escape(planCode) + "\","
                + "\"external_id\":\"" + escape(externalId) + "\","
                + "\"billing_time\":\"anniversary\","
                + "\"subscription_at\":\"" + escape(subscriptionAt) + "\""
                + "}"
                + "}";

        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(url + "subscriptions"))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer e1b091cd-88d0-467b-ba40-1c54f9a7f763") // add if required
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());

        //logger.info("Subscription " + index + "-> " + resp.statusCode());
    }

    private String escape(String s) {
        return s == null ? "" : s.replace("\"", "\\\"");
    }
}
