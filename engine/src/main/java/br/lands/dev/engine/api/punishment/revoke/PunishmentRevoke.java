package br.lands.dev.engine.api.punishment.revoke;

import br.lands.dev.engine.Constant;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.account.Account;
import lombok.Builder;
import lombok.Getter;

import java.util.UUID;

@Getter
@Builder
public class PunishmentRevoke {

    @Builder.Default
    private final UUID author = Constant.CONSOLE_ID;

    @Builder.Default
    private final long date = -1;

    @Builder.Default
    private final boolean valid = true;

    public String getAuthorName() {
        if (author.equals(Constant.CONSOLE_ID)) return "CONSOLE";

        Account author = Engine.getAccountData().of(this.author, false);

        return author != null ? author.getName() : "CONSOLE";
    }
}
