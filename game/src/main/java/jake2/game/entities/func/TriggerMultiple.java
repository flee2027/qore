package jake2.game.entities.func;

import jake2.game.GameBase;
import jake2.game.GameDefines;
import jake2.game.GameExportsImpl;
import jake2.game.GameUtil;
import jake2.game.SubgameEntity;
import jake2.game.core.BaseEntity;
import jake2.qcommon.Defines;
import jake2.qcommon.Globals;
import jake2.qcommon.util.Math3D;

/**
 * QUAKED trigger_multiple (.5 .5 .5) ? MONSTER NOT_PLAYER TRIGGERED
 * Variable sized repeatable trigger. Must be targeted at one or more entities.
 * Ported from triggers.kt (triggerMultiple) onto the BaseEntity system.
 */
public class TriggerMultiple extends BaseEntity {
    private static final int MONSTER = 1;
    private static final int NOT_PLAYER = 2;
    private static final int TRIGGERED = 4;

    public TriggerMultiple(SubgameEntity edict, GameExportsImpl game) {
        super(edict, game);
    }

    @Override
    public void spawn() {
        switch (edict.sounds) {
            case 1: edict.noise_index = game.gameImports.soundindex("misc/secret.wav"); break;
            case 2: edict.noise_index = game.gameImports.soundindex("misc/talk.wav"); break;
            case 3: edict.noise_index = game.gameImports.soundindex("misc/trigger1.wav"); break;
        }

        if (edict.wait == 0f) edict.wait = 0.2f;
        edict.movetype = GameDefines.MOVETYPE_NONE;
        edict.svflags |= Defines.SVF_NOCLIENT;

        if ((edict.spawnflags & TRIGGERED) != 0) {
            edict.solid = Defines.SOLID_NOT;
        } else {
            edict.solid = Defines.SOLID_TRIGGER;
        }

        if (!Math3D.VectorEquals(edict.s.angles, Globals.vec3_origin))
            GameBase.G_SetMovedir(edict.s.angles, edict.movedir);

        game.gameImports.setmodel(edict, edict.model);

        bind();

        game.gameImports.linkentity(edict);
    }

    @Override
    public void use(SubgameEntity activator) {
        if (edict.solid == Defines.SOLID_NOT) {
            // TRIGGERED flag: this use activates the trigger instead of firing it
            edict.solid = Defines.SOLID_TRIGGER;
            game.gameImports.linkentity(edict);
            return;
        }
        edict.activator = activator;
        multiTrigger();
    }

    @Override
    public void touch(SubgameEntity other) {
        if (other.getClient() != null) {
            if ((edict.spawnflags & NOT_PLAYER) != 0) return;
        } else if ((other.svflags & Defines.SVF_MONSTER) != 0) {
            if ((edict.spawnflags & MONSTER) == 0) return;
        } else {
            return;
        }

        if (!Math3D.VectorEquals(edict.movedir, Globals.vec3_origin)) {
            float[] forward = {0f, 0f, 0f};
            Math3D.AngleVectors(other.s.angles, forward, null, null);
            if (Math3D.DotProduct(forward, edict.movedir) < 0) return;
        }

        edict.activator = other;
        multiTrigger();
    }

    private void multiTrigger() {
        if (edict.think.nextTime != 0f) return; // already been triggered

        GameUtil.G_UseTargets(edict, edict.activator, game);

        if (edict.wait > 0) {
            thinkIn(edict.wait);
        } else {
            // can't free here: touch runs while looping through area links
            edict.touch = null;
            edict.think.nextTime = game.level.time + Defines.FRAMETIME;
            edict.think.action = GameUtil.G_FreeEdictA;
        }
    }

    @Override
    public void think() {
        // wait time passed: ready for another activation
        edict.think.nextTime = 0f;
    }

    @Override
    public void blocked(SubgameEntity other) {
    }

    @Override
    public void die(SubgameEntity inflictor, SubgameEntity attacker, int damage) {
    }
}
