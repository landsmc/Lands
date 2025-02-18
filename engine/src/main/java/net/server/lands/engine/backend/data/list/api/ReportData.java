package net.server.lands.engine.backend.data.list.api;

import lombok.RequiredArgsConstructor;
import net.server.lands.engine.api.report.Report;
import net.server.lands.engine.backend.database.type.redis.RedisDatabase;

import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
public class ReportData {

    private final RedisDatabase redis;

    private final String REDIS_REPORT_KEY = "report:";

    public void save(Report report) {
        redis.save(REDIS_REPORT_KEY + report.getSuspect(), report, 60 * 30);
    }

    public void remove(UUID id) {
        redis.delete(REDIS_REPORT_KEY + id);
    }

    public void update(Report report) {
        redis.update(REDIS_REPORT_KEY + report.getSuspect(), report);
    }

    public Report of(UUID id) {
        return redis.load(REDIS_REPORT_KEY + id, Report.class);
    }

    public boolean has(UUID id) {
        return of(id) != null;
    }

    public void clear() {
        redis.removeAll(REDIS_REPORT_KEY);
    }

    public List<Report> list() {
        return redis.loadAll(REDIS_REPORT_KEY, Report.class);
    }
}
