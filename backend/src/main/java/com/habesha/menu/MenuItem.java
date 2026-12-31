package com.habesha.menu;

import com.habesha.pricing.PricedItem;
import java.util.List;
import java.util.UUID;

/** A menu item as one branch sells it. Null allergens means they have not been confirmed. */
public record MenuItem(UUID id, UUID categoryId, String categoryName, String name, String description, String story,
                       String imageUrl, long priceMinor, boolean available, boolean fasting, int spiceLevel,
                       List<String> allergens, List<PricedItem.Group> optionGroups) {
    public PricedItem priced() {
        return new PricedItem(id, name, priceMinor, available, optionGroups);
    }
}
