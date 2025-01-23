package br.minecraft.nord.pylon.api.report.objects;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import br.minecraft.nord.pylon.Pylon;
import br.minecraft.nord.pylon.profile.Profile;
import br.minecraft.nord.pylon.util.list.StringUtil;

import java.util.UUID;

@Getter
@RequiredArgsConstructor
public class ReportReason {

    private final String id = StringUtil.generateExclusiveCode(5);

    private final UUID author;
    private final String reason;

    private final long sentAt = System.currentTimeMillis();

    public String getAuthorName() {
        Profile profile = Pylon.getProfileData().of(author, false);

        return profile != null ? profile.getNickname() : "Não encontrado";
    }
}
