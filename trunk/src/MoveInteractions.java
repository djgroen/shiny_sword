
/*
 * Base move interactions for non-player entities on the walkabout map.
 */

import java.awt.event.KeyEvent;
import java.util.Vector;

public class MoveInteractions {  
    
  public static boolean disabled = false;

  // public static boolean prompting = false;
  private static String mode = "";

  private static String movestring = "";

  public static String getMode() {
    return mode;
  }

  public static void setMode(String m) {
    mode = m;
  }

  public static Vector<String> text;
  public static Vector<String> dtext; // displayed text (without ~-based
                                      // operations)).
  public static Vector<String> next; // next event id.

  /** Handling of directionals **/
  /*
   * Value overview of directionals:
   * 
   * 0 not moving up 1 moving up, and the corresponding arrow key is still being
   * pressed. 2 moving up, but the key has been released. 3 arrow key has been
   * pressed, but other movement directions override this one
   */

  public static int up = 0;
  public static int down = 0;
  public static int left = 0;
  public static int right = 0;

  /* equals 1 if particular button was once pressed and not released yet. */
  public static int opup = 0;
  public static int opdown = 0;
  public static int opleft = 0;
  public static int opright = 0;

  public static boolean IsWalking() {
    if (up == 1 || down == 1 || left == 1 || right == 1) {
      return true;
    }
    return false;
  }

  public static void Reset() {
    up = 0;
    down = 0;
    left = 0;
    right = 0;
    opup = 0;
    opdown = 0;
    opleft = 0;
    opright = 0;
  }

  private static void WalkLeft(boolean movestring) {
    left = 1;
    if (!movestring) {
      left = 3;
    }
    opleft = 1;
    right = 0;
    Buffer.Player().s.f = 6 + Buffer.anim_toggle;
  }

  private static void WalkRight(boolean movestring) {
    right = 1;
    if (!movestring) {
      right = 3;
    }
    opright = 1;
    left = 0;
    Buffer.Player().s.f = 2 + Buffer.anim_toggle;
  }

  private static void WalkUp(boolean movestring) {
    up = 1;
    if (!movestring) {
      up = 3;
    }
    opup = 1;
    down = 0;
    Buffer.Player().s.f = 0 + Buffer.anim_toggle;
  }

  private static void WalkDown(boolean movestring) {
    down = 1;
    if (!movestring) {
      down = 3;
    }
    opdown = 1;
    up = 0;
    Buffer.Player().s.f = 4 + Buffer.anim_toggle;
  }

  public static String ProcessMoveString() {
    if (movestring.equals("")) {
      return "";
    }
    if (movestring.charAt(0) == 'r') {
      WalkRight(true);
    }
    if (movestring.charAt(0) == 'l') {
      WalkLeft(true);
    }
    if (movestring.charAt(0) == 'u') {
      WalkUp(true);
    }
    if (movestring.charAt(0) == 'd') {
      WalkDown(true);
    }
    return movestring.substring(1);
  }

  public static void SetMoveString(String m) {
    movestring = m;
  }

  public static boolean MoveStringIsActive() {
    if (movestring.length() > 0) {
      return true;
    }
    return false;
  }
}


