import java.awt.event.KeyEvent;
import java.util.Vector;

public class Interactions {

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

  private static void OpenChest(int tx, int ty) {
    int closed_chest_tile = 34;
    int open_chest_tile = 35;
    if (Buffer.getCurMap().getValue(tx, ty, 1) == closed_chest_tile) {

      Buffer.getCurMap().setValue(tx, ty, 1, open_chest_tile);

      int gold = 10;
      Buffer.gold += gold;
      interface_elements.Notification
          .Add("<Player> opens the chest, and gains " + gold + " gold.");
    }
  }

  private static void Jump(int tx, int ty, int dest_x, int dest_y) {
    if (Buffer.Player().s.style.contains("Hunter")
        || Buffer.Player().s.style.contains("Striker")) {
      if (Stats.getLE(Buffer.getCurMap().getLE(tx, ty)).equals("Water")) {
        if (!Stats.getLE(Buffer.getCurMap().getLE(dest_x, dest_y)).equals(
            "Water")) {
          if (Buffer.getCurMap().getValue(dest_x, dest_y, 3) == 0) {
            Buffer.Player().s.x = dest_x * Buffer.tilesize;
            Buffer.Player().s.y = dest_y * Buffer.tilesize;
            interface_elements.Notification.Add(Buffer.Player().s.name+" jumped.");
          }
        }
      }
    }
  }

  private static void QuenchFire(int tx, int ty) {
    if (Buffer.Player().s.element.contains("Water")
        || Buffer.Player().s.element.contains("Frost")) {
      int burning_fire_tile[] = { 355, 356 };
      int ash_tile = 375;

      for (int i = 0; i < burning_fire_tile.length; i++) {
        if (Buffer.getCurMap().getValue(tx, ty, 1) == burning_fire_tile[i]) {

          Buffer.getCurMap().setValue(tx, ty, 1, ash_tile);
          Buffer.getCurMap().setValue(tx, ty, 3, 0);

          interface_elements.Notification.Add("Fire quenched.");
        }
        if (Buffer.getCurMap().getValue(tx, ty, 2) == burning_fire_tile[i]) {
          Buffer.getCurMap().setValue(tx, ty, 2, 0);
          Buffer.getCurMap().setValue(tx, ty, 1, ash_tile);
          Buffer.getCurMap().setValue(tx, ty, 3, 0);

          interface_elements.Notification.Add("Fire quenched.");
        }
      }
    }
  }

  private static void OpenBarrel(int tx, int ty) {
    if (Buffer.Player().s.weptype.contains("Light")) {
      int closed_barrel_tile = 103;
      int open_barrel_tile = 374;
      if (Buffer.getCurMap().getValue(tx, ty, 1) == closed_barrel_tile) {

        Buffer.getCurMap().setValue(tx, ty, 1, open_barrel_tile);

        int gold = 5;
        Buffer.gold += gold;
        interface_elements.Notification
            .Add(Buffer.Player().s.name+" opens the barrel, and gains " + gold + " gold.");
      }
    }
  }

  private static void MineStone(int tx, int ty) {
    if (Buffer.Player().s.element.contains("Rock") || Buffer.Player().s.element.contains("Mundane") || Buffer.Player().s.weptype.contains("Pick")) {
      int stone_tile = 440;

      // If choppable.
      if (Buffer.getCurMap().getValue(tx, ty, 1) == stone_tile) {
        // remove stone
        Buffer.getCurMap().setValue(tx, ty, 1, 0);
        Buffer.getCurMap().setValue(tx, ty, 5, 0);

        int stone = 1;
        Buffer.stone += stone;
        interface_elements.Notification.Add("The mined rock provides " + stone
            + " pieces of stone.");
      }
    }
  }
  
  private static void Chop(int tx, int ty) {
    if (Buffer.Player().s.weptype.contains("Axe")) {
      int trunk_tile = 44;
      int top_tile = 45;

      // If choppable.
      if (Buffer.getCurMap().getValue(tx, ty, 1) == trunk_tile) {
        // remove tree base
        Buffer.getCurMap().setValue(tx, ty, 1, 0);
        Buffer.getCurMap().setValue(tx, ty, 3, 0);

        // remove tree top
        if (Buffer.getCurMap().getValue(tx, ty - 1, 2) == top_tile) {
          Buffer.getCurMap().setValue(tx, ty - 1, 2, 0);
        } else if (Buffer.getCurMap().getValue(tx, ty - 1, 6) == top_tile) {
          Buffer.getCurMap().setValue(tx, ty - 1, 6, 0);
        }
        int wood = 1;
        Buffer.wood += wood;
        interface_elements.Notification.Add("The chopped tree provides " + wood
            + " pieces of wood.");
      }
    }
  }

