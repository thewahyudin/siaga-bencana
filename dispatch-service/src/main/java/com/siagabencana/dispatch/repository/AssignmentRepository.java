package com.siagabencana.dispatch.repository;

import com.siagabencana.dispatch.dto.AssignmentResponse;
import com.siagabencana.dispatch.model.AssignmentStatus;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

@Repository
public class AssignmentRepository {

    private final NamedParameterJdbcTemplate jdbc;

    private static final RowMapper<AssignmentResponse> ASSIGNMENT_MAPPER = (rs, rowNum) -> {
        Timestamp completedTs = rs.getTimestamp("completed_at");
        Integer rating = rs.getObject("rating") != null ? rs.getInt("rating") : null;
        return new AssignmentResponse(
                rs.getLong("id"),
                rs.getLong("team_id"),
                rs.getString("team_name"),
                rs.getLong("report_id"),
                rs.getString("status"),
                rating,
                rs.getString("rating_comment"),
                rs.getTimestamp("assigned_at").toLocalDateTime(),
                completedTs != null ? completedTs.toLocalDateTime() : null
        );
    };

    public AssignmentRepository(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public long insert(long teamId, long reportId) {
        String sql = """
                INSERT INTO team_assignments (team_id, report_id, status)
                VALUES (:teamId, :reportId, :status)
                """;
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("teamId", teamId)
                .addValue("reportId", reportId)
                .addValue("status", AssignmentStatus.ASSIGNED.name());
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.update(sql, params, keyHolder, new String[]{"id"});
        Number key = keyHolder.getKey();
        return key != null ? key.longValue() : 0L;
    }

    public Optional<AssignmentResponse> findById(long assignmentId) {
        String sql = """
                SELECT ta.id, ta.team_id, t.team_name, ta.report_id, ta.status,
                       ta.rating, ta.rating_comment, ta.assigned_at, ta.completed_at
                FROM team_assignments ta
                INNER JOIN teams t ON t.id = ta.team_id
                WHERE ta.id = :id
                """;
        List<AssignmentResponse> rows = jdbc.query(sql, new MapSqlParameterSource("id", assignmentId), ASSIGNMENT_MAPPER);
        return rows.stream().findFirst();
    }

    public List<AssignmentResponse> findAll(String status) {
        String sql = """
                SELECT ta.id, ta.team_id, t.team_name, ta.report_id, ta.status,
                       ta.rating, ta.rating_comment, ta.assigned_at, ta.completed_at
                FROM team_assignments ta
                INNER JOIN teams t ON t.id = ta.team_id
                WHERE (:status::varchar IS NULL OR ta.status = :status)
                ORDER BY ta.assigned_at DESC
                """;
        return jdbc.query(sql, new MapSqlParameterSource("status", status), ASSIGNMENT_MAPPER);
    }

    public int updateStatus(long assignmentId, AssignmentStatus status) {
        String sql = """
                UPDATE team_assignments
                SET status = :status,
                    completed_at = CASE WHEN :status = 'RESOLVED' THEN CURRENT_TIMESTAMP ELSE completed_at END
                WHERE id = :id
                """;
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("id", assignmentId)
                .addValue("status", status.name());
        return jdbc.update(sql, params);
    }

    public int updateRating(long assignmentId, int rating, String comment) {
        String sql = """
                UPDATE team_assignments
                SET rating = :rating, rating_comment = :comment
                WHERE id = :id AND status = 'RESOLVED'
                """;
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("id", assignmentId)
                .addValue("rating", rating)
                .addValue("comment", comment);
        return jdbc.update(sql, params);
    }
}
