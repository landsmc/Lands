package br.lands.dev.engine.api.punishment;

import br.lands.dev.engine.Constant;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.api.punishment.enums.PunishmentCategory;
import br.lands.dev.engine.api.punishment.enums.PunishmentReason;
import br.lands.dev.engine.api.punishment.revoke.PunishmentRevoke;
import br.lands.dev.engine.util.list.StringUtil;
import lombok.Builder;
import lombok.Getter;

import java.util.UUID;

@Getter
@Builder
public class Punishment {

    private final String code = "#" + StringUtil.generateExclusiveCode(4);

    private final UUID id;
    @Builder.Default
    private final UUID author = Constant.CONSOLE_ID;

    @Builder.Default
    private final String address = "0.0.0.0";

    private final PunishmentCategory category;
    private final PunishmentReason reason;

    @Builder.Default
    private final String reasonText = "Não informado";

    @Builder.Default
    private PunishmentRevoke revoke = PunishmentRevoke.builder().build();

    @Builder.Default
    private final long expiresAt = -1L, createdAt = System.currentTimeMillis();

    protected void save(String... fields) {
        for (String field : fields)
            Engine.getPunishmentData().update(this, field);
    }

    public boolean isValid() {
        if (hasExpired() && revoke.isValid()) {
            revoke(Constant.CONSOLE_ID);
            return false;
        }

        return revoke.isValid();
    }

    public void revoke(UUID author) {
        this.revoke = PunishmentRevoke.builder()
                .author(author)
                .date(System.currentTimeMillis())
                .valid(false)
                .build();

        save("revoke");
    }

    public String getAuthorName() {
        if (author.equals(Constant.CONSOLE_ID)) return "CONSOLE";

        Account author = Engine.getProfileData().of(this.author, false);

        return author != null ? author.getName() : "...";
    }

    public boolean isTemporary() {
        return expiresAt > -1L;
    }

    public boolean hasExpired() {
        return isTemporary() && expiresAt <= System.currentTimeMillis();
    }

    public boolean isReason(PunishmentReason reason) {
        return this.reason == reason;
    }
}
