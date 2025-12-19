package org.example;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.

import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.security.cert.X509Certificate;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.logging.Logger;

public class MainEventFree {

    private static final Logger logger = Logger.getAnonymousLogger();

    private static final int BATCH_SIZE = 100;

    static void main(String[] args) throws Exception {
        logger.info("Starting MainEventFree");
        int batches = 1;//4000;
        int threads = 8;   // thread pool size
        CountDownLatch latch = new CountDownLatch(batches);
        AtomicLong globalCounter = new AtomicLong(1);

        ExecutorService executorService = Executors.newFixedThreadPool(threads);
        SSLContext sslContext = SSLContext.getInstance("TLS");
        sslContext.init(null, new TrustManager[]{
                new X509TrustManager() {
                    public void checkClientTrusted(X509Certificate[] xcs, String string) {

                    }

                    public void checkServerTrusted(X509Certificate[] xcs, String string) {

                    }

                    public X509Certificate[] getAcceptedIssuers() {
                        return new X509Certificate[0];
                    }
                }
        }, new java.security.SecureRandom());

        HttpClient client = HttpClient.newBuilder().sslContext(sslContext).build();
        int count = 1;

        for (int j = 0; j < batches; j++) {
            executorService.submit(new EventFreeRunnable(client, globalCounter, count, latch));
            count++;
        }

        try {
            latch.await();
        } catch (InterruptedException e) {
        }

        executorService.shutdown();

        System.out.println("All batches sent.");
        logger.info("Ending MainEventFree");
    }
}