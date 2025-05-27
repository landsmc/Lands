package br.lands.dev.engine.member.type.bedwars.objects.metadata.objects.collectible.objects.list.seller.list;

import br.lands.dev.engine.api.collectible.rarity.CollectibleRarity;
import br.lands.dev.engine.member.type.bedwars.objects.enums.BedSkin;
import br.lands.dev.engine.member.type.bedwars.objects.metadata.objects.collectible.objects.list.seller.SellerCollectible;

public class Default extends SellerCollectible {

    public Default() {
        super(CollectibleRarity.COMUM, "Padrão", System.currentTimeMillis());

        setValue(BedSkin.RED.getValue());
        setSignature(BedSkin.RED.getSignature());
    }
}
