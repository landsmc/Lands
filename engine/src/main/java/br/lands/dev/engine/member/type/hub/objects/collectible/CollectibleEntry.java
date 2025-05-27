package br.lands.dev.engine.member.type.hub.objects.collectible;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class CollectibleEntry {
    private final String identifier;
    private final long purchasedAt = System.currentTimeMillis();
}
