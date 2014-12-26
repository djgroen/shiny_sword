package mathequations;

import java.lang.Math.*;

public class Motions {
  public static int UpDown(int point, int range) {
    return Math.abs(point%(range*2) - range);
  }
}
