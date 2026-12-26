package jake2.game.entities.func;

import jake2.game.SubgameEntity;
import jake2.game.components.MoveInfo;
import jake2.game.core.BaseEntity;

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

    public FuncButton(SubgameEntity edict) {
        super(edict);
    }

    @Override
    public void spawn() {
        int spawnFlags = edict.spawnflags;

        boolean startsOpen = (spawnFlags & BUTTON_START_OPEN) != 0;
        boolean isToggle = (spawnFlags & BUTTON_TOGGLE) != 0;
        boolean touchOnly = (spawnFlags & BUTTON_TOUCH_ONLY) != 0;

        if (edict.wait != 0f) wait = edict.wait;
        else wait = 1f;

        float speed = edict.speed;

        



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
