package kaysaar.data.scripts.campaign.econ.items;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.impl.items.GenericSpecialItemPlugin;
import com.fs.starfarer.api.graphics.SpriteAPI;
import kaysaar.data.scripts.campaign.econ.items.models.AlphaUtil;
import kaysaar.data.scripts.misc.AoTDMisc;

import java.awt.Color;

public class AnimatedCombatDrone extends GenericSpecialItemPlugin {
    private static final Color HEAT = new Color(255, 100, 30);
    private static final Color ARC = new Color(145, 215, 255);
    private static final Color SPARK = new Color(255, 195, 80);
    private static final Color SENSOR = new Color(255, 32, 15);
    private static final Color READY = new Color(105, 255, 90);

    @Override
    public void render(float x, float y, float w, float h, float alphaMult, float glowMult, SpecialItemRendererAPI renderer) {
        float scale = AoTDMisc.getItemIconScale(w, h);
        if (scale <= 0f || alphaMult <= 0f) return;

        float centerX = x + w * 0.5f;
        float centerY = y + h * 0.5f;
        float cycle = AlphaUtil.getCycle(3000);
        float heat = AlphaUtil.getPulse(cycle, 0.15f, 0.15f) + AlphaUtil.getPulse(cycle, 0.45f, 0.15f);
        float power = Math.min(1f, 3f * AlphaUtil.getPulse(cycle, 0.8f, 0.2f));

        SpriteAPI chamber = Global.getSettings().getSprite("rendering", "combat_1");
        chamber.setSize(80f * scale, 80f * scale);
        chamber.setColor(HEAT);
        chamber.setAdditiveBlend();
        chamber.setAlphaMult(alphaMult * (0.15f + 0.6f * heat));
        chamber.renderAtCenter(centerX, centerY);

        SpriteAPI glow = Global.getSettings().getSprite("campaignEntities", "campaign_engine_glow");
        glow.setAdditiveBlend();
        glow.setAngle(0f);
        glow.setColor(power > 0f ? READY : SPARK);
        glow.setSize(8f * scale, 8f * scale);
        glow.setAlphaMult(alphaMult * Math.max(heat, power));
        glow.renderAtCenter(centerX - (power > 0f ? 19.5f : 22.5f) * scale, centerY - 17.5f * scale);

        renderWeld(glow, centerX, centerY, scale, cycle / 0.3f, true, alphaMult);
        renderWeld(glow, centerX, centerY, scale, (cycle - 0.3f) / 0.3f, false, alphaMult);
        if (power <= 0f) return;

        float sensorX = centerX + (9.5f + 4f * AlphaUtil.getPulse(cycle, 0.7f, 0.2f)) * scale;
        SpriteAPI sensor = Global.getSettings().getSprite("rendering", "combat_2");
        sensor.setSize(80f * scale, 80f * scale);
        sensor.setAdditiveBlend();
        sensor.setColor(SENSOR);
        sensor.setAlphaMult(alphaMult * power);
        sensor.renderAtCenter(sensorX - 13.5f * scale, centerY + 5f * scale);

        glow.setColor(SENSOR);
        glow.setAlphaMult(alphaMult * power);
        glow.setSize(22f * scale, 3f * scale);
        glow.renderAtCenter(sensorX, centerY);
        glow.setColor(SPARK);
        glow.setSize(6f * scale, 4f * scale);
        glow.renderAtCenter(sensorX, centerY);
    }

    private float getSeamHeight(float progress, boolean upper) {
        float curve = progress * (1f - progress);
        return upper ? 10f - 3f * progress + 14f * curve : -5f + 5f * progress - 10f * curve;
    }

    private void renderWeld(SpriteAPI glow, float x, float y, float scale, float progress, boolean upper, float alphaMult) {
        if (progress <= 0f || progress >= 1.2f) return;

        float start = upper ? 4f : 15f;
        float travel = upper ? 13f : -12f;
        if (progress < 1f) {
            float px = start + travel * progress;
            float py = getSeamHeight(progress, upper);
            float dx = px - (upper ? 4f : 8f);
            float dy = py - (upper ? 21f : -13f);
            float strength = Math.min(1f, 8f * Math.min(progress, 1f - progress));
            float flicker = 0.85f + 0.15f * (float) Math.sin(progress * Math.PI * 14);
            glow.setColor(ARC);
            glow.setAlphaMult(alphaMult * strength * flicker);
            glow.setAngle((float) Math.toDegrees(Math.atan2(dy, dx)));
            glow.setSize(2f * (float) Math.sqrt(dx * dx + dy * dy) * scale, 2.5f * scale);
            glow.renderAtCenter(x + (px - dx * 0.5f) * scale, y + (py - dy * 0.5f) * scale);
            glow.setAngle(0f);
            glow.setSize(11f * scale, 11f * scale);
            glow.renderAtCenter(x + px * scale, y + py * scale);
            glow.setColor(Color.WHITE);
            glow.setSize(8f * scale, 4f * scale);
            glow.renderAtCenter(x + px * scale, y + py * scale);
        }

        glow.setColor(SPARK);
        glow.setSize(6f * scale, 2f * scale);
        for (int i = 0; i < 17; i++) {
            float launch = 0.1f + i * 0.05f;
            float age = (progress - launch) * 4f;
            if (age <= 0f || age >= 1f) continue;

            float vx = (i * 3 % 7 - 3) * 2f;
            float vy = upper ? 16f + i % 4 * 3f : 2f + i % 4 * 2f;
            if (i % 3 == 1) vy = upper ? -4f : 20f;
            float px = start + travel * launch + vx * age;
            float py = getSeamHeight(launch, upper) + vy * age - 12f * age * age;
            glow.setAngle((float) Math.toDegrees(Math.atan2(vy - 24f * age, vx)));
            glow.setAlphaMult(alphaMult * (1f - age * age));
            glow.renderAtCenter(x + px * scale, y + py * scale);
        }
        glow.setAngle(0f);
    }
}
