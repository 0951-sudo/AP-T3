package world;

import audio.SoundEngine;
import game.Player;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.util.List;
import ui.BreakShard;

public class FragilePlatform extends Platform {
    public FragilePlatform(double x, double y, int width, int height) {
        super(PlatformType.FRAGILE, x, y, width, height);
    }

    @Override
    public void onLand(Player player, List<BreakShard> shards) {
        player.jump();
        destroyed = true;
        spawnBreakShards(shards, new Color(245, 165, 65));
        SoundEngine.playBreak();
    }

    @Override
    public void update(double dt, List<BreakShard> shards) {
    }

    @Override
    public void draw(Graphics2D g2, int offsetX, int offsetY, int cameraY) {
        if (destroyed) return;
        int drawX = offsetX + (int) Math.round(x);
        int drawY = offsetY + (int) Math.round(y - cameraY);
        drawSimpleRect(g2, drawX, drawY, new Color(155, 95, 38), new Color(255, 195, 95));

        g2.setColor(new Color(65, 35, 12));
        g2.setStroke(new BasicStroke(1.4f));
        int midX = drawX + width / 2;
        g2.drawLine(midX - 6, drawY + 2, midX + 2, drawY + height / 2);
        g2.drawLine(midX + 2, drawY + height / 2, midX - 4, drawY + height - 2);
        g2.drawLine(midX + 8, drawY + 2, midX + 2, drawY + height / 2);
    }
}