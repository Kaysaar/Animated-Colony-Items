package kaysaar.data.scripts.campaign.econ.items;

import com.fs.starfarer.api.campaign.impl.items.GenericSpecialItemPlugin;
import kaysaar.data.scripts.misc.AoTDMisc;
import org.lwjgl.opengl.GL11;

import java.util.Random;

public class AnimatedHolomaker extends GenericSpecialItemPlugin {
    private static final int SHIMMER_INTERVAL = 520;
    private final Random random = new Random();
    private final float[] segmentOffsets = new float[32];
    private long lastFrame = -1;

    @Override
    public void render(float x, float y, float w, float h, float alphaMult, float glowMult, SpecialItemRendererAPI renderer) {
        float scale = AoTDMisc.getItemIconScale(w, h);
        if (scale <= 0f || alphaMult <= 0f) return;

        long frame = System.currentTimeMillis() / SHIMMER_INTERVAL;
        if (frame != lastFrame) {
            lastFrame = frame;
            for (int i = 0; i < segmentOffsets.length; i++) {
                segmentOffsets[i] = random.nextFloat() * (i % 2 == 0 ? 10f : -10f);
            }
        }

        float width = 40f * scale;
        float height = 43f * scale;
        float left = x + (w - width) * 0.5f;
        float bottom = y + h * 0.5f - 20f * scale;
        int pairs = Math.max(1, (int) (height * 0.5f));
        int segments = Math.min(segmentOffsets.length, pairs * 2);
        float segmentHeight = height / segments;

        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_CURRENT_BIT);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glColor4f(1f, 1f, 1f, alphaMult * 0.25f);
        GL11.glBegin(GL11.GL_QUADS);
        for (int i = 0; i < segments; i++) {
            float start = left + segmentOffsets[i] * scale;
            float low = bottom + i * segmentHeight;
            float high = bottom + (i + 1) * segmentHeight;
            GL11.glVertex2f(start, low);
            GL11.glVertex2f(start + width, low);
            GL11.glVertex2f(start + width, high);
            GL11.glVertex2f(start, high);
        }
        GL11.glEnd();
        GL11.glPopAttrib();
    }
}
