package com.habesha.branch;

import com.habesha.pricing.BranchTerms;
import java.util.UUID;

public record Branch(UUID id, String name, String address, String phone, double latitude, double longitude,
                     String timeZone, String currency, boolean orderingPaused, boolean deliveryEnabled,
                     long deliveryFeeMinor, long deliveryMinimumMinor) {
    public BranchTerms terms() {
        return new BranchTerms(currency, orderingPaused, deliveryEnabled, deliveryFeeMinor, deliveryMinimumMinor);
    }
}
