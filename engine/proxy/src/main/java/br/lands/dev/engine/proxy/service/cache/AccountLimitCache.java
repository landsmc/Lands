package br.lands.dev.engine.proxy.service.cache;

import br.lands.dev.engine.Engine;
import br.lands.dev.engine.account.Account;
import br.lands.dev.engine.util.list.cache.CacheProvider;
import org.apache.commons.lang3.tuple.Pair;

import java.time.Duration;
import java.util.List;

public class AccountLimitCache
{

    private static final CacheProvider<Pair<String, String>, Boolean> cache = new CacheProvider<>(
            key -> Engine.getAccountData().isLimitAlternatives(key.getLeft(), key.getRight()),
            Duration.ofHours(1),
            1000
    );

    public static boolean get(String name, String address)
    {
        return cache.get(Pair.of(name, address));
    }

    public static void reset(String name, String address)
    {
        cache.remove(Pair.of(name, address));
    }

    public static List<Account> getAccountsWithAddress(String address)
    {
        return Engine.getAccountData().getAlternatives(address);
    }
}
