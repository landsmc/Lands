package br.lands.dev.arcade.game.arena.context.objects.top.user;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import br.lands.dev.engine.Engine;
import br.lands.dev.engine.account.Account;

import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
public class TopUser {

    private final UUID id;
    private int value;

    public Account getAccount() {
        return Engine.getProfileData().of(id);
    }
}
