package net.minecraft.nord.pylon.api.geography.builder;

import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

import java.util.stream.Stream;

@Getter
@Builder
@ToString
public class GeographyBuilder {

    private final String ip, city, region, country, organization, timezone;
    private final int asn;

    public boolean isValid() {
        return Stream.of(ip, city, region, country, organization, timezone)
                .allMatch(s -> s != null && !s.isEmpty());
    }
}
