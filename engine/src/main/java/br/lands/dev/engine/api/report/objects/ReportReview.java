package br.lands.dev.engine.api.report.objects;

import br.lands.dev.engine.Constant;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.account.Account;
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
        Account account = Engine.getAccountData().of(author, false);

        return account != null ? account.getName() : "???";
    }
}
