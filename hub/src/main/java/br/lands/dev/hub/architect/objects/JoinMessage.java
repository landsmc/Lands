package br.lands.dev.hub.architect.objects;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class JoinMessage {
    private final String content;
    private final boolean enabled;
}
