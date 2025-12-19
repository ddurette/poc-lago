package org.example;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
import com.github.javafaker.Faker;

import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.security.cert.X509Certificate;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.util.Calendar;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.logging.Logger;

public class MainEasyMax {

    private static final Logger logger =  Logger.getAnonymousLogger();
    private static final String URL = "https://api.danieldurette.com/api/v1/";

    static void main(String[] args) throws Exception {
        logger.info("Starting EasyMaxCustomerRunnable");



        int count = 1; // default X
        int customersToCreate = 20000;
        CountDownLatch latch = new CountDownLatch(customersToCreate);

        if (args.length > 0) count = Integer.parseInt(args[0]);SSLContext sslContext = SSLContext.getInstance("TLS");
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


        ExecutorService executorService = Executors.newFixedThreadPool(16);

        for (int j = 0; j < customersToCreate; j++) {
            executorService.submit(new EasyMaxCustomerRunnable(client, URL, count, latch));
            count++;
        }

        try {
            latch.await();
        } catch (InterruptedException e) {
        }

        executorService.shutdown();
        logger.info("Ending EasyMaxCustomerRunnable");
    }
}
