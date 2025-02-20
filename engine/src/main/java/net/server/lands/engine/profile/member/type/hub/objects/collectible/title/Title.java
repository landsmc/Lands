package net.server.lands.engine.profile.member.type.hub.objects.collectible.title;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class Title {

    private final String text;

    @Builder.Default
    private final long createdAt = -1;
}
