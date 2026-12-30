package kaysaar.data.scripts.campaign.econ.items;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.impl.items.GenericSpecialItemPlugin;
import com.fs.starfarer.api.graphics.SpriteAPI;
import kaysaar.data.scripts.campaign.econ.items.models.AlphaUtil;
import kaysaar.data.scripts.misc.AoTDMisc;
import org.lwjgl.opengl.GL11;

import java.awt.Color;

public class AnimatedMantleBore extends GenericSpecialItemPlugin {
    private static final float CENTER_X = 21.5f;
    private static final float CENTER_Y = 26f;
    private static final float AXIS_X = (float) Math.cos(Math.toRadians(35));
    private static final float AXIS_Y = (float) Math.sin(Math.toRadians(35));
    private static final double BLADE_ANGLE = Math.PI * 2 / 6;
    private static final float[] RADII = {2f, 4f, 8f, 10f};
    private static final Color HEAT = new Color(255, 83, 12);
    private static final Color SPARK = new Color(255, 205, 95);

    @Override
    public void render(float x, float y, float w, float h, float alphaMult, float glowMult, SpecialItemRendererAPI renderer) {
        float scale = AoTDMisc.getItemIconScale(w, h);
        float left = x + w * 0.5f - 40f * scale;
        float bottom = y + h * 0.5f - 40f * scale;
        float centerX = left + CENTER_X * scale;
        float centerY = bottom + CENTER_Y * scale;
        float cycle = AlphaUtil.getCycle(4800);
        double angle = cycle * Math.PI * 2;
        angle -= 0.6f * Math.sin(angle);
        float heat = AlphaUtil.getPulse(cycle, 0.55f, 0.4f);

        if (getSpec() != null && alphaMult > 0f) {
            float phase = (float) (2 * angle / BLADE_ANGLE % 1);
            float outgoing = 1f - AlphaUtil.getPulse(phase, 1f, 0.25f);
            float incoming = AlphaUtil.getPulse(phase, 1f, 1f);
            SpriteAPI icon = Global.getSettings().getSprite(getSpec().getIconName());
            GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_TEXTURE_BIT | GL11.GL_CURRENT_BIT | GL11.GL_LIGHTING_BIT);
            GL11.glEnable(GL11.GL_TEXTURE_2D);
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glShadeModel(GL11.GL_SMOOTH);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            icon.bindTexture();
            renderCutter(icon, left, bottom, scale, -phase * BLADE_ANGLE, alphaMult * outgoing);
            renderCutter(icon, left, bottom, scale, (1f - phase) * BLADE_ANGLE, alphaMult * incoming);
            GL11.glPopAttrib();
        }

        SpriteAPI glow = Global.getSettings().getSprite("campaignEntities", "campaign_engine_glow");
        glow.setAdditiveBlend();
        glow.setColor(HEAT);
        glow.setAlphaMult(alphaMult * (0.05f + heat * 0.5f));
        glow.setSize(32f * scale, 30f * scale);
        glow.renderAtCenter(centerX, centerY - 3f * scale);
        renderSparks(glow, centerX, centerY, scale, cycle, alphaMult);
    }

    private void renderCutter(SpriteAPI icon, float left, float bottom, float scale, double angle, float alphaMult) {
        if (alphaMult <= 0f) return;
        float u = icon.getTextureWidth() / 80f;
        float v = icon.getTextureHeight() / 80f;
        for (int strip = 0; strip < RADII.length - 1; strip++) {
            GL11.glBegin(GL11.GL_TRIANGLE_STRIP);
            for (int i = 0; i <= 24; i++) {
                double step = i * Math.PI / 12;
                float cos = 0.85f * (float) Math.cos(step);
                float sin = (float) Math.sin(step);
                float dx = AXIS_X * cos - AXIS_Y * sin;
                float dy = AXIS_Y * cos + AXIS_X * sin;
                cos = 0.85f * (float) Math.cos(step - angle);
                sin = (float) Math.sin(step - angle);
                float tx = AXIS_X * cos - AXIS_Y * sin;
                float ty = AXIS_Y * cos + AXIS_X * sin;
                for (int edge = strip; edge <= strip + 1; edge++) {
                    float radius = RADII[edge];
                    float depth = (10f - radius) * 0.25f;
                    float x = CENTER_X - depth;
                    float y = CENTER_Y - depth;
                    float alpha = edge == 0 || edge == RADII.length - 1 ? 0f : alphaMult;
                    GL11.glColor4f(1f, 1f, 1f, alpha);
                    GL11.glTexCoord2f((x + tx * radius) * u, (y + ty * radius) * v);
                    GL11.glVertex2f(left + (x + dx * radius) * scale, bottom + (y + dy * radius) * scale);
                }
            }
            GL11.glEnd();
        }
    }

    private void renderSparks(SpriteAPI spark, float x, float y, float scale, float cycle, float alphaMult) {
        spark.setColor(SPARK);
        spark.setSize(6f * scale, 2f * scale);
        for (int i = 0; i < 6; i++) {
            float age = (cycle - 0.4f - i * 0.04f) * 12f;
            if (age <= 0f || age >= 1f) continue;

            float side = i % 2 == 0 ? -1f : 1f;
            float velocityX = side * (9f + i % 3 * 2f);
            float velocityY = i % 5 * 3f - 2f;
            float dx = side * 8f + velocityX * age;
            float dy = -9f + velocityY * age - 10f * age * age;
            spark.setAngle((float) Math.toDegrees(Math.atan2(velocityY - 20f * age, velocityX)));
            spark.setAlphaMult(alphaMult * 0.7f * (1f - age * age));
            spark.renderAtCenter(x + dx * scale, y + dy * scale);
        }
    }
}
