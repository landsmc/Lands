package br.lands.dev.engine.api.collectible.type.emotion.list;

import br.lands.dev.engine.account.metadata.group.type.GroupType;
import br.lands.dev.engine.api.collectible.rarity.CollectibleRarity;
import br.lands.dev.engine.api.collectible.type.emotion.EmotionCollectible;

import java.util.ArrayList;

public class GhostLoveEmotion extends EmotionCollectible {

    public GhostLoveEmotion() {
        super("Fantasma Apaixonado", CollectibleRarity.EPIC, GroupType.APEX, 3, 1726385420347L);

        addFrames("9ea6f0cd31e6d6c9269b7035c707ff57037f0e2d6524756dddd063cc4567c8a2",
                "da82888584f0db1cc4f00226ae86ccce2c0f38d878f906b37fd6920e675b4a83",
                "9ea6f0cd31e6d6c9269b7035c707ff57037f0e2d6524756dddd063cc4567c8a2",
                "da82888584f0db1cc4f00226ae86ccce2c0f38d878f906b37fd6920e675b4a83",
                "9ea6f0cd31e6d6c9269b7035c707ff57037f0e2d6524756dddd063cc4567c8a2",
                "da82888584f0db1cc4f00226ae86ccce2c0f38d878f906b37fd6920e675b4a83",
                "9ea6f0cd31e6d6c9269b7035c707ff57037f0e2d6524756dddd063cc4567c8a2",
                "da82888584f0db1cc4f00226ae86ccce2c0f38d878f906b37fd6920e675b4a83",
                "9ea6f0cd31e6d6c9269b7035c707ff57037f0e2d6524756dddd063cc4567c8a2",
                "da82888584f0db1cc4f00226ae86ccce2c0f38d878f906b37fd6920e675b4a83");
    }
}
