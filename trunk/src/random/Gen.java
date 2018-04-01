package random;

import static java.lang.Math.random;

public class Gen {
  public static int range(int max) {
    return (int) (random()*((double) max));
  }
  
  public static int range(int min, int max) {
    return min + (int) (random()*((double) max));
  }
}
