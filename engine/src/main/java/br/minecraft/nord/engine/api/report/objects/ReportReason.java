package br.minecraft.nord.engine.api.report.objects;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import br.minecraft.nord.engine.Engine;
import br.minecraft.nord.engine.profile.Profile;
import br.minecraft.nord.engine.util.list.StringUtil;

import java.util.UUID;

@Getter
@RequiredArgsConstructor
public class ReportReason {

    private final String id = StringUtil.generateExclusiveCode(5);

    private final UUID author;
    private final String reason;

    private final long sentAt = System.currentTimeMillis();

    public String getAuthorName() {
        Profile profile = Engine.getProfileData().of(author, false);

        return profile != null ? profile.getNickname() : "Não encontrado";
    }
}