  private static void UseWalkAboutAbility() {
    int ex = Buffer.Player().s.x / Buffer.tilesize;
    int ey = Buffer.Player().s.y / Buffer.tilesize;
    int facing = Buffer.Player().s.f / 2;

    int tx = ex;
    int ty = ey;
    int dest_x = ex;
    int dest_y = ey;

    if (facing == 0) {
      ty -= 1;
      dest_y -= 2;
    } else if (facing == 1) {
      tx += 1;
      dest_x += 2;
    } else if (facing == 2) {
      ty += 1;
      dest_y += 2;
    } else {
      tx -= 1;
      dest_x -= 2;
    }

    System.out.println("Checking tile: " + tx + "," + ty + ","
        + Buffer.getCurMap().getValue(tx, ty, 1) + ","
        + Stats.getLE(Buffer.getCurMap().getLE(tx, ty)));
    System.out.println("Checking dest tile: " + dest_x + "," + dest_y + ","
        + Buffer.getCurMap().getValue(dest_x, dest_y, 1) + ","
        + Stats.getLE(Buffer.getCurMap().getLE(dest_x, dest_y)));

    /*
     * MAP LAYERS: (bottom) 0,1,<entity>,2,6 (top) 3 = obstacles, 4 = zones, 5 =
     * entities/empty, 7 = spot layer
     */

    Chop(tx, ty);
    OpenChest(tx, ty);
    OpenBarrel(tx, ty);
    QuenchFire(tx, ty);
    Jump(tx, ty, dest_x, dest_y);
    MineStone(tx, ty);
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

  public static void WalkAroundKeyPress(KeyEvent e) {
    if (MoveStringIsActive()) {
      return;
    }
    if (!disabled) {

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
        WalkUp(false);
      } else if (key == KeyEvent.VK_DOWN && !walking) {
        WalkDown(false);
      } else if (key == KeyEvent.VK_LEFT && !walking) {
        WalkLeft(false);
      } else if (key == KeyEvent.VK_RIGHT && !walking) {
        WalkRight(false);
      } else if (key == KeyEvent.VK_W && !walking) {
        UseWalkAboutAbility();
      }
    }
  }

  public static void WalkAroundKeyRelease(KeyEvent e) {
    /* key becomes "VK_<something>" */
    int key = e.getKeyCode();

    // Releasing the arrow keys stops any future movement in that direction,
    // but finishes the current move to the next tile

    if (key == KeyEvent.VK_UP) {
      up = 2;
      opup = 0;
      if (opdown == 1) {
        Buffer.Player().s.f = 4 + Buffer.anim_toggle;
        down = 1;
        up = 0;
      } else if (opright == 1) {
        left = 0;
        right = 3;
      } else if (opleft == 1) {
        left = 3;
        right = 0;
      }
    }

    if (key == KeyEvent.VK_DOWN) {
      down = 2;
      opdown = 0;
      if (opup == 1) {
        Buffer.Player().s.f = 0 + Buffer.anim_toggle;
        down = 0;
        up = 1;
      } else if (opright == 1) {
        left = 0;
        right = 3;
      } else if (opleft == 1) {
        left = 3;
        right = 0;
      }
    }

    if (key == KeyEvent.VK_LEFT) {
      left = 2;
      opleft = 0;
      if (opright == 1) {
        left = 0;
        right = 1;
        Buffer.Player().s.f = 2 + Buffer.anim_toggle;
      } else if (opup == 1) {
        down = 0;
        up = 3;
      } else if (opdown == 1) {
        down = 3;
        up = 0;
      }
    }

    if (key == KeyEvent.VK_RIGHT) {
      right = 2;
      opright = 0;
      if (opleft == 1) {
        left = 1;
        right = 0;
        Buffer.Player().s.f = 6 + Buffer.anim_toggle;
      } else if (opup == 1) {
        down = 0;
        up = 3;
      } else if (opdown == 1) {
        down = 3;
        up = 0;
      }
    }
  }
}
