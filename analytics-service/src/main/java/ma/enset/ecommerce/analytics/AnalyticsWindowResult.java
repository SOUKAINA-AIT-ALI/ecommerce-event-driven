package ma.enset.ecommerce.analytics;

import java.math.BigDecimal;

public record AnalyticsWindowResult(
        long orderCount,
        BigDecimal totalAmount,
        long windowStartEpochMs,
        long windowEndEpochMs
) {
}
