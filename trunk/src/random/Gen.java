package random;

public class Gen {
  public static int range(int max) {
    return (int) (Math.random()*((double) max));
  }
  
  public static int range(int min, int max) {
    return min + (int) (Math.random()*((double) max));
  }
}
