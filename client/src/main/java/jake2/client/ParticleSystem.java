package jake2.client;

import jake2.client.render.fast.Warp;
import jake2.client.render.image_t;
import jake2.qcommon.Defines;
import jake2.qcommon.exec.Cvar;
import jake2.qcommon.exec.cvar_t;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

import java.nio.ByteBuffer;
import java.nio.FloatBuffer;

import static jake2.qcommon.Defines.MAX_PARTICLES;

/**
 * Particle system for qore.
 *
 * Principles:
 * - Fixed pool, no allocations in the frame (discipline + ZGC-friendly).
 * - Primitive fields (float, int) — no objects in the hot path.
 * - Spawn/update/death — pure logic, easy to test.
 *
 */
public final class ParticleSystem {

    private static cvar_t cl_new_particles;

    public static final int POINT_MAX_PARTICLES = (int) (Defines.MAX_PARTICLES * 0.9);
    public static final int BB_MAX_PARTICLES = (int) (Defines.MAX_PARTICLES * 0.1);

    /** Downward gravity along Z (in Quake Z is up). Tune to the world scale. */
    private static final float GRAVITY = 400.0f;

    // Pool: primitive fields, objects are created once in <clinit>
    private static final float[] point_px          = new float[POINT_MAX_PARTICLES];
    private static final float[] point_py          = new float[POINT_MAX_PARTICLES];
    private static final float[] point_pz          = new float[POINT_MAX_PARTICLES];
    private static final float[] point_vx          = new float[POINT_MAX_PARTICLES];
    private static final float[] point_vy          = new float[POINT_MAX_PARTICLES];
    private static final float[] point_vz          = new float[POINT_MAX_PARTICLES];
    private static final float[] point_life        = new float[POINT_MAX_PARTICLES];
    private static final float[] point_maxLife     = new float[POINT_MAX_PARTICLES];
    private static final float[] point_size        = new float[POINT_MAX_PARTICLES];
    private static final int[] point_rgb           = new int[POINT_MAX_PARTICLES];
    private static final boolean[] point_active    = new boolean[POINT_MAX_PARTICLES];
    private static final float[] bb_px             = new float[BB_MAX_PARTICLES];
    private static final float[] bb_py             = new float[BB_MAX_PARTICLES];
    private static final float[] bb_pz             = new float[BB_MAX_PARTICLES];
    private static final float[] bb_vx             = new float[BB_MAX_PARTICLES];
    private static final float[] bb_vy             = new float[BB_MAX_PARTICLES];
    private static final float[] bb_vz             = new float[BB_MAX_PARTICLES];
    private static final float[] bb_life           = new float[BB_MAX_PARTICLES];
    private static final float[] bb_maxLife        = new float[BB_MAX_PARTICLES];
    private static final float[] bb_size           = new float[BB_MAX_PARTICLES];
    private static final int[] bb_rgb              = new int[BB_MAX_PARTICLES];
    private static final boolean[] bb_active       = new boolean[BB_MAX_PARTICLES];
    private static final int[] bb_texId            = new int[BB_MAX_PARTICLES]; // 0 = default, >0 = custom texture

    private static int fireFlyTexnum = 0;
    private static boolean texLookupFailed = false;

    /** Round-robin cursor for O(1) slot search on average. */
    private static int point_cursor = 0;
    private static int bb_cursor = 0;

    private static final FloatBuffer vertexBuffer = BufferUtils.createFloatBuffer(MAX_PARTICLES * 3);
    private static final ByteBuffer colorBuffer  = BufferUtils.createByteBuffer(MAX_PARTICLES * 4);

    private ParticleSystem() {}

    public static void Init(){
        cl_new_particles = Cvar.getInstance().Get("cl_new_particles", "1", 0);
    }

    public static boolean isEnabled(){
        return cl_new_particles != null && cl_new_particles.value != 0f;
    }

    public static int getFireFlyTexnum() {
        if (fireFlyTexnum != 0 || texLookupFailed) return fireFlyTexnum;

        image_t img = ClientGlobals.re.RegisterPic("/pics/billboard/firefly.png");

        if (img == null) {
            System.err.println("WARNING: Could not load /pics/billboard/firefly.png!");
            texLookupFailed = true;
            return 0;
        }

        fireFlyTexnum = img.texnum;
        return fireFlyTexnum;
    }

