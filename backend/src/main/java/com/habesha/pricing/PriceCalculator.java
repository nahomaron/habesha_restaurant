package com.habesha.pricing;

import com.habesha.pricing.PricingException.Code;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** The only place that turns a basket into money. */
public final class PriceCalculator {
    public static final int MAX_QUANTITY = 50;

    private PriceCalculator() {}

    public static Quote quote(BranchTerms branch, Map<UUID, PricedItem> items,
                              Fulfilment fulfilment, List<BasketLine> basket) {
        if (branch.orderingPaused()) {
            throw new PricingException(Code.ORDERING_PAUSED, null, "This branch is not taking orders right now");
        }
        if (fulfilment == Fulfilment.DELIVERY && !branch.deliveryEnabled()) {
            throw new PricingException(Code.DELIVERY_UNAVAILABLE, null, "This branch is not delivering right now");
        }
        if (basket.isEmpty()) {
            throw new PricingException(Code.EMPTY_BASKET, null, "The basket is empty");
        }

        List<Quote.Line> lines = new ArrayList<>();
        long subtotal = 0;
        for (BasketLine line : basket) {
            Quote.Line priced = price(line, items.get(line.itemId()));
            lines.add(priced);
            subtotal = Math.addExact(subtotal, priced.lineTotalMinor());
        }

        long fee = 0;
        if (fulfilment == Fulfilment.DELIVERY) {
            if (subtotal < branch.deliveryMinimumMinor()) {
                throw new PricingException(Code.BELOW_DELIVERY_MINIMUM, null,
                        "The basket is below the minimum for delivery");
            }
            fee = branch.deliveryFeeMinor();
        }
        return new Quote(branch.currency(), List.copyOf(lines), subtotal, fee, Math.addExact(subtotal, fee));
    }

    private static Quote.Line price(BasketLine line, PricedItem item) {
        if (item == null) {
            throw new PricingException(Code.ITEM_NOT_FOUND, line.itemId(), "This item is not on the menu");
        }
        if (!item.available()) {
            throw new PricingException(Code.ITEM_UNAVAILABLE, item.id(), item.name() + " is sold out");
        }
        if (line.quantity() < 1 || line.quantity() > MAX_QUANTITY) {
            throw new PricingException(Code.INVALID_QUANTITY, item.id(),
                    "Quantity must be between 1 and " + MAX_QUANTITY);
        }

        Set<UUID> remaining = new HashSet<>(line.optionIds());
        if (remaining.size() != line.optionIds().size()) {
            throw new PricingException(Code.INVALID_OPTION_SELECTION, item.id(), "An option was chosen twice");
        }

        long unit = item.priceMinor();
        List<String> chosen = new ArrayList<>();
        for (PricedItem.Group group : item.groups()) {
            int selected = 0;
            for (PricedItem.Option option : group.options()) {
                if (!remaining.remove(option.id())) {
                    continue;
                }
                if (!option.available()) {
                    throw new PricingException(Code.OPTION_UNAVAILABLE, option.id(), option.name() + " is sold out");
                }
                selected++;
                unit = Math.addExact(unit, option.priceDeltaMinor());
                chosen.add(option.name());
            }
            if (selected < group.minSelect() || selected > group.maxSelect()) {
                throw new PricingException(Code.INVALID_OPTION_SELECTION, group.id(),
                        group.name() + ": choose between " + group.minSelect() + " and " + group.maxSelect());
            }
        }
        if (!remaining.isEmpty()) {
            throw new PricingException(Code.OPTION_NOT_FOUND, remaining.iterator().next(),
                    "This option does not belong to " + item.name());
        }
        return new Quote.Line(item.id(), item.name(), line.quantity(), List.copyOf(chosen), unit,
                Math.multiplyExact(unit, (long) line.quantity()));
    }
}
