package br.minecraft.nord.engine.api.report;

import br.minecraft.nord.engine.api.report.objects.ReportReview;
import lombok.Getter;
import br.minecraft.nord.engine.Engine;
import br.minecraft.nord.engine.api.report.objects.ReportReason;
import br.minecraft.nord.engine.profile.Profile;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

@Getter
public class Report {

    private final UUID id;

    private ReportReview review;

    private final List<ReportReason> reasons;

    private final long createdAt = System.currentTimeMillis();

    public Report(UUID id) {
        this.id = id;

        this.review = ReportReview.builder().build();

        this.reasons = new CopyOnWriteArrayList<>();

        Engine.getReportData().save(this);
    }

    protected void save() {
        Engine.getReportData().update(this);
    }

    public void cancel() {
        Engine.getReportData().remove(id);
    }

    public int id() {
        return Engine.getReportData().list().indexOf(this) + 1;
    }

    public String getName() {
        Profile profile = Engine.getProfileData().of(id, false);

        return profile != null ? profile.getNickname() : "Não encontrado";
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
