package br.minecraft.nord.engine.api.report.objects;

import br.minecraft.nord.engine.Constant;
import br.minecraft.nord.engine.Engine;
import br.minecraft.nord.engine.profile.Profile;
import lombok.Builder;
import lombok.Getter;

import java.util.UUID;

@Getter
@Builder
public class ReportReview {

    @Builder.Default
    private final UUID author = Constant.CONSOLE_ID;

    @Builder.Default
    private final long startedAt = -1L;

    @Builder.Default
    private final boolean valid = false;

    public String getAuthorName() {
        Profile profile = Engine.getProfileData().of(author, false);

        return profile != null ? profile.getName() : "???";
    }
}
