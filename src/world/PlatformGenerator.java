package world;

import java.util.ArrayList;
import java.util.List;
import patrol.ProfessorType;

// =========================================================
// 3. 안전 경로 보장 간단한 네모 발판 생성기
// =========================================================
public class PlatformGenerator {
    private final int phoneScreenWidth;
    private final int usableLeft = 10;
    private final int usableRight;
    private final int platformWidth = 78;
    private final int platformHeight = 16;
    private double highestGeneratedY;

    public PlatformGenerator(int phoneScreenWidth) {
        this.phoneScreenWidth = phoneScreenWidth;
        this.usableRight = phoneScreenWidth - 28;
    }

    public void reset(double initialY) {
        this.highestGeneratedY = initialY;
    }

    public double getHighestGeneratedY() {
        return highestGeneratedY;
    }

    public double calculateDifficulty(double altitude) {
        return Math.min(1.0, Math.max(0.0, altitude / ProfessorType.MOON_JIYOUNG.targetAltitude));
    }

    public List<Platform> generateAbove(double targetTopY, double altitude, double maxJumpHeight) {
        List<Platform> created = new ArrayList<>();
        double difficulty = calculateDifficulty(altitude);

        int minGapY = (int) Math.round(48 + difficulty * 14);
        int maxSafeGapY = (int) Math.max(minGapY + 12, Math.min(maxJumpHeight * 0.72, 86 + difficulty * 28));

        double flightTime = Math.sqrt(2.0 * Math.max(45, maxSafeGapY) / 1520.0) * 1.45;
        double maxSafeDeltaX = Math.max(110.0, Math.min(220.0, 190.0 * flightTime * 2.1));

        double prevCenterX = phoneScreenWidth * 0.5;

        while (highestGeneratedY > targetTopY) {
            int gapY = minGapY + (int) (Math.random() * (maxSafeGapY - minGapY + 1));
            double nextY = highestGeneratedY - gapY;

            Platform safePlatform = createPlatformAt(
                    nextY,
                    prevCenterX,
                    maxSafeDeltaX,
                    difficulty,
                    true
            );
            created.add(safePlatform);
            prevCenterX = safePlatform.getX() + safePlatform.getWidth() * 0.5;

            int extraCount = (difficulty < 0.55)
                    ? (Math.random() < 0.70 ? 1 : 0)
                    : (Math.random() < 0.50 ? 1 : 0);

            for (int i = 0; i < extraCount; i++) {
                Platform extra = createPlatformAt(
                        nextY + ((Math.random() - 0.5) * 16),
                        prevCenterX,
                        usableRight - usableLeft,
                        difficulty,
                        false
                );
                if (!isOverlappingHorizontal(created, extra, nextY)) {
                    created.add(extra);
                }
            }

            highestGeneratedY = nextY;
        }

        return created;
    }

    private Platform createPlatformAt(
            double y,
            double anchorCenterX,
            double maxDeltaX,
            double difficulty,
            boolean isSafePath
    ) {
        double minX = usableLeft;
        double maxX = Math.max(minX + 8, usableRight - platformWidth);

        double x;
        if (isSafePath) {
            double low = Math.max(minX, anchorCenterX - maxDeltaX - platformWidth * 0.5);
            double high = Math.min(maxX, anchorCenterX + maxDeltaX - platformWidth * 0.5);
            if (low > high) {
                x = Math.max(minX, Math.min(maxX, anchorCenterX - platformWidth * 0.5));
            } else {
                x = low + Math.random() * (high - low);
            }
        } else {
            x = minX + Math.random() * (maxX - minX);
        }

        double fragileProb = (isSafePath ? 0.08 : 0.22) + difficulty * 0.14;
        double timedProb   = (isSafePath ? 0.08 : 0.20) + difficulty * 0.14;
        double roll = Math.random();

        if (roll < fragileProb) {
            return new FragilePlatform(x, y, platformWidth, platformHeight);
        } else if (roll < fragileProb + timedProb) {
            double duration = Math.max(1.5, 2.8 - difficulty * 0.8);
            return new TimedPlatform(x, y, platformWidth, platformHeight, duration);
        } else {
            return new NormalPlatform(x, y, platformWidth, platformHeight);
        }
    }

    private boolean isOverlappingHorizontal(List<Platform> list, Platform candidate, double rowY) {
        for (Platform other : list) {
            if (Math.abs(other.getY() - rowY) < 26) {
                boolean xOverlap = candidate.getX() < other.getX() + other.getWidth() + 10
                        && candidate.getX() + candidate.getWidth() + 10 > other.getX();
                if (xOverlap) return true;
            }
        }
        return false;
    }
}