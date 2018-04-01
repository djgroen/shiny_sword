import java.awt.*;
import java.awt.event.*;
import static java.awt.event.KeyEvent.VK_A;
import static java.awt.event.KeyEvent.VK_D;
import static java.awt.event.KeyEvent.VK_DOWN;
import static java.awt.event.KeyEvent.VK_F5;
import static java.awt.event.KeyEvent.VK_F8;
import static java.awt.event.KeyEvent.VK_LEFT;
import static java.awt.event.KeyEvent.VK_RIGHT;
import static java.awt.event.KeyEvent.VK_UP;
import javax.swing.*;

/*
 MovieFrame.java
 (c)1999-2008 SSC Development Team
 Functions:
 -Managing the Game Movie Guis as a whole(intro, credits etc).
 Allowed Dependencies: MoviePanel.java
 */

public class MovieFrame extends JFrame implements ActionListener, KeyListener,
    WindowFocusListener {
  Container c = getContentPane();

  Timer timer;
  private JTextField prompt;

  MoviePanel screen;

  /*
   * Value overview of directionals:
   * 
   * 0 not moving up 1 moving up, and the corresponding arrow key is still being
   * pressed. 2 moving up, but the key has been released. 3 arrow key has been
   * pressed, but other movement directions override this one
   */

  /* Flags Adder!! */
  private static String tempresp = "";

  public static String TempResp() {
    return tempresp;
  }

  /* Constructor */
  public MovieFrame(int[] movieTicks, String[] movieFrames) {
    this.setVisible(false);

    // movieticks for timing, not implemented yet.
    // movie frames are the names of the files, called from entityfile.

    screen = new MoviePanel(movieTicks, movieFrames);

    timer = new Timer(TimerDelay, this); // Timer delay.TWEAKABLE
    prompt = new JTextField("");

    screen.setBounds(0, 0, (int) (screenx * ScaleRatio),
        (int) (screeny * ScaleRatio));

    c.setLayout(null);

    c.add(screen);
    c.add(prompt);

    prompt.addKeyListener(this);
    this.addWindowFocusListener(this);

    this.setVisible(true);
    this.setDefaultCloseOperation(EXIT_ON_CLOSE);
    startAnimation();
  }

  /* initialization after map switches */

  public void init(int[] movieTicks, String[] movieFrames) {
    screen = new MoviePanel(movieTicks, movieFrames);

    Timer timer = new Timer(TimerDelay, this); // Timer delay. TWEAKABLE
    JTextField prompt = new JTextField("");

    screen.setBounds(0, 0, (int) (screenx * ScaleRatio),
        (int) (screeny * ScaleRatio));

    c.setLayout(null);

    c.add(screen);
    c.add(prompt);

        Init();

    prompt.addKeyListener(this);
    this.addWindowFocusListener(this);

    this.setVisible(true);

        PlayWalkTune();
    startAnimation();
  }

  /* Switch to a different map! */

  public void SwitchMap(String mapname) {
        lastMapName = curMapName;
        curMapName = mapname;
        StopAll();
    this.setVisible(false);

        firstPlayer();

    c.remove(screen);
    c.remove(prompt);
    
        cur_script.clear(); // TODO: build a better script caching system
    // using Hashtables?

        initMap(2, this, mapname);

  }

  public synchronized void startAnimation() {
    timer.start();
  }

  public synchronized void stopAnimation() {
    timer.stop();
  }

  private int anim_delay = AnimDelay; // Animation delay per frame.
                                             // TWEAKABLE
  private int anim_iterator = 0;

  /*
   * DRAWING ROUTINE
   */

  public int chk1(int a) // tiny math
  {
    if (a == 1) {
      return (1);
    }
    return (0);
  }

  public void actionPerformed(ActionEvent e) {

    // tile & sprite animation
    anim_iterator++;
    if (anim_iterator >= anim_delay) {
      anim_iterator = 0;
    }

    int newdirection = 0;

    // block next movement if obstructed!

    // Map repaint
    screen.repaint();

  }

  /*
   * KEYBOARD BUTTON HANDLING
   */

  public void keyPressed(KeyEvent e) {

    /* key becomes "VK_<something>" */
    int key = e.getKeyCode();

    /*
     * SSC is not a browser, but F5 does invoke a screen refresh. Just in case
     * really ;)
     */
    if (key == VK_F5) {
      this.paint(this.getGraphics());
    } 
    else if (key == VK_F8) {

            QuickLoad();
            resetToPartyOnly();
      int px = Player().s.x;
      int py = Player().s.y;
      SwitchMap(curMapName);
            Player().s.x = px;
            Player().s.y = py;
    }
    // if(key == e.VK_ENTER)
    else if (key == VK_A || key == VK_D) {
            Update(this);
    } 

  }

  public void keyTyped(KeyEvent e) {
  }

  public void keyReleased(KeyEvent e) {

    int key = e.getKeyCode();

    // Releasing the arrow keys stops any future movement in that direction,
    // but finishes the current move to the next tile

    if (key == VK_UP) {
    }

    if (key == VK_DOWN) {
    }

    if (key == VK_LEFT) {
    }

    if (key == VK_RIGHT) {
    }

  }

  public void Refocus() {
    prompt.requestFocus();
  }

  /* Start animation routine on focus */
  public void windowGainedFocus(WindowEvent e) {
    timer.start();
  }

  /* Halt animation routine on unfocus */
  public void windowLostFocus(WindowEvent e) {
    timer.stop();
  }
}
