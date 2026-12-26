package jake2.game.core;

/*
 *
 * BaseEntity
 * Abstract class for all types of Entity
 *
 */

import jake2.game.GameExportsImpl;
import jake2.game.SubgameEntity;
import jake2.game.adapters.*;
import kotlin.Unit;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public abstract class BaseEntity {
    protected SubgameEntity edict;
    protected GameExportsImpl game;
    protected List<Object> components = new ArrayList<>();
    private static final Map<Class<?>, Adapters> CACHE = new HashMap<>();

    private static class Adapters {
        EntUseAdapter use; EntTouchAdapter touch; EntDieAdapter die;
        EntBlockedAdapter blocked; EntThinkAdapter think;
    }

    private static Adapters adaptersFor(Class<?> cls) {
        return CACHE.computeIfAbsent(cls, c -> {
            String id = c.getSimpleName().toLowerCase();
            Adapters a = new Adapters();
            a.use = SuperAdapter.Companion.registerUse(id + "_use",
                    (self, other, activator, g) -> {
                        self.getBaseEntity().use(activator);
                        return Unit.INSTANCE;
                    });
            a.touch = SuperAdapter.Companion.registerTouch(id + "_touch",
                    (self, other, plane, surf, g) -> { self.getBaseEntity().touch(other); return Unit.INSTANCE; });
            a.die = SuperAdapter.Companion.registerDie(id + "_die",
                    (self, inflictor, attacker, dmg, point, g) -> { self.getBaseEntity().die(inflictor, attacker, dmg); return Unit.INSTANCE; });
            a.blocked = SuperAdapter.Companion.registerBlocked(id + "_blocked",
                    (self, obstacle, g) -> { self.getBaseEntity().blocked(obstacle); return Unit.INSTANCE; });
            a.think = SuperAdapter.Companion.registerThink(id + "_think",
                    (self, g) -> { self.getBaseEntity().think(); return true; });
            return a;
        });
    }

    protected void bind() {
        edict.setBaseEntity(this);
        Adapters a = adaptersFor(getClass());
        edict.use = a.use;
        edict.touch = a.touch;
        edict.die = a.die;
        edict.blocked = a.blocked;
    }

    protected void thinkIn(float seconds) {
        edict.think.action = adaptersFor(getClass()).think;
        edict.think.nextTime = game.level.time + seconds;
    }

    public static void warm(Class<? extends BaseEntity> cls) {
        adaptersFor(cls);
    }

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
