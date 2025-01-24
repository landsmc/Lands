package br.minecraft.nord.engine.api.punishment.revoke;

import br.minecraft.nord.engine.Constant;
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
}
