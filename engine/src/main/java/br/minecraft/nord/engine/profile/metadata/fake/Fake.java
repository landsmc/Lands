package br.minecraft.nord.engine.profile.metadata.fake;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Fake {

    private String lastNickname = "", nickname = "";

    private long updatedAt = System.currentTimeMillis();

    public void change(String nickname) {
        this.lastNickname = getNickname();
        this.nickname = nickname;

        this.updatedAt = System.currentTimeMillis();
    }

    public boolean isValid() {
        return nickname != null && !nickname.isEmpty();
    }
}
