package mathequations;

import static java.lang.Math.abs;

public class Motions {
  public static int UpDown(int point, int range) {
    return abs(point%(range*2) - range);
  }
}
