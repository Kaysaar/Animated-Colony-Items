package kaysaar.data.scripts.campaign.econ.items;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.impl.items.GenericSpecialItemPlugin;
import com.fs.starfarer.api.graphics.SpriteAPI;
import kaysaar.data.scripts.campaign.econ.items.models.AlphaUtil;
import kaysaar.data.scripts.misc.AoTDMisc;

import java.awt.Color;

public class AnimatedSoilNanites extends GenericSpecialItemPlugin {
    private static final Color NANITES = new Color(175, 240, 145);

    @Override
    public void render(float x, float y, float w, float h, float alphaMult, float glowMult, SpecialItemRendererAPI renderer) {
        float centerX = x + w * 0.5f;
        float centerY = y + h * 0.5f;
        float scale = AoTDMisc.getItemIconScale(w, h);
        float cycle = AlphaUtil.getCycle(4800);
        SpriteAPI particle = Global.getSettings().getSprite("rendering", "particle_3");
        particle.setColor(NANITES);
        particle.setAdditiveBlend();
        SpriteAPI speck = Global.getSettings().getSprite("campaignEntities", "campaign_engine_glow");
        speck.setColor(NANITES);
        speck.setAdditiveBlend();
        speck.setSize(3.5f * scale, 3.5f * scale);
        renderSwarm(particle, speck, centerX - 6.5f * scale, centerY - 28f * scale, scale, cycle, alphaMult);
        renderSwarm(particle, speck, centerX + 12f * scale, centerY - 29f * scale, scale, cycle + 0.35f, alphaMult);
    }

    private void renderSwarm(SpriteAPI particle, SpriteAPI speck, float x, float y, float scale, float cycle, float alphaMult) {
        for (int i = 0; i < 5; i++) {
            float age = (cycle * (2 + i % 3) + i * 0.35f) % 1f;
            float brightness = (float) Math.sin(age * Math.PI);
            float dx = (i - 2f) * (1f + 2f * age) + (float) Math.sin(age * Math.PI * 2 + i);
            float dy = 2f - age * (3f + i % 3);
            float size = (5f + 3f * age) * scale;
            particle.setAlphaMult(alphaMult * brightness * 0.2f);
            particle.setSize(size, size);
            particle.renderAtCenter(x + dx * scale, y + dy * scale);
            speck.setAlphaMult(alphaMult * brightness * 0.65f);
            speck.renderAtCenter(x + dx * scale, y + dy * scale);
        }
    }
}
