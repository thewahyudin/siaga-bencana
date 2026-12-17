package com.siagabencana.dispatch.repository;

import com.siagabencana.dispatch.dto.CandidateTeamDto;
import com.siagabencana.dispatch.dto.TeamAnalyticsDto;
import com.siagabencana.dispatch.model.Team;
import com.siagabencana.dispatch.model.TeamAvailability;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class TeamRepository {

    private final NamedParameterJdbcTemplate jdbc;

    public TeamRepository(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<Long> findIdByPhone(String phoneNumber) {
        String sql = "SELECT id FROM teams WHERE phone_number = :phone";
        try {
            Long id = jdbc.queryForObject(sql, new MapSqlParameterSource("phone", phoneNumber), Long.class);
            return Optional.ofNullable(id);
        } catch (EmptyResultDataAccessException ex) {
            return Optional.empty();
        }
    }

    public long insert(Team team) {
        String sql = """
                INSERT INTO teams (team_name, city, address, latitude, longitude, phone_number, availability)
                VALUES (:teamName, :city, :address, :latitude, :longitude, :phoneNumber, :availability)
                """;
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("teamName", team.getTeamName())
                .addValue("city", team.getCity())
                .addValue("address", team.getAddress())
                .addValue("latitude", team.getLatitude())
                .addValue("longitude", team.getLongitude())
                .addValue("phoneNumber", team.getPhoneNumber())
                .addValue("availability", TeamAvailability.AVAILABLE.name());

        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.update(sql, params, keyHolder, new String[]{"id"});
        Number key = keyHolder.getKey();
        return key != null ? key.longValue() : 0L;
    }

    public void addCompetency(long teamId, long disasterTypeId) {
        String sql = """
                INSERT INTO team_competencies (team_id, disaster_type_id)
                VALUES (:teamId, :disasterTypeId)
                ON CONFLICT (team_id, disaster_type_id) DO NOTHING
                """;
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("teamId", teamId)
                .addValue("disasterTypeId", disasterTypeId);
        jdbc.update(sql, params);
    }

    public int updateAvailability(long teamId, TeamAvailability availability) {
        String sql = """
                UPDATE teams
                SET availability = :availability, updated_at = CURRENT_TIMESTAMP
                WHERE id = :teamId
                """;
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("teamId", teamId)
                .addValue("availability", availability.name());
        return jdbc.update(sql, params);
    }

    public List<CandidateTeamDto> findCandidateTeams(double latitude, double longitude, long disasterTypeId) {
        String sql = """
                SELECT t.id AS team_id,
                       t.team_name,
                       t.city,
                       ROUND(CAST(
                           6371 * 2 * ASIN(LEAST(1.0, SQRT(
                               POWER(SIN(((t.latitude - :lat) * pi() / 180) / 2), 2)
                               + COS(:lat * pi() / 180) * COS(t.latitude * pi() / 180)
                               * POWER(SIN(((t.longitude - :lon) * pi() / 180) / 2), 2)
                           ))) AS numeric), 3) AS distance_km,
                       COALESCE(ROUND(AVG(ta.rating)::numeric, 2), 0) AS avg_rating,
                       COUNT(ta.id) FILTER (WHERE ta.status = 'RESOLVED') AS completed_count
                FROM teams t
                INNER JOIN team_competencies tc ON tc.team_id = t.id
                LEFT JOIN team_assignments ta ON ta.team_id = t.id
                WHERE t.availability = 'AVAILABLE'
                  AND tc.disaster_type_id = :disasterTypeId
                GROUP BY t.id, t.team_name, t.city, t.latitude, t.longitude
                ORDER BY distance_km ASC
                """;
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("lat", latitude)
                .addValue("lon", longitude)
                .addValue("disasterTypeId", disasterTypeId);

        return jdbc.query(sql, params, (rs, rowNum) -> new CandidateTeamDto(
                rs.getLong("team_id"),
                rs.getString("team_name"),
                rs.getString("city"),
                rs.getDouble("distance_km"),
                rs.getDouble("avg_rating"),
                rs.getLong("completed_count")
        ));
    }

    public List<TeamAnalyticsDto> findTeamAnalytics() {
        String sql = """
                SELECT t.id AS team_id,
                       t.team_name,
                       t.city,
                       t.availability,
                       COUNT(ta.id) AS total_assignments,
                       COUNT(ta.id) FILTER (WHERE ta.status = 'RESOLVED') AS resolved_assignments,
                       COALESCE(ROUND(AVG(ta.rating)::numeric, 2), 0) AS average_rating,
                       RANK() OVER (
                           ORDER BY COUNT(ta.id) FILTER (WHERE ta.status = 'RESOLVED') DESC,
                                    COALESCE(AVG(ta.rating), 0) DESC
                       ) AS performance_rank
                FROM teams t
                LEFT JOIN team_assignments ta ON ta.team_id = t.id
                GROUP BY t.id, t.team_name, t.city, t.availability
                ORDER BY performance_rank ASC, t.id ASC
                """;
        return jdbc.query(sql, (rs, rowNum) -> new TeamAnalyticsDto(
                rs.getLong("team_id"),
                rs.getString("team_name"),
                rs.getString("city"),
                rs.getString("availability"),
                rs.getLong("total_assignments"),
                rs.getLong("resolved_assignments"),
                rs.getDouble("average_rating"),
                rs.getInt("performance_rank")
        ));
    }
}
