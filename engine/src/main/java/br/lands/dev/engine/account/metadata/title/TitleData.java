package br.lands.dev.engine.account.metadata.title;

import br.lands.dev.engine.api.title.Title;
import lombok.Getter;

@Getter
public class TitleData {

    private String lastId = Title.empty().id(),
            id = Title.empty().id();

    private long changedAt = System.currentTimeMillis();

    public void change(Title title) {
        this.lastId = id;
        this.id = title.id();

        this.changedAt = System.currentTimeMillis();
    }
}
