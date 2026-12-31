package com.habesha.menu;

import com.habesha.pricing.PricedItem;
import java.sql.Array;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class MenuRepository {
    private static final String ITEMS = """
            SELECT i.id, i.category_id, c.name AS category_name, i.name, i.description, i.story, i.image_url,
                   COALESCE(bi.price_minor, i.price_minor) AS price_minor,
                   COALESCE(bi.available, true) AS available,
                   i.fasting, i.spice_level, i.allergens
            FROM branch b
            JOIN menu_item i ON i.restaurant_id = b.restaurant_id
            JOIN menu_category c ON c.id = i.category_id
            LEFT JOIN branch_menu_item bi ON bi.branch_id = b.id AND bi.item_id = i.id
            WHERE b.id = :branchId AND i.active
            ORDER BY c.sort_order, c.name, i.sort_order, i.name
            """;
    private static final String OPTIONS = """
            SELECT g.item_id, g.id AS group_id, g.name AS group_name, g.min_select, g.max_select,
                   o.id AS option_id, o.name AS option_name, o.price_delta_minor, o.available
            FROM branch b
            JOIN menu_item i ON i.restaurant_id = b.restaurant_id
            JOIN option_group g ON g.item_id = i.id
            LEFT JOIN menu_option o ON o.group_id = g.id
            WHERE b.id = :branchId AND i.active
            ORDER BY g.sort_order, g.name, g.id, o.sort_order, o.name
            """;

    private final JdbcClient jdbc;

    MenuRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public List<MenuItem> findByBranch(UUID branchId) {
        Map<UUID, Map<UUID, PricedItem.Group>> groups = new LinkedHashMap<>();
        jdbc.sql(OPTIONS).param("branchId", branchId).query((ResultSet rs, int row) -> addOption(groups, rs)).list();
        return jdbc.sql(ITEMS).param("branchId", branchId)
                .query((ResultSet rs, int row) -> mapItem(groups, rs)).list();
    }

    private static UUID addOption(Map<UUID, Map<UUID, PricedItem.Group>> groups, ResultSet rs) throws SQLException {
        UUID groupId = rs.getObject("group_id", UUID.class);
        Map<UUID, PricedItem.Group> itemGroups =
                groups.computeIfAbsent(rs.getObject("item_id", UUID.class), id -> new LinkedHashMap<>());
        PricedItem.Group group = itemGroups.get(groupId);
        if (group == null) {
            group = new PricedItem.Group(groupId, rs.getString("group_name"), rs.getInt("min_select"),
                    rs.getInt("max_select"), new ArrayList<>());
            itemGroups.put(groupId, group);
        }
        UUID optionId = rs.getObject("option_id", UUID.class);
        if (optionId != null) {
            group.options().add(new PricedItem.Option(optionId, rs.getString("option_name"),
                    rs.getLong("price_delta_minor"), rs.getBoolean("available")));
        }
        return groupId;
    }

    private static MenuItem mapItem(Map<UUID, Map<UUID, PricedItem.Group>> groups, ResultSet rs) throws SQLException {
        UUID id = rs.getObject("id", UUID.class);
        Array allergens = rs.getArray("allergens");
        return new MenuItem(id, rs.getObject("category_id", UUID.class), rs.getString("category_name"),
                rs.getString("name"), rs.getString("description"), rs.getString("story"), rs.getString("image_url"),
                rs.getLong("price_minor"), rs.getBoolean("available"), rs.getBoolean("fasting"),
                rs.getInt("spice_level"), allergens == null ? null : List.of((String[]) allergens.getArray()),
                List.copyOf(groups.getOrDefault(id, Map.of()).values()));
    }
}