    public static void invalidateTextures(){
        fireFlyTexnum = 0;
        texLookupFailed = false;
    }

    /**
     * Spawns a single particle. If the pool is full, overwrites the "oldest"
     * one (round-robin) so fresh effects are always visible.
     */
    public static void spawn(float x, float y, float z,
                             float dx, float dy, float dz,
                             float lifespan, int colorRgb, float sz) {
        int slot = pointFindFreeSlot();
        point_px[slot] = x;
        point_py[slot] = y;
        point_pz[slot] = z;
        point_vx[slot] = dx;
        point_vy[slot] = dy;
        point_vz[slot] = dz;
        point_life[slot] = lifespan;
        point_maxLife[slot] = lifespan;
        point_rgb[slot] = colorRgb;
        point_size[slot] = sz;


        point_active[slot] = true;
    }

    /**
     * Spawns a billboard particle (e.g., firefly).
     */
    public static void spawnBillboard(float x, float y, float z,
                                      float dx, float dy, float dz,
                                      float lifespan, int colorRgb, float sz, int textureId) {
        int slot = bbFindFreeSlot();
        bb_px[slot] = x;
        bb_py[slot] = y;
        bb_pz[slot] = z;
        bb_vx[slot] = dx;
        bb_vy[slot] = dy;
        bb_vz[slot] = dz;
        bb_life[slot] = lifespan;
        bb_maxLife[slot] = lifespan;
        bb_rgb[slot] = colorRgb;
        bb_size[slot] = sz;

        bb_texId[slot] = textureId;

        bb_active[slot] = true;
    }

    /**
     * Round-robin free-slot search: usually O(1) because cursor advances each
     * time and most slots are dead under normal load.
     */
    private static int pointFindFreeSlot() {
        for (int i = 0; i < POINT_MAX_PARTICLES; i++) {
            int idx = (point_cursor + i) % POINT_MAX_PARTICLES;
            if (!point_active[idx]) {
                point_cursor = (idx + 1) % POINT_MAX_PARTICLES;
                return idx;
            }
        }
        // Pool is full — overwrite the "oldest" one (per cursor)
        int idx = point_cursor;
        point_cursor = (point_cursor + 1) % POINT_MAX_PARTICLES;
        return idx;
    }

    private static int bbFindFreeSlot() {
        for (int i = 0; i < BB_MAX_PARTICLES; i++) {
            int idx = (bb_cursor + i) % BB_MAX_PARTICLES;
            if (!bb_active[idx]) {
                bb_cursor = (idx + 1) % BB_MAX_PARTICLES;
                return idx;
            }
        }
        // Pool is full — overwrite the "oldest" one (per cursor)
        int idx = bb_cursor;
        bb_cursor = (bb_cursor + 1) % BB_MAX_PARTICLES;
        return idx;
    }

    /**
     * Physics update. Called every frame from UpdateScreen2.
     *
     * @param dt frame time in seconds (cls.frametime)
     */
    public static void update(float dt) {
        for (int i = 0; i < POINT_MAX_PARTICLES; i++) {
            if (!point_active[i]) continue;

            point_life[i] -= dt;
            if (point_life[i] <= 0f) {
                point_active[i] = false;
                continue;
            }

            // Simple Newtonian physics (gravity down along Z, as in Quake)
            point_vy[i] -= GRAVITY * dt;
            point_px[i] += point_vx[i] * dt;
            point_py[i] += point_vy[i] * dt;
            point_pz[i] += point_vz[i] * dt;
            // TODO for the future: wall collision, "sparks bounce"
            // — that requires server access, not needed for now.
        }

        for (int i = 0; i < BB_MAX_PARTICLES; i++){
            bb_life[i] -= dt;

            if (bb_life[i] <= 0f) {
                bb_active[i] = false;
                continue;
            }

            int index = (int)((ClientGlobals.cl.time * 2.0f + i) * 40.74f) & 255;
            bb_vy[i] = Warp.SIN[index] * 7.5f;

            bb_px[i] += bb_vx[i] * dt;
            bb_py[i] += bb_vy[i] * dt;
            bb_pz[i] += bb_vz[i] * dt;

            if (i % 4 == 0) {
                float lifeRatio = bbGetLifeRatio(i);
                float currentIntensity = 210.0f;

                if (lifeRatio < 0.2f) {
                    currentIntensity = 210.0f * (lifeRatio / 0.2f);
                }

                int c = bb_rgb[i];
                float r = ((c >> 16) & 0xFF) / 255.0f;
                float g = ((c >> 8) & 0xFF) / 255.0f;
                float b = (c & 0xFF) / 255.0f;

                int key = -2000 - i;
                jake2.client.CL_fx.cdlight_t dl = jake2.client.CL_fx.AllocDlight(key);

                if (dl != null) {
                    dl.origin[0] = bb_px[i];
                    dl.origin[1] = bb_py[i];
                    dl.origin[2] = bb_pz[i];
                    dl.color[0] = r;
                    dl.color[1] = g;
                    dl.color[2] = b;
                    dl.radius = currentIntensity;

                    dl.die = ClientGlobals.cl.time + 100.0f;
                }
            }
        }
    }

