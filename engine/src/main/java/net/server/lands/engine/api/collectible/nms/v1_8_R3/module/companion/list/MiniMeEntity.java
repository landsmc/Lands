package net.server.lands.engine.api.collectible.nms.v1_8_R3.module.companion.list;

import net.server.lands.engine.Engine;
import net.server.lands.engine.api.collectible.nms.v1_8_R3.NMS;
import net.server.lands.engine.api.collectible.nms.v1_8_R3.module.companion.CompanionSlime;
import net.server.lands.engine.api.collectible.operator.list.CompanionOperator;
import net.server.lands.engine.api.collectible.type.companion.CompanionCollectible;
import net.server.lands.engine.api.collectible.type.companion.objects.CompanionModel;
import net.server.lands.engine.api.collectible.util.math.RelativeLocation;
import net.server.lands.engine.api.item.Item;
import net.server.lands.engine.profile.Profile;
import org.bukkit.Material;

public class MiniMeEntity extends CompanionSlime {

    public MiniMeEntity(CompanionOperator companion) {
        super(companion);

        CompanionCollectible collectible = (CompanionCollectible) companion.getCollectible();

        this.maxFrames = collectible.getFrames().isEmpty() ? 0 : collectible.getFrames().get(0).size();
        this.maxIdleFrames = collectible.getIdleFrames().isEmpty() ? 0 : collectible.getIdleFrames().get(0).size();

        Profile profile = Engine.getProfileController().of(companion.getHost().getUniqueId());

        CompanionModel body = this.buildPart("body", new RelativeLocation(0.0, 0.0, 0.0), true);

        body.getStand().setVisible(true);
        body.getStand().setBasePlate(false);

        if (profile != null)
            body.getStand().setHelmet(Item.of(Material.SKULL_ITEM, 3).skullByBase64(profile.getSkin().getValue()));

        body.getStand().setChestplate(new Item(Material.LEATHER_CHESTPLATE));
        body.getStand().setLeggings(new Item(Material.LEATHER_LEGGINGS));
        body.getStand().setBoots(new Item(Material.LEATHER_BOOTS));

        this.spawn();
    }

    @Override
    public void setCompanionName(String name) {
        ((CompanionStand) NMS.getInstance().getHandle(this.models.get(0).getStand())).setCompanionName(name);
    }
}
