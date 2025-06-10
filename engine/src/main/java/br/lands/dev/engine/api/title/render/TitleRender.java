package br.lands.dev.engine.api.title.render;

import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.api.title.Title;

public interface TitleRender {
    String render(Account account, Title title);
}
