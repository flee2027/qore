package jake2.game.entities.info;

import jake2.game.GameExportsImpl;
import jake2.game.SubgameEntity;
import jake2.game.core.BaseEntity;

public class InfoNull extends BaseEntity {
    public InfoNull(SubgameEntity edict, GameExportsImpl game) {
        super(edict, game);
    }

    @Override
    public void spawn() {

    }

    @Override
    public void think() {

    }

    @Override
    public void use(SubgameEntity activator) {

    }

    @Override
    public void touch(SubgameEntity other) {

    }

    @Override
    public void blocked(SubgameEntity other) {

    }

    @Override
    public void die(SubgameEntity inflictor, SubgameEntity attacker, int damage) {

    }
}
