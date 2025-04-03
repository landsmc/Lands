package net.server.lands.engine.api.report;

import net.server.lands.engine.api.report.objects.ReportReview;
import lombok.Getter;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.report.objects.ReportReason;
import net.server.lands.engine.profile.Profile;
import net.server.lands.engine.server.Server;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

@Getter
public class Report {

    private final UUID suspect;
    private final int id;

    private ReportReview review;

    private final List<ReportReason> reasons;

    private final long createdAt = System.currentTimeMillis();

    public Report(UUID suspect) {
        this.suspect = suspect;
        this.id = Engine.getReportData().list().size() + 1;

        this.review = ReportReview.builder().build();

        this.reasons = new CopyOnWriteArrayList<>();

        Engine.getReportData().save(this);
    }

    protected void save() {
        Engine.getReportData().update(this);
    }

    public void cancel() {
        Engine.getReportData().remove(suspect);
    }

    public String getName() {
        Profile profile = Engine.getProfileData().of(suspect);

        return profile != null ? profile.getNickname() : "Não encontrado";
    }

    public Server getServer() {
        Profile profile = Engine.getProfileData().of(suspect);

        return profile != null ? profile.getServer() : null;
    }

    /* Review */
    public void setReview(UUID author) {
        this.review = author != null
                ? ReportReview.builder().author(author).startedAt(System.currentTimeMillis()).valid(true).build()
                : ReportReview.builder().build();

        save();
    }

    public boolean hasReview() {
        return review != null && review.isValid();
    }

    /* Reasons */
    public void addReason(ReportReason reason) {
        reasons.add(reason);
        save();
    }

    public void removeReason(ReportReason reason) {
        reasons.remove(reason);
        save();
    }

    public boolean hasReason(ReportReason reason) {
        return reasons.contains(reason);
    }
}
