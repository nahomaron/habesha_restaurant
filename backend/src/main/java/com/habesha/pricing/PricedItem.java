package com.habesha.pricing;

import java.util.List;
import java.util.UUID;

/** A menu item as one branch sells it, with that branch's price and availability applied. */
public record PricedItem(UUID id, String name, long priceMinor, boolean available, List<Group> groups) {
    public record Group(UUID id, String name, int minSelect, int maxSelect, List<Option> options) {}
    public record Option(UUID id, String name, long priceDeltaMinor, boolean available) {}
}
