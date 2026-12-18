package mod.syconn.svc.client.model;

//? if <=1.21.1
//import net.minecraft.client.model.PlayerModel;
//? if >=26.1.2
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;

public class HologramModel extends PlayerModel<AbstractClientPlayer> {

    public HologramModel(ModelPart root, boolean slim) {
        super(root, slim);
    }
}
