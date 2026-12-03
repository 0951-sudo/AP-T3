package ui;

import java.awt.Color;
import java.awt.Graphics2D;

public class BreakShard {
    double x;
    double y;
    double vx;
    double vy;
    int size;
    Color color;
    double life;
    final double maxLife = 0.55;

    public BreakShard(double x, double y, double vx, double vy, int size, Color color) {
        this.x = x;
        this.y = y;
        this.vx = vx;
        this.vy = vy;
        this.size = size;
        this.color = color;
        this.life = maxLife;
    }

    public void update(double dt) {
        life -= dt;
        vy += 980.0 * dt;
        x += vx * dt;
        y += vy * dt;
    }

    public boolean isExpired() {
        return life <= 0.0;
    }

    public void draw(Graphics2D g2, int offsetX, int offsetY, int cameraY) {
        if (isExpired()) return;
        float alpha = (float) Math.max(0.0, Math.min(1.0, life / maxLife));
        int drawX = offsetX + (int) Math.round(x);
        int drawY = offsetY + (int) Math.round(y - cameraY);

        g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), (int) (alpha * 235)));
        g2.fillRect(drawX, drawY, size, size);
        g2.setColor(new Color(255, 255, 255, (int) (alpha * 140)));
        g2.drawRect(drawX, drawY, size, size);
    }
}