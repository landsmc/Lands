package net.minecraft.nord.pylon.api.report.objects;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.minecraft.nord.pylon.Pylon;
import net.minecraft.nord.pylon.profile.Profile;
import net.minecraft.nord.pylon.util.list.StringUtil;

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
