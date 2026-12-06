package patrol;
public class Professor {
    private final String name ;
    private final long minInterval ;
    private final long maxInterval ;
    private final long warningTime ;
    private final long lookingTime ;
    public static final Professor EASY = new Professor("김용만 교수님", 6000, 10000, 1500, 2000) ;
    public static final Professor MEDIUM = new Professor("김연준 교수님", 4000, 8000, 1000, 2500) ;
    public static final Professor HARD = new Professor("문지영 교수님", 2500, 5000, 700, 3000) ;
    public static final Professor[] ALL = {EASY, MEDIUM, HARD} ;
    public Professor(String name, long minInterval, long maxInterval, long warningTime, long lookingTime) {
        if (minInterval > maxInterval) { throw new IllegalArgumentException(name + ": 최소 간격이 최대 간격보다 큽니다."); }
        this.name = name ; this.minInterval = minInterval ;
        this.maxInterval = maxInterval ; this.warningTime = warningTime ; this.lookingTime = lookingTime ;
    }
    public String getName() {return name ;}
    public long getMinInterval() { return minInterval ;}
    public long getMaxInterval() { return maxInterval ;}
    public long getWarningTime() { return warningTime ;}
    public long getLookingTime() { return lookingTime ;}
}
