package com.siagabencana.report.repository;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class InformantRepository {

    private final NamedParameterJdbcTemplate jdbc;

    public InformantRepository(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<Long> findIdByPhone(String phoneNumber) {
        String sql = "SELECT id FROM informants WHERE phone_number = :phone";
        try {
            Long id = jdbc.queryForObject(sql, new MapSqlParameterSource("phone", phoneNumber), Long.class);
            return Optional.ofNullable(id);
        } catch (EmptyResultDataAccessException ex) {
            return Optional.empty();
        }
    }

    public long insert(String name, String phoneNumber) {
        String sql = """
                INSERT INTO informants (name, phone_number)
                VALUES (:name, :phone)
                """;
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("name", name)
                .addValue("phone", phoneNumber);
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.update(sql, params, keyHolder, new String[]{"id"});
        Number key = keyHolder.getKey();
        return key != null ? key.longValue() : 0L;
    }
}
