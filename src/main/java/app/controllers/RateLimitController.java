package app.controllers;

import app.exceptions.ApiException;
import app.utils.RequestUtil;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import io.javalin.http.Context;
import io.javalin.http.HandlerType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

//Denne klasse har til formål at begrænse antallet af requests per minut, skal undgå DoS/DDoS
public class RateLimitController {

    Logger logger = LoggerFactory.getLogger(RateLimitController.class);
    //Max antal kald pr. minut pr. IP. En side i frontenden kan sende flere kald på én gang
    private static final int REQUESTS_PER_MINUTE = 60;

    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();

    //Hjælpemetode: Her oprettes en ny Bucket for en klient, der genopfylder hvert minut. Max 20 tokens
    private Bucket createNewBucket() {

        Refill refill = Refill.intervally(REQUESTS_PER_MINUTE, Duration.ofMinutes(1));
        Bandwidth limit = Bandwidth.classic(REQUESTS_PER_MINUTE, refill);
        return Bucket.builder()
                .addLimit(limit)
                .build();
    }

    //Denne metode bruges i Javalins before-filter
    public void handleRateLimit(Context ctx) {

        //Preflight-requests er browserens egne spørgsmål om CORS. De skal ikke tælle med
        if (ctx.method() == HandlerType.OPTIONS) {
            return;
        }

        String clientIp = RequestUtil.getClientIp(ctx);
        // Hent eksisterende bucket for denne IP, eller opret en ny hvis den ikke findes endnu
        Bucket bucket = buckets.computeIfAbsent(clientIp, ip -> createNewBucket());

        if (!bucket.tryConsume(1)) {

            logger.warn("Rate limit overskredet for IP: {} på route: {}", clientIp, ctx.path());
            throw new ApiException(429, "For mange kald. Du må højst lave " + REQUESTS_PER_MINUTE + " kald pr. minut.");
        }
    }
}
