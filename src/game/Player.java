package game;

// =========================================================
// 2. 플레이어 (핸드폰 화면 내부 기준 이동 + 점프)
// =========================================================
public class Player {
    public double x;
    public double y;
    public double vx;
    public double vy;
    private final int radius = 8;

    private boolean followMouse = true;
    public double targetMouseX;

    // 3000m / 6700m / 9000m 목표 고도에 맞춘 경쾌한 점프 물리
    private final double gravity = 1520.0;
    private final double jumpVelocity = -740.0;
    private final double moveSpeed = 350.0;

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
            vx = diff * 14.5;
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