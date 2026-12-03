package game;

public class Player {
    private double x;
    private double y;
    private double vx;
    private double vy;
    private final int radius = 8;

    private boolean followMouse = true;
    private double targetMouseX;

    private final double gravity = 1480.0;
    private final double jumpVelocity = -630.0;
    private final double moveSpeed = 330.0;

    public Player(double startX, double startY) {
        this.x = startX;
        this.y = startY;
        this.targetMouseX = startX;
        this.vy = jumpVelocity;
    }

    public void setMouseX(double phoneLocalMouseX) {
        this.targetMouseX = phoneLocalMouseX;
        this.followMouse = true;
    }

    public void setKeyboardMode() {
        this.followMouse = false;
    }

    public void jump() {
        this.vy = jumpVelocity;
    }

    public void resetState(double startX, double startY) {
        this.x = startX;
        this.y = startY;
        this.vx = 0.0;
        this.targetMouseX = startX;
        this.followMouse = true;
        jump();
    }

    public void setY(double y) {
        this.y = y;
    }

    public double getMaxJumpHeight() {
        return (jumpVelocity * jumpVelocity) / (2.0 * gravity);
    }

    public void update(double dt, boolean moveLeft, boolean moveRight, int phoneScreenWidth) {
        if (moveLeft || moveRight) {
            followMouse = false;
            double dir = 0;
            if (moveLeft) dir -= 1;
            if (moveRight) dir += 1;
            vx = dir * moveSpeed;
            x += vx * dt;
        } else if (followMouse) {
            double diff = targetMouseX - x;
            vx = diff * 14.0;
            x += vx * dt;
        } else {
            vx = 0;
        }

        double minX = radius + 8;
        double maxX = phoneScreenWidth - radius - 26;
        if (x < minX) x = minX;
        if (x > maxX) x = maxX;

        vy += gravity * dt;
        y += vy * dt;
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public double getVy() { return vy; }
    public int getRadius() { return radius; }
}