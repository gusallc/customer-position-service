package com.gustavo.chiclla.customerposition.service;

import com.gustavo.chiclla.customerposition.api.model.TiuxDetail;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * Generates random TIUX entries per person.
 *
 * TIUX name structure:
 *   TIUX-{productCode}-{12-digit card number}           → normal exposure
 *   TIUX-{productCode}-{12-digit card number}-MORA      → delinquent exposure
 *
 * Java 21 features used:
 *  · Switch expression for product code selection (exhaustive, returns value)
 *  · Stream.flatMap + functional pipeline (no mutable list building)
 *  · var for local type inference
 *  · Record for internal CardEntry value object
 */
@Slf4j
@Component
public class TiuxGeneratorService {

    private record CardEntry(String productCode, String cardNumber, boolean hasMora) {}

    private static final String[] PRODUCT_CODES = {"CCTBD", "CCTBD", "CCTMR", "CCLNC"};

    private static final double MOUNT_MIN = 100.0;
    private static final double MOUNT_MAX = 1_500_000.0;
    private static final double MORA_MIN  = 50.0;
    private static final double MORA_MAX  = 15_000.0;

    /**
     * Generates 1–3 TIUX entries for a person.
     * Uses functional pipeline: generate cards → flatMap to TiuxDetail stream → collect.
     *
     * @param personId    for logging purposes
     * @param daysPastDue if > 0, each card also gets a -MORA entry
     */
    public List<TiuxDetail> generate(String personId, int daysPastDue) {
        var rnd = ThreadLocalRandom.current();
        var cardCount = rnd.nextInt(1, 4);
        var isDelinquent = daysPastDue > 0;

        log.debug("Generating {} TIUX cards for personId={} delinquent={}", cardCount, personId, isDelinquent);

        return IntStream.range(0, cardCount)
                .mapToObj(i -> new CardEntry(
                        randomProductCode(rnd),
                        generateCardNumber(rnd),
                        isDelinquent))
                .flatMap(card -> toTiuxDetails(card, rnd))
                .toList();
    }

    // ── Private helpers ───────────────────────────────────────

    /**
     * Java 21: switch expression — selects product code by index, exhaustive and returns value.
     */
    private String randomProductCode(ThreadLocalRandom rnd) {
        var idx = rnd.nextInt(PRODUCT_CODES.length);
        return switch (idx) {
            case 0, 1 -> "CCTBD";
            case 2    -> "CCTMR";
            case 3    -> "CCLNC";
            default   -> "CCTBD";
        };
    }

    /**
     * Converts a CardEntry into a stream of 1 or 2 TiuxDetail.
     * Functional: no mutation, returns Stream for flatMap composition.
     */
    private Stream<TiuxDetail> toTiuxDetails(CardEntry card, ThreadLocalRandom rnd) {
        var baseName = "TIUX-%s-%s".formatted(card.productCode(), card.cardNumber());

        var normal = TiuxDetail.builder()
                .name(baseName)
                .mount(randomAmount(rnd, MOUNT_MIN, MOUNT_MAX))
                .build();

        if (card.hasMora()) {
            var mora = TiuxDetail.builder()
                    .name(baseName + "-MORA")
                    .mount(randomAmount(rnd, MORA_MIN, MORA_MAX))
                    .build();
            return Stream.of(normal, mora);
        }

        return Stream.of(normal);
    }

    /**
     * 12-digit card number: composed of three 4-digit groups.
     * Uses text block-style formatting via String.format for clarity.
     */
    private String generateCardNumber(ThreadLocalRandom rnd) {
        return "%04d%04d%04d".formatted(
                rnd.nextLong(1000L, 9999L),
                rnd.nextLong(1000L, 9999L),
                rnd.nextLong(1000L, 9999L));
    }

    /** BigDecimal with exactly 3 decimal places, HALF_UP rounding. */
    private Double randomAmount(ThreadLocalRandom rnd, double min, double max) {
        return BigDecimal.valueOf(min + rnd.nextDouble() * (max - min))
                .setScale(3, RoundingMode.HALF_UP)
                .doubleValue();
    }
}
