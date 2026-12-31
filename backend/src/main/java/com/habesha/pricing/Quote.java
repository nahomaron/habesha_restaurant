package com.habesha.pricing;

import java.util.List;
import java.util.UUID;

public record Quote(String currency, List<Line> lines, long subtotalMinor, long deliveryFeeMinor, long totalMinor) {
    public record Line(UUID itemId, String name, int quantity, List<String> options,
                       long unitPriceMinor, long lineTotalMinor) {}
}
