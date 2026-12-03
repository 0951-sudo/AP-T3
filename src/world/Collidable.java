package world;

import game.Player;
import java.awt.*;
import java.util.List;
import ui.BreakShard;

// =========================================================
// 1. 간단한 네모 발판 & 깨짐 파편 연출
// =========================================================
public interface Collidable {
    Rectangle getBounds();
    boolean isDestroyed();
    void onLand(Player player, List<BreakShard> shards);
    void update(double dt, List<BreakShard> shards);
    void draw(Graphics2D g2, int offsetX, int offsetY, int cameraY);
}