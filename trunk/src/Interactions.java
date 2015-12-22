import java.awt.event.KeyEvent;
import java.util.Vector;

public class Interactions {

  //public static boolean prompting = false;
  private static String mode = "";
  public static String getMode() {
    return mode;
  }
  
  public static void setMode(String m) {
    mode = m;
  }
  
  public static Vector<String> text;
  public static Vector<String> dtext; //displayed text (without ~-based operations)).
  public static Vector<String> next; //next event id.
  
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
    if(up == 1 || down == 1 || left == 1 || right == 1) {
      return true;
    }
    return false;
  }
  
  public static void Reset() {
    up = 0; down = 0; left = 0; right = 0;
    opup = 0; opdown = 0; opleft = 0; opright = 0;
  }
  
  
  public static void WalkAroundKeyPress(KeyEvent e) {
    /* key becomes "VK_<something>" */
    int key = e.getKeyCode();
    
    boolean walking = IsWalking();
    
    /* Simple: change facing of sprite. */
    if (key == KeyEvent.VK_F) {
      Buffer.Player().s.f = (Buffer.Player().s.f + 2) % 8;
    }
    
    
    /* Overland walking controls */
    if (key == KeyEvent.VK_UP && !walking) {
      /*
       * "up != 1" prevents from queueing movement while the sprite is already
       * moving in the corresponding direction
       */
      up = 3;
      opup = 1;
      down = 0;
      Buffer.Player().s.f = 0 + Buffer.anim_toggle;
    } else if (key == KeyEvent.VK_DOWN && !walking) {
      down = 3;
      opdown = 1;
      up = 0;
      Buffer.Player().s.f = 4 + Buffer.anim_toggle;
    } else if (key == KeyEvent.VK_LEFT && !walking) {
      left = 3;
      opleft = 1;
      right = 0;
      Buffer.Player().s.f = 6 + Buffer.anim_toggle;
    } else if (key == KeyEvent.VK_RIGHT && !walking) {
      right = 3;
      opright = 1;
      left = 0;
      Buffer.Player().s.f = 2 + Buffer.anim_toggle;
    } 
    //else if (key == e.VK_N) {
    //  SwitchMap(Buffer.nextMap);
    //}
  }
  
  public static void WalkAroundKeyRelease(KeyEvent e) {
    /* key becomes "VK_<something>" */
    int key = e.getKeyCode();

    //Releasing the arrow keys stops any future movement in that direction,
    //but finishes the current move to the next tile

    if(key == KeyEvent.VK_UP) {
      up = 2;
      opup = 0;
      if     (opdown  == 1) { Buffer.Player().s.f = 4 + Buffer.anim_toggle; down = 1; up    = 0; }
      else if(opright == 1) { left = 0; right = 3; }
      else if(opleft  == 1) { left = 3; right = 0; }
    }

    if(key == KeyEvent.VK_DOWN) {
      down = 2;
      opdown = 0;
      if     (opup    == 1) { Buffer.Player().s.f = 0 + Buffer.anim_toggle; down = 0; up = 1; }
      else if(opright == 1) { left = 0; right = 3; }
      else if(opleft  == 1) { left = 3; right = 0; }
    }

    if(key == KeyEvent.VK_LEFT) {
      left = 2;
      opleft = 0;
      if     (opright == 1) { left = 0; right = 1; Buffer.Player().s.f = 2 + Buffer.anim_toggle; }
      else if(opup    == 1) { down = 0; up    = 3; }
      else if(opdown  == 1) { down = 3; up    = 0; }
    }

    if(key == KeyEvent.VK_RIGHT) {
      right = 2;
      opright = 0;
      if     (opleft  == 1) { left = 1; right = 0; Buffer.Player().s.f = 6 + Buffer.anim_toggle; }
      else if(opup    == 1) { down = 0; up    = 3; }
      else if(opdown  == 1) { down = 3; up    = 0; }
    }
  }
}
