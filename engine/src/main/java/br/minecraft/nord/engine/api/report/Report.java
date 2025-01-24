package br.minecraft.nord.engine.api.report;

import lombok.Getter;
import br.minecraft.nord.engine.Engine;
import br.minecraft.nord.engine.api.report.objects.ReportReason;
import br.minecraft.nord.engine.api.report.objects.ReportStatus;
import br.minecraft.nord.engine.profile.Profile;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

@Getter
public class Report {

    private final UUID id;

    private ReportStatus status;

    private final List<ReportReason> reasons;

    private final long createdAt = System.currentTimeMillis();

    public Report(UUID id) {
        this.id = id;

        this.status = ReportStatus.OPEN;

        this.reasons = new CopyOnWriteArrayList<>();

        Engine.getReportData().save(this);
    }

    protected void save() {
        Engine.getReportData().update(this);
    }

    public String getName() {
        Profile profile = Engine.getProfileData().of(id, false);

        return profile != null ? profile.getNickname() : "Não encontrado";
    }

    /* Status */
    public void setStatus(ReportStatus status) {
        this.status = status;
        save();
    }

    public boolean isStatus(ReportStatus status) {
        return this.status == status;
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
