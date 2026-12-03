package world;

import audio.SoundEngine;
import game.Player;
import java.awt.Color;
import java.awt.Graphics2D;
import java.util.List;
import ui.BreakShard;

public class TimedPlatform extends Platform {
    private final double maxDuration;
    private double remainingTime;
    private boolean triggered = false;

    public TimedPlatform(double x, double y, int width, int height, double durationSec) {
        super(PlatformType.TIMED, x, y, width, height);
        this.maxDuration = Math.max(1.0, durationSec);
        this.remainingTime = this.maxDuration;
    }

    @Override
    public void onLand(Player player, List<BreakShard> shards) {
        player.jump();
        triggered = true;
        SoundEngine.playJump();
    }

    @Override
    public void update(double dt, List<BreakShard> shards) {
        if (destroyed || !triggered) return;
        remainingTime -= dt;
        if (remainingTime <= 0) {
            destroyed = true;
            spawnBreakShards(shards, new Color(235, 95, 95));
            SoundEngine.playBreak();
        }
    }

    @Override
    public void draw(Graphics2D g2, int offsetX, int offsetY, int cameraY) {
        if (destroyed) return;
        int drawX = offsetX + (int) Math.round(x);
        int drawY = offsetY + (int) Math.round(y - cameraY);

        boolean blinkHide = triggered && remainingTime < 0.6 && (((int) (remainingTime * 20)) % 2 == 0);
        Color fill = triggered ? new Color(165, 55, 60) : new Color(35, 115, 130);
        Color border = triggered ? new Color(255, 125, 125) : new Color(125, 235, 245);

        if (!blinkHide) {
            drawSimpleRect(g2, drawX, drawY, fill, border);
        } else {
            g2.setColor(border);
            g2.drawRect(drawX, drawY, width, height);
        }

        double ratio = Math.max(0.0, remainingTime / maxDuration);
        int barWidth = (int) Math.round((width - 4) * ratio);
        g2.setColor(Color.WHITE);
        g2.fillRect(drawX + 2, drawY + height - 4, barWidth, 2);
    }
}