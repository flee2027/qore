package jake2.game.entities.func;

import jake2.game.GameBase;
import jake2.game.GameDefines;
import jake2.game.GameExportsImpl;
import jake2.game.SubgameEntity;
import jake2.game.adapters.SuperAdapter;
import jake2.game.components.MoveInfo;
import jake2.game.core.BaseEntity;
import jake2.game.core.MoveInfoBuilder;
import jake2.game.func.MovementState;
import jake2.qcommon.Defines;
import jake2.qcommon.math.Vector3f;
import jake2.qcommon.util.Math3D;
import kotlin.Unit;

public class FuncButton extends BaseEntity {
    private final String soundIndex = "switches/butn2.wav";

    private String target;

    private MoveInfo moveInfo;

    private float wait;

    private static final int BUTTON_DONT_LINK = 1;
    private static final int BUTTON_TOUCH_ONLY = 2;
    private static final int BUTTON_DONT_MOVE = 4;
    private static final int BUTTON_TOGGLE = 32;
    private static final int BUTTON_START_OPEN = 64;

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

        SuperAdapter.Companion.registerUse("button_use", (self, other, activator, game) -> {
            this.use(activator);
            return Unit.INSTANCE;
        });
        edict.s.effects |= Defines.EF_ANIM01;

        if (edict.health != 0) {
            edict.max_health = edict.health;
            SuperAdapter.Companion.registerDie("button_killed", (self, inflictor, attacker, damage, point, game) -> {
                this.die(inflictor, attacker, damage);
                return Unit.INSTANCE;
            });
            edict.takedamage = Defines.DAMAGE_YES;
        } else if (edict.targetname == null)
            SuperAdapter.Companion.registerTouch("button_touch", (self, other, plane, surf, game) -> {
                this.touch(other);
                return Unit.INSTANCE;
            });

        MoveInfo moveInfo = new MoveInfoBuilder()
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
        addComponent(moveInfo);

        game.gameImports.linkentity(edict);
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

    }

    @Override
    public void blocked(SubgameEntity other) {

    }

    @Override
    public void die(SubgameEntity inflictor, SubgameEntity attacker, int damage) {

    }

    private void fire(){

    }
}
