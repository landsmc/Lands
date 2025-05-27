package br.lands.dev.engine.api.report.objects;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.util.list.StringUtil;

import java.util.UUID;

@Getter
@RequiredArgsConstructor
public class ReportReason {

    private final String id = StringUtil.generateExclusiveCode(5);

    private final UUID author;
    private final String reason;

    private final long sentAt = System.currentTimeMillis();

    public String getAuthorName() {
        Account account = Engine.getProfileData().of(author, false);

        return account != null ? account.getNickname() : "Não encontrado";
    }
}
