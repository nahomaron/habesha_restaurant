package com.habesha.pricing;

import java.util.List;
import java.util.UUID;

/** What the customer asked for. It deliberately has no price. */
public record BasketLine(UUID itemId, int quantity, List<UUID> optionIds) {}
