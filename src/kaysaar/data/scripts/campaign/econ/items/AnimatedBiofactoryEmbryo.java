package kaysaar.data.scripts.campaign.econ.items;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.impl.items.GenericSpecialItemPlugin;
import com.fs.starfarer.api.graphics.SpriteAPI;
import kaysaar.data.scripts.campaign.econ.items.models.AlphaUtil;
import kaysaar.data.scripts.misc.AoTDMisc;
import org.lwjgl.opengl.GL11;

import java.awt.Color;

public class AnimatedBiofactoryEmbryo extends GenericSpecialItemPlugin {
    private static final Color PULSE = new Color(255, 95, 65);
    private static final Color FLUID = new Color(145, 15, 17);
    private static final Color FLECK = new Color(255, 140, 70);

    @Override
    public void render(float x, float y, float w, float h, float alphaMult, float glowMult, SpecialItemRendererAPI renderer) {
        float centerX = x + w * 0.5f;
        float centerY = y + h * 0.5f;
        float scale = AoTDMisc.getItemIconScale(w, h);
        float cycle = AlphaUtil.getCycle(1200);
        float beat = getContraction(cycle);
        float follow = getContraction(cycle - 0.05f);
        if (getSpec() != null && alphaMult > 0f && (beat != 0f || follow != 0f)) {
            renderHeartbeat(centerX, centerY, scale, alphaMult, beat, follow);
        }

        SpriteAPI fluid = Global.getSettings().getSprite("campaignEntities", "campaign_engine_glow");
        fluid.setNormalBlend();
        float flow = AlphaUtil.getCycle(4800);
        for (int i = 0; i < 2; i++) {
            float age = flow + i * 0.5f;
            renderFluid(fluid, centerX - 25f * scale, centerY - 16f * scale, scale, age % 1f, 0f, 29f, alphaMult);
            renderFluid(fluid, centerX - 6f * scale, centerY - 16f * scale, scale, (age + 0.3f) % 1f, 12f, 16f, alphaMult);
        }
        renderFluid(fluid, centerX - 4f * scale, centerY - 4f * scale, scale, (flow * 2f + 0.1f) % 1f, 0f, 14f, alphaMult);

        SpriteAPI embryo = Global.getSettings().getSprite("rendering", "biofactory_heartbeat");
        embryo.setColor(PULSE);
        embryo.setAdditiveBlend();
        embryo.setAlphaMult(alphaMult * (0.15f + 0.2f * follow));
        embryo.setSize(80f * scale, 80f * scale);
        embryo.renderAtCenter(centerX, centerY);
    }

    private float getContraction(float cycle) {
        float squeeze = AlphaUtil.getPulse(cycle, 0.15f, 0.1f);
        float rebound = AlphaUtil.getPulse(cycle, 0.35f, 0.1f);
        float refill = AlphaUtil.getPulse(cycle, 0.6f, 0.3f);
        return (squeeze + 0.65f * rebound - 0.15f * refill) * 0.15f;
    }

    private void renderHeartbeat(float centerX, float centerY, float scale, float alphaMult, float beat, float follow) {
        SpriteAPI icon = Global.getSettings().getSprite(getSpec().getIconName());
        float u = icon.getTextureWidth() / 80f;
        float v = icon.getTextureHeight() / 80f;
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_TEXTURE_BIT | GL11.GL_CURRENT_BIT);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        icon.bindTexture();

        float opacity = alphaMult * Math.min(1f, 10f * Math.max(Math.abs(beat), Math.abs(follow)));
        for (int row = -4; row < 4; row++) {
            GL11.glBegin(GL11.GL_TRIANGLE_STRIP);
            for (int column = -4; column <= 4; column++) {
                float across = column / 4f;
                float contraction = beat + (follow - beat) * (across + 1f) * 0.5f;
                float dx = column * 5f;
                float horizontal = 1f - across * across * across * across;
                for (int edge = 1; edge >= 0; edge--) {
                    float height = (row + edge) / 4f;
                    float dy = (row + edge) * 4f;
                    float weight = horizontal * (1f - height * height * height * height);
                    float amount = contraction * weight;
                    float x = dx - (0.3f * dx + 0.1f * dy) * amount;
                    float y = dy + (1f - 0.3f * dy + 0.1f * dx) * amount;
                    GL11.glColor4f(1f, 1f, 1f, opacity * Math.min(1f, weight * 2f));
                    GL11.glTexCoord2f((32f + dx) * u, (40f + dy) * v);
                    GL11.glVertex2f(centerX + (x - 8f) * scale, centerY + y * scale);
                }
            }
            GL11.glEnd();
        }
        GL11.glPopAttrib();
    }

    private void renderFluid(SpriteAPI fluid, float x, float y, float scale, float age, float dx, float dy, float alphaMult) {
        float drift = (float) Math.sin(age * Math.PI * 3);
        float size = (8.5f + 2f * age) * scale;
        float alpha = alphaMult * Math.min(0.95f, 4f * Math.min(age, 1f - age));
        float px = x + (dx * age + drift) * scale;
        float py = y + dy * age * scale;
        fluid.setColor(FLUID);
        fluid.setSize(size * 1.1f, size * 1.3f);
        fluid.setAlphaMult(alpha * 0.75f);
        fluid.renderAtCenter(px + size * 0.05f, py - size * 0.1f);
        fluid.setColor(FLECK);
        fluid.setSize(size * 0.65f, size * 0.65f);
        fluid.setAlphaMult(alpha);
        fluid.renderAtCenter(px - size * 0.05f, py + size * 0.1f);
    }
}
