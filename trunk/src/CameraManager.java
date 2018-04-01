
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class CameraManager implements ActionListener {
  private static int CX, CY; // Camera X and Y offset in pixels
  public static boolean CameraOverride = false;
  private static int destX, destY;

  public javax.swing.Timer timer;

  public CameraManager() {
    timer = new javax.swing.Timer(TimerDelay, this); // Timer
    // delay.TWEAKABLE
  }

  public static int setXYOnScreen(int xy, int screensize, int mapsize) {

    if (xy < (screensize / 2)) {
      return 0;
    } else if (xy < (mapsize * tilesize)
        - (screensize / 2)) {
      return(xy - (screensize / 2));
    } else {
      return((mapsize * tilesize)
          - screensize);
    }
  }
  
  public static int setXOnScreen(int x) {
    WalkMap cur_map = getCurMap(); // necessary?
    return setXYOnScreen(x, screenx, cur_map.getWidth());
  }
  
  public static int setYOnScreen(int y) {
    WalkMap cur_map = getCurMap(); // necessary?
    return setXYOnScreen(y, screeny, cur_map.getHeight());
  }
  
  public static void setDestX(int x) {
    destX = setXOnScreen(x);
  }
  
  public static void setDestY(int y) {
    destY = setYOnScreen(y);
  }
  
  public static void UpdatePlayerCamera() {  
    int x = Player().s.x;
    int y = Player().s.y;
        setCX(setXOnScreen(x));
        setCY(setYOnScreen(y));
  }
  
  
  
  @Override
  public void actionPerformed(ActionEvent e) {
    if (CameraOverride) {
      if (CX > destX) {
        CX -= 4;
        if (CX < destX) {
          CX = destX;
        }
      }
      if (CX < destX) {
        CX += 4;
        if (CX > destX) {
          CX = destX;
        }
      }
      if (CY > destY) {
        CY -= 4;
        if (CY < destY) {
          CY = destY;
        }
      }
      if (CY < destY) {
        CY += 4;
        if (CY > destY) {
          CY = destY;
        }
      }
    } else {
      if (! CameraOverride) {
        UpdatePlayerCamera();
      }
    }
  }

  public static int getCX() {
    return CX;
  }

  public static void setCX(int x) {
    CX = x;
  }

  public static int getCY() {
    return CY;
  }

  public static void setCY(int y) {
    CY = y;
  }

}
