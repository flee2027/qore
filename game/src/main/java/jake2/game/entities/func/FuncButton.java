package jake2.game.entities.func;

import jake2.game.*;
import jake2.game.adapters.EntThinkAdapter;
import jake2.game.adapters.SuperAdapter;
import jake2.game.components.MoveInfo;
import jake2.game.core.BaseEntity;
import jake2.game.core.MoveInfoBuilder;
import jake2.game.func.MovementState;
import jake2.qcommon.Defines;
import jake2.qcommon.math.Vector3f;
import jake2.qcommon.util.Math3D;

import static jake2.game.func.Func_commonKt.startMovement;

public class FuncButton extends BaseEntity {
    private final String soundIndex = "switches/butn2.wav";

    public FuncButton(SubgameEntity edict, GameExportsImpl game) {
        super(edict, game);
    }

    @Override
    public void spawn() {
        GameBase.G_SetMovedir(edict.s.angles, edict.movedir);
        edict.movetype = GameDefines.MOVETYPE_STOP;
        edict.solid = Defines.SOLID_BSP;
        game.gameImports.setmodel(edict, edict.model);

        if (edict.speed == 0f) edict.speed = 40f;
        if (edict.accel == 0f) edict.accel = edict.speed;
        if (edict.decel == 0f) edict.decel = edict.speed;
        if (edict.wait == 0f) edict.wait = 3f;
        if (edict.st.lip == 0f) edict.st.lip = 4;

        Math3D.VectorCopy(edict.s.origin, edict.pos1);
        float[] absMoveDir = {Math.abs(edict.movedir[0]), Math.abs(edict.movedir[1]), Math.abs(edict.movedir[2])};
        float dist = absMoveDir[0] * edict.size[0] + absMoveDir[1] * edict.size[1] + absMoveDir[2] * edict.size[2] - edict.st.lip;
        Math3D.VectorMA(edict.pos1, dist, edict.movedir, edict.pos2);

        edict.s.effects |= Defines.EF_ANIM01;

        bind();

        if (edict.health != 0){
            edict.max_health = edict.health;
            edict.takedamage = Defines.DAMAGE_YES;
        }


        edict.components.put(MoveInfo.class.getName(), buildMoveInfo());

        game.gameImports.linkentity(edict);
    }

    @Override
    public void restore() {
        super.restore();
        // edict.components is not serialized; rebuild MoveInfo from saved edict fields
        // (pos1/pos2/movedir are serialized). Mid-move state resets to BOTTOM; full
        // state serialization is Entity System v2.
        edict.components.put(MoveInfo.class.getName(), buildMoveInfo());
    }

    private MoveInfo buildMoveInfo() {
        return new MoveInfoBuilder()
                .soundStart((edict.sounds != 1) ? game.gameImports.soundindex(soundIndex) : 0)
                .state(MovementState.BOTTOM)
                .speed(edict.speed)
                .accel(edict.accel)
                .decel(edict.decel)
                .wait(edict.wait)
                .startOrigin(new Vector3f(edict.pos1))
                .endOrigin(new Vector3f(edict.pos2))
                .startAngles(new Vector3f(edict.s.angles))
                .endAngles(new Vector3f(edict.s.angles))
                .build();
    }

    @Override
    public void think() {

    }

    @Override
    public void use(SubgameEntity activator) {
        edict.activator = activator;
        fire();
    }

    @Override
    public void touch(SubgameEntity other) {
        if (other.getClient() == null) return;
        if (other.health <= 0) return;

        edict.activator = other;
        fire();
    }

    @Override
    public void blocked(SubgameEntity other) {

    }

    @Override
    public void die(SubgameEntity inflictor, SubgameEntity attacker, int damage) {
        edict.activator = attacker;
        edict.health = edict.max_health;
        edict.takedamage = Defines.DAMAGE_NO;
        fire();
    }

    private static final EntThinkAdapter buttonDone = SuperAdapter.Companion.registerThink("button_done", (self, game) -> {
        MoveInfo moveInfo = (MoveInfo) self.components.get(MoveInfo.class.getName());
        moveInfo.setState(MovementState.BOTTOM);

        self.s.effects &= ~Defines.EF_ANIM23;
        self.s.effects |= Defines.EF_ANIM01;

        return true;
    });
    private static final EntThinkAdapter buttonReturn = SuperAdapter.Companion.registerThink("button_return", (self, game) -> {
        MoveInfo moveInfo = (MoveInfo) self.components.get(MoveInfo.class.getName());
        moveInfo.setState(MovementState.DOWN);

        startMovement(self, moveInfo.getStart_origin(), buttonDone, game);

        self.s.frame = 0;
        if (self.health != 0){
            self.takedamage = Defines.DAMAGE_YES;
        }
        return true;
    });
    private static final EntThinkAdapter buttonWait = SuperAdapter.Companion.registerThink("button_wait", (self, game) -> {
        MoveInfo moveInfo = (MoveInfo) self.components.get(MoveInfo.class.getName());
        moveInfo.setState(MovementState.TOP);

        self.s.effects &= ~Defines.EF_ANIM01;
        self.s.effects |= Defines.EF_ANIM23;

        GameUtil.G_UseTargets(self, self.activator, game);
        self.s.frame = 1;

        if (moveInfo.getWait() >= 0){
            self.think.nextTime = game.level.time + moveInfo.getWait();
            self.think.action = buttonReturn;

        }
        return true;
    });

    private void fire(){
        MoveInfo moveInfo = (MoveInfo) edict.components.get(MoveInfo.class.getName());
        if (moveInfo.getState() == MovementState.UP || moveInfo.getState() == MovementState.TOP) return;

        moveInfo.setState(MovementState.UP);

        if (moveInfo.getSound_start() != 0 && ((edict.flags & GameDefines.FL_TEAMSLAVE) == 0)){
            game.gameImports.sound(
                    edict,
                    Defines.CHAN_NO_PHS_ADD + Defines.CHAN_VOICE,
                    moveInfo.getSound_start(),
                    1f,
                    (float) Defines.ATTN_STATIC,
                    0f
            );
        }
        startMovement(edict, moveInfo.getEnd_origin(), buttonWait, game);
    }
}
