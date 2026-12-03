package world;

import game.Player;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.List;
import ui.BreakShard;

public interface Collidable {
    Rectangle getBounds();
    boolean isDestroyed();
    void onLand(Player player, List<BreakShard> shards);
    void update(double dt, List<BreakShard> shards);
    void draw(Graphics2D g2, int offsetX, int offsetY, int cameraY);
}