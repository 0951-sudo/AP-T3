package world;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.List;
import ui.BreakShard;

public abstract class Platform implements Collidable {
    protected final PlatformType type;
    protected double x;
    protected double y;
    protected final int width;
    protected final int height;
    protected boolean destroyed = false;

    protected Platform(PlatformType type, double x, double y, int width, int height) {
        this.type = type;
        this.x = x;
        this.y = y;
        this.width = Math.max(46, width);
        this.height = Math.max(14, height);
    }

    @Override
    public Rectangle getBounds() {
        return new Rectangle((int) Math.round(x), (int) Math.round(y), width, height);
    }

    @Override
    public boolean isDestroyed() {
        return destroyed;
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public PlatformType getType() { return type; }

    protected void spawnBreakShards(List<BreakShard> shards, Color shardColor) {
        if (shards == null) return;
        int cols = 6;
        int shardSize = Math.max(5, Math.min(9, width / cols));
        for (int i = 0; i < cols; i++) {
            double sx = x + (width * (i + 0.5)) / cols - shardSize / 2.0;
            double sy = y + height / 2.0 - shardSize / 2.0;
            double vx = ((i - (cols - 1) / 2.0) * 55.0) + (Math.random() - 0.5) * 45.0;
            double vy = -120.0 - Math.random() * 140.0;
            shards.add(new BreakShard(sx, sy, vx, vy, shardSize, shardColor));
        }
    }

    protected void drawSimpleRect(Graphics2D g2, int drawX, int drawY, Color fillColor, Color borderColor) {
        g2.setColor(fillColor);
        g2.fillRect(drawX, drawY, width, height);
        g2.setColor(borderColor);
        g2.setStroke(new BasicStroke(1.6f));
        g2.drawRect(drawX, drawY, width, height);
    }
}