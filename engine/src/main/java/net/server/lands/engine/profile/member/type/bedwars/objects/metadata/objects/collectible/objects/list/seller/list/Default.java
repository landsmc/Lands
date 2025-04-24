package net.server.lands.engine.profile.member.type.bedwars.objects.metadata.objects.collectible.objects.list.seller.list;

import net.server.lands.engine.api.collectible.rarity.CollectibleRarity;
import net.server.lands.engine.profile.member.type.bedwars.objects.enums.BedSkin;
import net.server.lands.engine.profile.member.type.bedwars.objects.metadata.objects.collectible.objects.list.seller.SellerCollectible;

public class Default extends SellerCollectible {

    public Default() {
        super(CollectibleRarity.COMUM, "Padrão", System.currentTimeMillis());

        setValue(BedSkin.RED.getValue());
        setSignature(BedSkin.RED.getSignature());
    }
}
