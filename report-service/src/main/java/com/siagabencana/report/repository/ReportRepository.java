package com.siagabencana.report.repository;

import com.siagabencana.report.dto.ReportDetailDto;
import com.siagabencana.report.dto.SeverityStatsDto;
import com.siagabencana.report.model.Report;
import com.siagabencana.report.model.ReportStatus;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class ReportRepository {

    private final NamedParameterJdbcTemplate jdbc;

    private static final RowMapper<ReportDetailDto> REPORT_DETAIL_MAPPER = (rs, rowNum) -> new ReportDetailDto(
            rs.getLong("id"),
            rs.getLong("disaster_type_id"),
            rs.getString("disaster_name"),
            rs.getString("severity"),
            rs.getString("status"),
            rs.getDouble("latitude"),
            rs.getDouble("longitude"),
            rs.getString("address"),
            rs.getString("description"),
            rs.getString("informant_name"),
            rs.getString("informant_phone"),
            rs.getTimestamp("created_at").toLocalDateTime()
    );

    public ReportRepository(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public boolean existsDisasterType(long disasterTypeId) {
        String sql = "SELECT COUNT(1) FROM disaster_types WHERE id = :id";
        Integer count = jdbc.queryForObject(sql, new MapSqlParameterSource("id", disasterTypeId), Integer.class);
        return count != null && count > 0;
    }

    public long insert(Report report) {
        String sql = """
                INSERT INTO disaster_reports (
                    disaster_type_id, informant_id, severity, latitude, longitude, address, description, status
                ) VALUES (
                    :disasterTypeId, :informantId, :severity, :latitude, :longitude, :address, :description, :status
                )
                """;
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("disasterTypeId", report.getDisasterTypeId())
                .addValue("informantId", report.getInformantId())
                .addValue("severity", report.getSeverity().name())
                .addValue("latitude", report.getLatitude())
                .addValue("longitude", report.getLongitude())
                .addValue("address", report.getAddress())
                .addValue("description", report.getDescription())
                .addValue("status", ReportStatus.SUBMITTED.name());

        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.update(sql, params, keyHolder, new String[]{"id"});
        Number key = keyHolder.getKey();
        return key != null ? key.longValue() : 0L;
    }

    public Optional<ReportDetailDto> findDetailById(long reportId) {
        String sql = """
                SELECT r.id, r.disaster_type_id, dt.name AS disaster_name,
                       r.severity, r.status, r.latitude, r.longitude,
                       r.address, r.description,
                       i.name AS informant_name, i.phone_number AS informant_phone,
                       r.created_at
                FROM disaster_reports r
                INNER JOIN disaster_types dt ON dt.id = r.disaster_type_id
                INNER JOIN informants i ON i.id = r.informant_id
                WHERE r.id = :id
                """;
        List<ReportDetailDto> rows = jdbc.query(sql, new MapSqlParameterSource("id", reportId), REPORT_DETAIL_MAPPER);
        return rows.stream().findFirst();
    }

    public List<ReportDetailDto> findReports(String status, String severity, int limit, int offset) {
        String sql = """
                SELECT r.id, r.disaster_type_id, dt.name AS disaster_name,
                       r.severity, r.status, r.latitude, r.longitude,
                       r.address, r.description,
                       i.name AS informant_name, i.phone_number AS informant_phone,
                       r.created_at
                FROM disaster_reports r
                INNER JOIN disaster_types dt ON dt.id = r.disaster_type_id
                INNER JOIN informants i ON i.id = r.informant_id
                WHERE (:status::varchar IS NULL OR r.status = :status)
                  AND (:severity::varchar IS NULL OR r.severity = :severity)
                ORDER BY r.created_at DESC
                LIMIT :limit OFFSET :offset
                """;
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("status", status)
                .addValue("severity", severity)
                .addValue("limit", limit)
                .addValue("offset", offset);
        return jdbc.query(sql, params, REPORT_DETAIL_MAPPER);
    }

    public int updateStatus(long reportId, ReportStatus status) {
        String sql = """
                UPDATE disaster_reports
                SET status = :status,
                    updated_at = CURRENT_TIMESTAMP,
                    resolved_at = CASE WHEN :status = 'RESOLVED' THEN CURRENT_TIMESTAMP ELSE resolved_at END
                WHERE id = :id
                """;
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("id", reportId)
                .addValue("status", status.name());
        return jdbc.update(sql, params);
    }

    public List<SeverityStatsDto> findSeverityStats(long minReports) {
        String sql = """
                WITH report_metrics AS (
                    SELECT severity,
                           status,
                           CASE
                               WHEN resolved_at IS NOT NULL
                               THEN EXTRACT(EPOCH FROM (resolved_at - created_at)) / 60.0
                               ELSE NULL
                           END AS resolution_minutes
                    FROM disaster_reports
                )
                SELECT severity,
                       COUNT(*) AS total_reports,
                       COUNT(*) FILTER (WHERE status <> 'RESOLVED') AS open_reports,
                       COUNT(*) FILTER (WHERE status = 'RESOLVED') AS resolved_reports,
                       COALESCE(ROUND(AVG(resolution_minutes)::numeric, 2), 0) AS avg_resolution_minutes
                FROM report_metrics
                GROUP BY severity
                HAVING COUNT(*) >= :minReports
                ORDER BY total_reports DESC
                """;
        return jdbc.query(sql, new MapSqlParameterSource("minReports", minReports), (rs, rowNum) ->
                new SeverityStatsDto(
                        rs.getString("severity"),
                        rs.getLong("total_reports"),
                        rs.getLong("open_reports"),
                        rs.getLong("resolved_reports"),
                        rs.getDouble("avg_resolution_minutes")
                ));
    }
}
