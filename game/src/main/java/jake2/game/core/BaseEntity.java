package jake2.game.core;

/*
 *
 * BaseEntity
 * Abstract class for all types of Entity
 *
 */

import jake2.game.GameExportsImpl;
import jake2.game.SubgameEntity;

import java.util.ArrayList;
import java.util.List;

public abstract class BaseEntity {
    protected SubgameEntity edict;
    protected GameExportsImpl game;
    protected List<Object> components = new ArrayList<>();

    public BaseEntity(SubgameEntity edict, GameExportsImpl game) {
        this.edict = edict;
        this.game = game;
    }

    public SubgameEntity getEdict() {
        return edict;
    }

    public void addComponent(Object component){
        components.add(component);
    }

    public abstract void spawn();
    public abstract void think();
    public abstract void use(SubgameEntity activator);
    public abstract void touch(SubgameEntity other);
    public abstract void blocked(SubgameEntity other);
    public abstract void die(SubgameEntity inflictor, SubgameEntity attacker, int damage);
}
