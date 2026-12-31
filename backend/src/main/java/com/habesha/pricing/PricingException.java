package com.habesha.pricing;

import java.util.UUID;

/** The basket cannot be sold as requested. The code is part of the API contract. */
public class PricingException extends RuntimeException {
    public enum Code {
        ORDERING_PAUSED, DELIVERY_UNAVAILABLE, BELOW_DELIVERY_MINIMUM, EMPTY_BASKET, INVALID_QUANTITY,
        ITEM_NOT_FOUND, ITEM_UNAVAILABLE, OPTION_NOT_FOUND, OPTION_UNAVAILABLE, INVALID_OPTION_SELECTION
    }

    private final Code code;
    private final UUID subjectId;

    public PricingException(Code code, UUID subjectId, String message) {
        super(message);
        this.code = code;
        this.subjectId = subjectId;
    }

    public Code code() { return code; }

    /** The item, option or option group at fault, or null when it is the whole basket. */
    public UUID subjectId() { return subjectId; }
}
