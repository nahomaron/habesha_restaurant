package com.habesha.web;

import com.habesha.pricing.BasketLine;
import com.habesha.pricing.Fulfilment;
import com.habesha.pricing.PriceCalculator;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.UUID;

public record QuoteRequest(@NotNull Fulfilment fulfilment,
                           @NotEmpty @Size(max = 50) List<@NotNull @Valid Line> lines) {
    public record Line(@NotNull UUID itemId,
                       @Min(1) @Max(PriceCalculator.MAX_QUANTITY) int quantity,
                       @Size(max = 30) List<@NotNull UUID> optionIds) {
        BasketLine toBasketLine() {
            return new BasketLine(itemId, quantity, optionIds == null ? List.of() : optionIds);
        }
    }
}
