package com.habesha.pricing;

/** The branch settings that affect whether and at what price it can sell. */
public record BranchTerms(String currency, boolean orderingPaused, boolean deliveryEnabled,
                          long deliveryFeeMinor, long deliveryMinimumMinor) {}
