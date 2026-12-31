package com.habesha.pricing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.habesha.pricing.PricingException.Code;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class PriceCalculatorTest {
    static final UUID DORO = new UUID(0, 1), SHIRO = new UUID(0, 2), SOLD_OUT = new UUID(0, 3);
    static final UUID MILD = new UUID(1, 1), HOT = new UUID(1, 2), INJERA = new UUID(1, 3), CHEESE = new UUID(1, 4);
    static final BranchTerms OPEN = new BranchTerms("ZAR", false, true, 3500, 15000);
    static final Map<UUID, PricedItem> MENU = Map.of(
            DORO, new PricedItem(DORO, "Doro Wat", 16000, true, List.of(
                    new PricedItem.Group(new UUID(2, 1), "Spice", 1, 1, List.of(
                            new PricedItem.Option(MILD, "Mild", 0, true), new PricedItem.Option(HOT, "Hot", 0, true))),
                    new PricedItem.Group(new UUID(2, 2), "Extras", 0, 2, List.of(
                            new PricedItem.Option(INJERA, "Extra injera", 1500, true),
                            new PricedItem.Option(CHEESE, "Ayib", 2500, false))))),
            SHIRO, new PricedItem(SHIRO, "Shiro", 9500, true, List.of()),
            SOLD_OUT, new PricedItem(SOLD_OUT, "Kitfo", 18000, false, List.of()));

    static BasketLine line(UUID item, int quantity, UUID... options) {
        return new BasketLine(item, quantity, List.of(options));
    }

    static Quote quote(BranchTerms branch, Fulfilment fulfilment, BasketLine... basket) {
        return PriceCalculator.quote(branch, MENU, fulfilment, List.of(basket));
    }

    static void rejects(Code code, BranchTerms branch, Fulfilment fulfilment, BasketLine... basket) {
        assertEquals(code, assertThrows(PricingException.class, () -> quote(branch, fulfilment, basket)).code());
    }

    @Test
    void addsOptionsAndMultipliesByQuantity() {
        Quote q = quote(OPEN, Fulfilment.PICKUP, line(DORO, 2, HOT, INJERA), line(SHIRO, 1));
        assertEquals(17500, q.lines().get(0).unitPriceMinor());
        assertEquals(35000, q.lines().get(0).lineTotalMinor());
        assertEquals(44500, q.subtotalMinor());
        assertEquals(0, q.deliveryFeeMinor());
        assertEquals(44500, q.totalMinor());
        assertEquals("ZAR", q.currency());
    }

    @Test
    void chargesTheDeliveryFeeOnlyForDelivery() {
        assertEquals(19500, quote(OPEN, Fulfilment.DELIVERY, line(DORO, 1, MILD)).totalMinor());
        assertEquals(16000, quote(OPEN, Fulfilment.TABLE, line(DORO, 1, MILD)).totalMinor());
    }

    @Test
    void deliveryMinimumIgnoresTheFeeAndAllowsTheExactAmount() {
        rejects(Code.BELOW_DELIVERY_MINIMUM, OPEN, Fulfilment.DELIVERY, line(SHIRO, 1));
        BranchTerms exact = new BranchTerms("ZAR", false, true, 3500, 9500);
        assertEquals(13000, quote(exact, Fulfilment.DELIVERY, line(SHIRO, 1)).totalMinor());
    }

    @Test
    void respectsThePauseSwitches() {
        rejects(Code.ORDERING_PAUSED, new BranchTerms("ZAR", true, true, 0, 0), Fulfilment.PICKUP, line(SHIRO, 1));
        BranchTerms noDelivery = new BranchTerms("ZAR", false, false, 0, 0);
        rejects(Code.DELIVERY_UNAVAILABLE, noDelivery, Fulfilment.DELIVERY, line(SHIRO, 1));
        assertEquals(9500, quote(noDelivery, Fulfilment.PICKUP, line(SHIRO, 1)).totalMinor());
    }

    @Test
    void rejectsBadItemsAndQuantities() {
        rejects(Code.EMPTY_BASKET, OPEN, Fulfilment.PICKUP);
        rejects(Code.ITEM_NOT_FOUND, OPEN, Fulfilment.PICKUP, line(new UUID(9, 9), 1));
        rejects(Code.ITEM_UNAVAILABLE, OPEN, Fulfilment.PICKUP, line(SOLD_OUT, 1));
        rejects(Code.INVALID_QUANTITY, OPEN, Fulfilment.PICKUP, line(SHIRO, 0));
        rejects(Code.INVALID_QUANTITY, OPEN, Fulfilment.PICKUP, line(SHIRO, -1));
        rejects(Code.INVALID_QUANTITY, OPEN, Fulfilment.PICKUP, line(SHIRO, 51));
    }

    @Test
    void rejectsBadOptionChoices() {
        rejects(Code.INVALID_OPTION_SELECTION, OPEN, Fulfilment.PICKUP, line(DORO, 1));
        rejects(Code.INVALID_OPTION_SELECTION, OPEN, Fulfilment.PICKUP, line(DORO, 1, MILD, HOT));
        rejects(Code.INVALID_OPTION_SELECTION, OPEN, Fulfilment.PICKUP, line(DORO, 1, MILD, INJERA, INJERA));
        rejects(Code.OPTION_UNAVAILABLE, OPEN, Fulfilment.PICKUP, line(DORO, 1, MILD, CHEESE));
        rejects(Code.OPTION_NOT_FOUND, OPEN, Fulfilment.PICKUP, line(SHIRO, 1, INJERA));
    }
}
