package jake2.game.core;

import jake2.game.components.MoveInfo;
import jake2.game.func.MovementState;
import jake2.qcommon.math.Vector3f;

public class MoveInfoBuilder {
    private int soundStart;
    private MovementState state;
    private float speed;
    private float accel;
    private float decel;
    private float wait;
    private Vector3f startOrigin;
    private Vector3f endOrigin;
    private Vector3f startAngles;
    private Vector3f endAngles;

    public MoveInfoBuilder soundStart(int soundStart) {
        this.soundStart = soundStart;
        return this;
    }

    public MoveInfoBuilder state(MovementState state) {
        this.state = state;
        return this;
    }

    public MoveInfoBuilder speed(float speed) {
        this.speed = speed;
        return this;
    }

    public MoveInfoBuilder accel(float accel) {
        this.accel = accel;
        return this;
    }

    public MoveInfoBuilder decel(float decel) {
        this.decel = decel;
        return this;
    }

    public MoveInfoBuilder wait(float wait) {
        this.wait = wait;
        return this;
    }

    public MoveInfoBuilder startOrigin(Vector3f startOrigin) {
        this.startOrigin = startOrigin;
        return this;
    }

    public MoveInfoBuilder endOrigin(Vector3f endOrigin) {
        this.endOrigin = endOrigin;
        return this;
    }

    public MoveInfoBuilder startAngles(Vector3f startAngles) {
        this.startAngles = startAngles;
        return this;
    }

    public MoveInfoBuilder endAngles(Vector3f endAngles) {
        this.endAngles = endAngles;
        return this;
    }

    public MoveInfo build(){
        MoveInfo result = new MoveInfo();
        result.setSound_start(soundStart);
        result.setState(state);
        result.setSpeed(speed);
        result.setAccel(accel);
        result.setDecel(decel);
        result.setWait(wait);
        result.setStart_origin(startOrigin);
        result.setEnd_origin(endOrigin);
        result.setStart_angles(startAngles);
        result.setEnd_angles(endAngles);
        return result;
    }
}
