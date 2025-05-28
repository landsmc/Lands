package br.lands.dev.engine.controller.list;

import net.md_5.bungee.api.chat.BaseComponent;
import br.lands.dev.engine.controller.Controller;
import br.lands.dev.engine.account.Account;

import java.util.List;
import java.util.UUID;
import java.util.function.Predicate;

public class AccountController extends Controller<UUID, Account> {

    @Override
    public void save(Account account) {
        getCache().put(account.getId(), account);
    }

    public Account of(String name) {
        return of(profile -> profile.getNickname().equalsIgnoreCase(name));
    }

    public List<Account> listUnblocked(Account account) {
        return list(target -> account.getToggle().isChatMessagesEnabled() && !account.hasBlock(target.getId()));
    }

    public void send(String... message) {
        getCache().values().forEach(profile -> profile.send(message));
    }

    public void send(BaseComponent... message) {
        getCache().values().forEach(profile -> profile.send(message));
    }

    public void send(Predicate<Account> filter, String... message) {
        getCache().values().stream().filter(filter).forEach(profile -> profile.send(message));
    }

    public void send(Predicate<Account> filter, BaseComponent... message) {
        getCache().values().stream().filter(filter).forEach(profile -> profile.send(message));
    }
}
