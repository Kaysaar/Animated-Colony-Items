package kaysaar.data.scripts.campaign.econ.items;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.impl.items.GenericSpecialItemPlugin;
import com.fs.starfarer.api.graphics.SpriteAPI;
import com.fs.starfarer.api.util.Misc;
import kaysaar.data.scripts.campaign.econ.items.models.AlphaUtil;
import kaysaar.data.scripts.misc.AoTDMisc;
import org.lwjgl.util.vector.Vector2f;

import java.awt.Color;

public class AnimatedFullereneSpool extends GenericSpecialItemPlugin {
    private static final Color GLOW = new Color(15, 52, 122);
    private static final Color SHEEN = new Color(120, 176, 168);
    private static final Vector2f START = new Vector2f(-7f, 23f);
    private static final Vector2f LEFT = new Vector2f(1f, 29f);
    private static final Vector2f RIGHT = new Vector2f(23f, 17f);
    private static final Vector2f END = new Vector2f(25f, 4f);
    private static final int CYCLE_MILLIS = 2400;
    private static final int TRAVEL_MILLIS = 1400;
    private static final int WINDINGS = 6;
    private static final int STAGGER_MILLIS = 50;

    @Override
    public void render(float x, float y, float w, float h, float alphaMult, float glowMult, SpecialItemRendererAPI renderer) {
        float centerX = x + w * 0.5f;
        float centerY = y + h * 0.5f;
        float scale = AoTDMisc.getItemIconScale(w, h);
        int time = Math.round(AlphaUtil.getCycle(CYCLE_MILLIS) * CYCLE_MILLIS);
        SpriteAPI sheen = Global.getSettings().getSprite("campaignEntities", "campaign_engine_glow");
        sheen.setAdditiveBlend();

        for (int i = 0; i < WINDINGS; i++) {
            int elapsed = time - i * STAGGER_MILLIS;
            if (elapsed < 0 || elapsed >= TRAVEL_MILLIS) continue;

            float travel = (float) elapsed / TRAVEL_MILLIS;
            Vector2f from = Misc.bezierCubic(START, LEFT, RIGHT, END, travel - 0.15f);
            Vector2f to = Misc.bezierCubic(START, LEFT, RIGHT, END, travel + 0.15f);
            float length = Misc.getDistance(from, to);
            float dx = (from.x + to.x) * 0.5f - 2f * i - 0.4f * (to.y - from.y) / length;
            float dy = (from.y + to.y) * 0.5f - 2.5f * i + 0.4f * (to.x - from.x) / length;
            float px = centerX + dx * scale;
            float py = centerY + dy * scale;
            sheen.setAngle(Misc.getAngleInDegreesStrict(from, to));
            sheen.setAlphaMult(alphaMult * Math.min(1f, 6f * Math.min(travel, 1f - travel)));
            sheen.setColor(GLOW);
            sheen.setSize(length * scale * 1.3f, 5f * scale);
            sheen.renderAtCenter(px, py);
            sheen.setColor(SHEEN);
            sheen.setSize(length * scale, 2f * scale);
            sheen.renderAtCenter(px, py);
        }
    }
}
