package jake2.game.core;

/*
 *
 * BaseEntity
 * Abstract class for all types of Entity
 *
 */


import jake2.game.SubgameEntity;

public abstract class BaseEntity {
    protected SubgameEntity edict;

    public BaseEntity (SubgameEntity edict){
        this.edict = edict;
    }

    public SubgameEntity getEdict() {
        return edict;
    }

    public abstract void spawn();
    public abstract void think();
    public abstract void use(SubgameEntity activator);
    public abstract void touch(SubgameEntity other);
    public abstract void blocked(SubgameEntity other);
    public abstract void die(SubgameEntity inflictor, SubgameEntity attacker, int damage);
}
