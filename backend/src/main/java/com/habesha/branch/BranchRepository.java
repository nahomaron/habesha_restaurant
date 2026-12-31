package com.habesha.branch;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class BranchRepository {
    private static final String SELECT = """
            SELECT b.*, r.currency
            FROM branch b JOIN restaurant r ON r.id = b.restaurant_id
            WHERE b.active
            """;

    private final JdbcClient jdbc;

    BranchRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public List<Branch> findAll() {
        return jdbc.sql(SELECT + " ORDER BY b.name").query(BranchRepository::map).list();
    }

    public Optional<Branch> find(UUID id) {
        return jdbc.sql(SELECT + " AND b.id = :id").param("id", id).query(BranchRepository::map).optional();
    }

    private static Branch map(ResultSet rs, int row) throws SQLException {
        return new Branch(rs.getObject("id", UUID.class), rs.getString("name"), rs.getString("address"),
                rs.getString("phone"), rs.getDouble("latitude"), rs.getDouble("longitude"),
                rs.getString("time_zone"), rs.getString("currency"), rs.getBoolean("ordering_paused"),
                rs.getBoolean("delivery_enabled"), rs.getLong("delivery_fee_minor"),
                rs.getLong("delivery_minimum_minor"));
    }
}
