package world;

import audio.SoundEngine;
import game.Player;
import java.awt.Color;
import java.awt.Graphics2D;
import java.util.List;
import ui.BreakShard;

public class NormalPlatform extends Platform {
    public NormalPlatform(double x, double y, int width, int height) {
        super(PlatformType.NORMAL, x, y, width, height);
    }

    @Override
    public void onLand(Player player, List<BreakShard> shards) {
        player.jump();
        SoundEngine.playJump();
    }

    @Override
    public void update(double dt, List<BreakShard> shards) {
    }

    @Override
    public void draw(Graphics2D g2, int offsetX, int offsetY, int cameraY) {
        if (destroyed) return;
        int drawX = offsetX + (int) Math.round(x);
        int drawY = offsetY + (int) Math.round(y - cameraY);
        drawSimpleRect(g2, drawX, drawY, new Color(25, 145, 82), new Color(115, 255, 175));
    }
}