    public static void render() {
        if (!isEnabled()) return;

        int pointCount = 0;
        float[] groupSizes = new float[8];
        int groupCount = 0;

        for (int i = 0; i < POINT_MAX_PARTICLES; i++) {
            if (!point_active[i]) continue;

            boolean found = false;
            for (int j = 0; j < groupCount; j++) {
                if (groupSizes[j] == point_size[i]) {
                    found = true;
                    break;
                }
            }
            if (!found && groupCount < 8) {
                groupSizes[groupCount++] = point_size[i];
            }
        }

        GL11.glEnable(GL11.GL_BLEND);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glDepthMask(false);

        for (int g = 0; g < groupCount; g++){
            float currentSize = groupSizes[g];

            vertexBuffer.clear();
            colorBuffer.clear();

            pointCount = 0;

            for (int i = 0; i < POINT_MAX_PARTICLES; i++) {
                if (!point_active[i]) continue;
                if (point_size[i] != currentSize) continue;

                vertexBuffer.put(point_px[i]).put(point_py[i]).put(point_pz[i]);
                float a = pointGetLifeRatio(i);
                int c = point_rgb[i];
                colorBuffer.put((byte) ((c >> 16) & 0xFF));
                colorBuffer.put((byte) ((c >> 8)  & 0xFF));
                colorBuffer.put((byte) ( c        & 0xFF));
                colorBuffer.put((byte) (a * 255));
                pointCount++;
            }

            if (pointCount > 0) {
                vertexBuffer.flip();
                colorBuffer.flip();

                GL11.glVertexPointer(3, 0, vertexBuffer);
                GL11.glEnableClientState(GL11.GL_COLOR_ARRAY);
                GL11.glColorPointer(4, true, 0, colorBuffer);

                GL11.glDepthMask(false);
                GL11.glEnable(GL11.GL_BLEND);
                GL11.glDisable(GL11.GL_TEXTURE_2D);
                GL11.glPointSize(currentSize);

                GL11.glDrawArrays(GL11.GL_POINTS, 0, pointCount);

                GL11.glDisableClientState(GL11.GL_COLOR_ARRAY);
                GL11.glDisable(GL11.GL_BLEND);
                GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                GL11.glDepthMask(true);
                GL11.glEnable(GL11.GL_TEXTURE_2D);
            }
        }


        int billboardCount = 0;
        for (int i = 0; i < BB_MAX_PARTICLES; i++) {
            if (bb_active[i]) billboardCount++;
        }

        if (billboardCount > 0) {
            int tex = getFireFlyTexnum();

            if (tex != 0) {
                GL11.glEnable(GL11.GL_TEXTURE_2D);
                GL11.glBindTexture(GL11.GL_TEXTURE_2D, tex);
                GL11.glEnable(GL11.GL_BLEND);
                GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
                GL11.glDepthMask(false);

                for (int i = 0; i < BB_MAX_PARTICLES; i++) {
                    if (!bb_active[i]) continue;

                    float lifeRatio = bbGetLifeRatio(i);
                    int c = bb_rgb[i];
                    float r = ((c >> 16) & 0xFF) / 255.0f;
                    float g = ((c >> 8)  & 0xFF) / 255.0f;
                    float b = ( c        & 0xFF) / 255.0f;

                    float alpha = 1.0f;
                    float currentSize = bb_size[i];
                    float growDuration = 0.2f;

                    if (lifeRatio > (1.0f - growDuration)) {
                        float t = (1.0f - lifeRatio) / growDuration;

                        float ease = t * t;

                        alpha = ease;
                        currentSize = bb_size[i] * ease;
                    }

                    else if (lifeRatio < 0.3f) {
                        float t = lifeRatio / 0.3f;

                        float ease = t * t;

                        alpha = ease;

                        currentSize = bb_size[i] * ease;
                    }

                    GL11.glColor4f(r, g, b, alpha);
                    drawBillboardQuad(bb_px[i], bb_py[i], bb_pz[i], currentSize);
                }

                GL11.glDepthMask(true);
                GL11.glDisable(GL11.GL_BLEND);
            }
        }
        GL11.glDepthMask(true);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    /** Removes all particles (e.g. on map change). */
    public static void clear() {
        for (int i = 0; i < POINT_MAX_PARTICLES; i++) {
            point_active[i] = false;
        }
        for (int i = 0; i < BB_MAX_PARTICLES; i++){
            bb_active[i] = false;
            bb_texId[i] = 0;
        }
        point_cursor = 0;
        bb_cursor = 0 ;
    }

    // ===== Accessors for the renderer (Step 3) =====

    public static int count(int chooseParticle) { //0 - point, 1 - billboard
        int n = 0;
        switch (chooseParticle){
            case (0):
                for (int i = 0; i < POINT_MAX_PARTICLES; i++) if (point_active[i]) n++;
                break;
            case (1):
                for (int i = 0; i < BB_MAX_PARTICLES; i++) if (bb_active[i]) n++;
                break;
        }
        return n;
    }

    public static int count(){
        return count(0);
    }

    //0 - point, 1 - billboard
    public static boolean isActive(int i, int chooseParticle)   { return chooseParticle == 0 ? point_active[i] : bb_active[i]; }
    public static float   getX(int i, int chooseParticle)       { return chooseParticle == 0 ? point_px[i] : bb_px[i]; }
    public static float   getY(int i, int chooseParticle)       { return chooseParticle == 0 ? point_py[i] : bb_py[i]; }
    public static float   getZ(int i, int chooseParticle)       { return chooseParticle == 0 ? point_pz[i] : bb_pz[i]; }
    public static int     getColor(int i, int chooseParticle)   { return chooseParticle == 0 ? point_rgb[i] : bb_rgb[i]; }
    public static float   getSize(int i, int chooseParticle)    { return chooseParticle == 0 ? point_size[i] : bb_size[i]; }

    /** 1.0 → just born, 0.0 → dying now. Handy for alpha. */
    private static float pointGetLifeRatio(int i) { return point_life[i] / point_maxLife[i]; }

    private static float bbGetLifeRatio(int i) { return bb_life[i] / bb_maxLife[i]; }

    private static void drawBillboardQuad(float x, float y, float z, float size) {
        float half = size / 2.0f;
        float[] right = ClientGlobals.cl.v_right;
        float[] up    = ClientGlobals.cl.v_up;

        GL11.glBegin(GL11.GL_QUADS);

        // Top-Left
        GL11.glTexCoord2f(0.0f, 0.0f);
        GL11.glVertex3f(x - right[0]*half + up[0]*half,
                y - right[1]*half + up[1]*half,
                z - right[2]*half + up[2]*half);

        // Top-Right
        GL11.glTexCoord2f(1.0f, 0.0f);
        GL11.glVertex3f(x + right[0]*half + up[0]*half,
                y + right[1]*half + up[1]*half,
                z + right[2]*half + up[2]*half);

        // Bottom-Right
        GL11.glTexCoord2f(1.0f, 1.0f);
        GL11.glVertex3f(x + right[0]*half - up[0]*half,
                y + right[1]*half - up[1]*half,
                z + right[2]*half - up[2]*half);

        // Bottom-Left
        GL11.glTexCoord2f(0.0f, 1.0f);
        GL11.glVertex3f(x - right[0]*half - up[0]*half,
                y - right[1]*half - up[1]*half,
                z - right[2]*half - up[2]*half);

        GL11.glEnd();
    }
}