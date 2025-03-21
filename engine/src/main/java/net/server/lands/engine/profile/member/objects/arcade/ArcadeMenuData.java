package net.server.lands.engine.profile.member.objects.arcade;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.server.lands.engine.api.arcade.objects.type.ArcadeType;

@Getter
@AllArgsConstructor
public class ArcadeMenuData {

    private final ArcadeType arcade;

    private String base64;
    private long lastUpdate;

    public ArcadeMenuData(ArcadeType arcade) {
        this(arcade, arcade.getBase64(), -1);
    }

    public void setBase64(String base64) {
        this.base64 = (base64 != null && !base64.isEmpty() ? base64 : "");
        this.lastUpdate = System.currentTimeMillis();
    }

    public String getBase64() {
        return base64 == null || base64.isEmpty() ? arcade.getBase64() : base64;
    }

    public String getOriginBase64() {
        return arcade.getBase64();
    }
}
