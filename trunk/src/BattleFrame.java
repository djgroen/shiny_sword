import event.GameEvent;
import java.awt.*;
import java.awt.event.*;
import static java.awt.event.KeyEvent.VK_A;
import static java.awt.event.KeyEvent.VK_D;
import static java.awt.event.KeyEvent.VK_DOWN;
import static java.awt.event.KeyEvent.VK_F;
import static java.awt.event.KeyEvent.VK_F5;
import static java.awt.event.KeyEvent.VK_LEFT;
import static java.awt.event.KeyEvent.VK_N;
import static java.awt.event.KeyEvent.VK_R;
import static java.awt.event.KeyEvent.VK_RIGHT;
import static java.awt.event.KeyEvent.VK_S;
import static java.awt.event.KeyEvent.VK_UP;
import static java.lang.System.getProperty;
import static java.lang.System.out;
import java.util.Vector;
import javax.swing.*;
import static movement.Move.down;
import static movement.Move.left;
import static movement.Move.opdown;
import static movement.Move.opleft;
import static movement.Move.opright;
import static movement.Move.opup;
import static movement.Move.right;
import static movement.Move.up;
import static speech.SpeechFactory.makeSpeech;

/*
 BattleFrame.java
 (c)1999-2014 SSC Development Team
 Functions:
 -Managing the Game GUI and input as a whole.
 Allowed Dependencies: BattlePanel.java
 */

public class BattleFrame extends JFrame implements ActionListener, KeyListener,
    WindowFocusListener {
  Container c = getContentPane();

  Timer timer;
  private JTextField prompt;

  BattlePanel screen;
  MeleeSequencePanel battle_anim;
  RangedSequencePanel ranged_anim;
  SpellSequencePanel spell_anim;
  JPanel cur_panel;

  /*
   * Value overview of directionals:
   * 
   * 0 not moving up 1 moving up, and the corresponding arrow key is still being
   * pressed. 2 moving up, but the key has been released. 3 arrow key has been
   * pressed, but other movement directions override this one
   */

  /* equals 1 if particular button was once pressed and not released yet. */

  private static int mode = 0;

  private boolean start_script = false;
  private GameEvent current_event = null;
  private GameEvent next_event = null;
  private int text_line = 0;

  public static int Mode() {
    return (mode);
  }

  /*
   * Mode variable 0 = overland walking 1 = standard menu active 2 = select your
   * target 5 = attack 6 = status check 7 = End of turn (text) event
   */
  private static int bm_option = 0; // battle mode option [multi-purpose]

  public static int Bm_option() {
    return (bm_option);
  }

  /*
   * Menu option (if mode == 1) 0 = attack 1 = ability 2 = item 3 = stay 10-13 =
   * spell options Target selection var (if mode == 2)
   */
  private static int spell_lv_choice = 1; // spell level storage var.

  public static int SL_choice() {
    return (spell_lv_choice);
  }

  private static int atk_type = 0;

  public static int Atk_type() {
    return (atk_type);
  }

  /*
   * Type of attack taken 0 = normal attack, 1 = ranged attack, 2 = spell 0, 3 =
   * spell 1, 4 = spell 2, 5 = spell 3
   */

  private static int[] targets; /* Targets within range */

  public static int getTarget() {
    if (bm_option >= targets.length) {
      bm_option = 0;
    }
    return targets[bm_option];
  }

  /* Constructor */
  public BattleFrame(WalkMap cur_map) {
    this.setVisible(false);

    screen = new BattlePanel(cur_map, Player().s.x, Player().s.y);

        MMorig = getCurMap().placeMoveObs(Player().s);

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
    execStartEvent();
  }

  /* initialization after map switches */
  public void init() {
    screen = new BattlePanel(getCurMap(), Player().s.x,
        Player().s.y);
        MMorig = getCurMap().placeMoveObs(Player().s);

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
    execStartEvent();

  }

  void execStartEvent() {
    String start_file = cur_script
        .getProperty("start.eventfile", "none");
    if (!(start_file.equals("none"))) {
            initGameEventFile(getProperty("user.dir") + "/events/"
          + start_file);
    }
    String start_event = cur_script.getProperty("start.event", "none");
    String start_once = cur_script.getProperty("start.once_only", "true");
    if (!(start_event.equals("none"))) {
      if (! IsMapVisited(curMapName) || start_once.equals("true")) {
                VisitMap(curMapName);
                out.println("start_event");
        current_event = findEvent(start_event);
        next_event = ResolveTextEvent(current_event);
        start_script = true;
      }
    }
  }

  /* Switch to a different map! */
  public void SwitchMap(String mapname) {
        lastMapName = curMapName;
        curMapName = mapname;
    stopAnimation();
        StopAll();
    this.setVisible(false);

    c.remove(screen);
    c.remove(prompt);

        cur_script.clear(); // TODO: build a better script caching system
                               // using Hashtables?

        getCurMap().restoreObs();

        initMap(0, this, mapname);

        firstPlayer();
  }

  public synchronized void startAnimation() {
    timer.start();
        disabled = false;
        camera.timer.start();
        CameraOverride = false;
  }

  public synchronized void stopAnimation() {
    // timer.stop();
        disabled = true;
        camera.timer.stop();
  }

  private int anim_delay = AnimDelay; // Animation delay per frame.
                                             // TWEAKABLE
  private int anim_iterator = 0;

  /*
   * DRAWING ROUTINE
   */

  private String movestring;
  private boolean curmove;

  /* Resets all movement stuff */
  public void resetMovement() {
        up = 0;
        down = 0;
        left = 0;
        right = 0;
        opup = 0;
        opdown = 0;
        opleft = 0;
        opright = 0;
  }

  int wait_counter = 0; // wait counter for end of AI movement.

  int eligibleForOffensiveSpells() {
    /* Check whether spell is actually offensive?? */
    for (int i = 0; i < Player().s.numspells; i++) {
      Spell sp = Player().spell[i];
      int[] temp_targets = getAdjacentEnts(sp);
      /*
       * Criterium for ALL spells. Spell must be affordable and there must be a
       * target...
       */
            out.println("Probing spell " + i + " "
          + Player().s.numspells);
      if (  Player().s.curmp > sp.mp_cost && temp_targets.length > 0) {
        if (!sp.offensive) {
          /* Criterium to select a Healing Spell */
          if (sp.effect == "Heal") {
            if (        getEnt(temp_targets[0]).s.maxhp
                -       getEnt(temp_targets[0]).s.curhp > (sp.power / 2)) {
                            out.println("Healing target: " + getEnt(i).s.name
                  + "  " + sp.power);
              return i;
            }

          }
          /* Criterium to cast a different buff spell. */
          else {
            return i;
          }
        }
        /* Criterium to casy any offensive spell. */
        else {
          return i;
        }
      }
    }
    return -1;
  }

  int selected_spell_index_number = -1;

  public void actionPerformed(ActionEvent e) {

    int newdirection = 0;

    /* A.I. targeting execution code!!! */
    if (Player().s.ai == true && mode == 2) {
      if (anim_iterator == anim_delay - 1) {
        c.remove(screen);

        if (    Player().s.range > 2 && atk_type == 0) {
          atk_type = 1;
        }

        if (atk_type == 0) {
          battle_anim = new MeleeSequencePanel(Player(),
                    getEnt(targets[0]));
                    out.println("Target: " + targets[0]);
          battle_anim.setBounds(0, 0,
              (int) (screenx * ScaleRatio),
              (int) (screeny * ScaleRatio));
          cur_panel = battle_anim;

          /* TODO: Stop local animation loop? */
          c.add(battle_anim);
        } else if (atk_type == 1) {
          ranged_anim = new RangedSequencePanel(Player(),
                    getEnt(targets[0]));
          ranged_anim.setBounds(0, 0, screenx
              * (int) (ScaleRatio),
              (int) (screeny * ScaleRatio));
          cur_panel = ranged_anim;

          /* TODO: Stop local animation loop? */
          c.add(ranged_anim);
        } else if (atk_type == 2) {

          // TODO: Engine for spell selection
                    out.println("About to cast spell #"
              + selected_spell_index_number + ".");
                    out.println("With name "
              +     Player().spell[selected_spell_index_number].name + ".");
          Spell s = Player().spell[selected_spell_index_number];

          // TODO: Engine for getting the targets of a spell.
          Entity[] t = new Entity[1];
          t[0] =    getEnt(targets[0]);

          spell_anim = new SpellSequencePanel(Player(), t, s);
          spell_anim.setBounds(0, 0,
                    screenx * (int) (ScaleRatio),
              (int) (screeny * ScaleRatio));
          cur_panel = spell_anim;

          /* TODO: Stop local animation loop? */
          c.add(spell_anim);
        }
        this.paint(this.getGraphics());
        mode = 5;
        if (    Player().s.faction != 0) {
                    PlayBattleTune(1);
        } else {
                    PlayBattleTune(0);
        }
      }
    }

    /* A.I. movescript execution code!!! */
    if (Player().s.ai == true && mode == 0) {

      // Clear old moves
      if (curmove && Player().s.y % tilesize == 0
          && Player().s.x % tilesize == 0
          && left != 3 && right != 3
          && up != 3 && down != 3) {
        curmove = false;
                up = 0;
                down = 0;
                left = 0;
                right = 0;
        newdirection = 1;
      }

      // Grab next move from the movescript!
      if (curmove == false) {
        if (movestring.charAt(0) == 'r') {
                    right = 1;
                    opright = 1;
                    left = 0;
                    Player().s.f = 2 + anim_toggle;
          curmove = true;
          movestring = movestring.substring(1);
          // System.out.println("r:"+movestring);
        } else if (movestring.charAt(0) == 'u') {
                    up = 1;
                    opup = 1;
                    down = 0;
                    Player().s.f = 0 + anim_toggle;
          curmove = true;
          movestring = movestring.substring(1);
          // System.out.println("u:"+movestring);
        } else if (movestring.charAt(0) == 'd') {
                    down = 1;
                    opdown = 1;
                    up = 0;
                    Player().s.f = 4 + anim_toggle;
          curmove = true;
          movestring = movestring.substring(1);
          // System.out.println("d:"+movestring);
        } else if (movestring.charAt(0) == 'l') {
                    left = 1;
                    opleft = 1;
                    right = 0;
                    Player().s.f = 6 + anim_toggle;
          curmove = true;
          movestring = movestring.substring(1);
          // System.out.println("l:"+movestring);
        } else {
          /* Attempt an attack sequence! */
                    out.println("Initial targeting.");
          targets = getAdjacentEnts(true);
                    out.println("Initial targeting done.");

          /* Only works when Heal is spell #0. */
          if (      Player().s.ai_style.contains("heal")
              &&    Player().spell[0].mp_cost < Player().s.curmp
              && wait_counter == 0) {
                        out.println("Healing!");
            int[] ftargets = getAdjacentEnts(Player().spell[0]);
            selected_spell_index_number = 0;
            if (ftargets.length > 0
                &&      getEnt(ftargets[0]).s.maxhp
                    -   getEnt(ftargets[0]).s.curhp > (Player().spell[0].power / 4)) {
              mode = 2;
              atk_type = 2;
              targets = ftargets;
              return;
            }
          }
          if (eligibleForOffensiveSpells() > -1) {
            selected_spell_index_number = eligibleForOffensiveSpells();
                        out.println("Aiming to cast a spell! Number: "
                + selected_spell_index_number);
            targets =   getAdjacentEnts(Player().spell[selected_spell_index_number]);
            mode = 2;
            atk_type = 2;
            return;
          }
          if (targets.length > 0) {
                        out.println("Regular attack! " + Player().s.faction);
                        out.println("Target: " + getEnt(targets[0]).s.name
                + ", faction: " + getEnt(targets[0]).s.faction);
            mode = 2;
            atk_type = 0;
            return;
          } // to targeting mode

          if (wait_counter < 20) {
            wait_counter++;
          } else {
            wait_counter = 0;
            // code for going to next player
                        getCurMap().setValue(Player().s.x / tilesize,
                        Player().s.y / tilesize, 5,
                (       playerIndex() + 1));

            if (checkFactionsAlive()) {
              movestring =  nextPlayer();
              resetMovement(); // is this causing the problem of continued
              // movement?
              screen.Update(Player().s.x, Player().s.y);
              mode = 0;
            }
          }

        }
      }
    }

    // tile & sprite animation
    anim_iterator++;
    if (anim_iterator >= anim_delay) {
      anim_iterator = 0;
            getCurMap().updateMap();
            anim_toggle = 1 - anim_toggle;

      /* Entity animation */
      if (  AnimateAllEnts == true) { // Animate all
        for (int i = 0; i < numEnts(); i++) {
                    getEnt(i).s.f = getEnt(i).s.f
              - (   getEnt(i).s.f % 2) + anim_toggle;
        }
      } else { // Animate player only
                Player().s.f = Player().s.f - (Player().s.f % 2)
            +   anim_toggle;
      }
    }

    // block next movement if obstructed!

    int ptx = Player().s.x / tilesize; // player tx
    int pty = Player().s.y / tilesize; // player ty
    int fac = Player().s.faction;
    int spritenum = 0;

    if (Player().s.y % tilesize == 0) {
      spritenum = getCurMap().getValue(ptx, pty - 1, 5);
      if (( getCurMap().getValue(ptx, pty - 1, 3) == 1 || (spritenum > 0 && getEnt(spritenum - 1).s.faction != fac)) && up == 1) {
                up = 0;
                opup = 1;
        newdirection = 1;
        // if(Buffer.Player().s.f/2 != 0) { Buffer.Player().s.f = 0 +
        // Buffer.anim_toggle; }
      }
      spritenum = getCurMap().getValue(ptx, pty + 1, 5);
      if (( getCurMap().getValue(ptx, pty + 1, 3) == 1 || (spritenum > 0 && getEnt(spritenum - 1).s.faction != fac)) && down == 1) {
                down = 0;
                opdown = 1;
        newdirection = 1;
        // if(Buffer.Player().s.f/2 != 2) { Buffer.Player().s.f = 4 +
        // Buffer.anim_toggle; }
      }
    }
    if (Player().s.x % tilesize == 0) {
      spritenum = getCurMap().getValue(ptx + 1, pty, 5);
      if (( getCurMap().getValue(ptx + 1, pty, 3) == 1 || (spritenum > 0 && getEnt(spritenum - 1).s.faction != fac)) && right == 1) {
                right = 0;
                opright = 1;
        newdirection = 1;
        // if(Buffer.Player().s.f/2 != 1) { Buffer.Player().s.f = 2 +
        // Buffer.anim_toggle; }
      }
      spritenum = getCurMap().getValue(ptx - 1, pty, 5);
      if (( getCurMap().getValue(ptx - 1, pty, 3) == 1 || (spritenum > 0 && getEnt(spritenum - 1).s.faction != fac)) && left == 1) {
                left = 0;
                opleft = 1;
        newdirection = 1;
        // if(Buffer.Player().s.f/2 != 3) { Buffer.Player().s.f = 6 +
        // Buffer.anim_toggle; }
      }
    }

    // actual movement
    int d = PixelSkip;

    if (up == 1 && Player().s.y > 1) {
            Player().s.y -= d;
      screen.Update(Player().s.x, Player().s.y);
      // if(Buffer.Player().s.f/2 != 0) { Buffer.Player().s.f = 0 +
      // Buffer.anim_toggle; }
    } else if (down == 1
        && Player().s.y < (getCurMap().getHeight() * tilesize)
            - tilesize) {
            Player().s.y += d;
      screen.Update(Player().s.x, Player().s.y);
      // if(Buffer.Player().s.f/2 != 2) { Buffer.Player().s.f = 4 +
      // Buffer.anim_toggle; }
    } else if (left == 1 && Player().s.x > 1) {
            Player().s.x -= d;
      screen.Update(Player().s.x, Player().s.y);
      // if(Buffer.Player().s.f/2 != 3) { Buffer.Player().s.f = 6 +
      // Buffer.anim_toggle; }
    } else if (right == 1
        && Player().s.x < (getCurMap().getWidth() * tilesize)
            - tilesize) {
            Player().s.x += d;
      screen.Update(Player().s.x, Player().s.y);
      // if(Buffer.Player().s.f/2 != 1) { Buffer.Player().s.f = 2 +
      // Buffer.anim_toggle; }
    }

    // finish old movement!

    else if (up == 2 && Player().s.y > 1) {
      if (  Player().s.y % tilesize != 0) {
                Player().s.y -= d;
        screen.Update(Player().s.x, Player().s.y);
      } else {
                up = 0;
        newdirection = 1;
      }
    }

    else if (down == 2
        && Player().s.y < (getCurMap().getHeight() * tilesize)
            - tilesize) {
      if (  Player().s.y % tilesize != 0) {
                Player().s.y += d;
        screen.Update(Player().s.x, Player().s.y);
      } else {
                down = 0;
        newdirection = 1;
      }
    }

    else if (left == 2 && Player().s.x > 1) {
      if (  Player().s.x % tilesize != 0) {
                Player().s.x -= d;
        screen.Update(Player().s.x, Player().s.y);
      } else {
                left = 0;
        newdirection = 1;
      }
    }

    else if (right == 2
        && Player().s.x < (getCurMap().getWidth() * tilesize)
            - tilesize) {
      if (  Player().s.x % tilesize != 0) {
                Player().s.x += d;
        screen.Update(Player().s.x, Player().s.y);
      } else {
                right = 0;
        newdirection = 1;
      }
    }

    else // if((movement.Move.up+1)/2 != 1 && (movement.Move.down+1)/2 != 1 &&
         // (movement.Move.left+1)/2 != 1 &&
         // (movement.Move.right+1)/2 != 1)
    {
      newdirection = 1;
    }

    if (newdirection == 1) {
      if (  up == 3) {
                up = 1;
      } else if (down == 3) {
                down = 1;
      } else if (left == 3) {
                left = 1;
      } else if (right == 3) {
                right = 1;
      }
    }

    // Map repaint
    screen.repaint();
  }

  static boolean f1lives = true;
  static boolean f2lives = true;

  private boolean checkFactionsAlive() {
    /* Checking if faction 1 and faction 2 both still have living members */
    f1lives = false;
    f2lives = false;

    for (int i = 0; i < numEnts(); i++) {
      if (  getEnt(i).s.faction == 1) {
        f1lives = true;
      }
      if (  getEnt(i).s.faction > 1) {
        f2lives = true;
      }
    }

    if (f1lives && !f2lives) { // win
      // go directly to next map for now...
      // Rejuvenate HP and MP on force(and auto revive)
      rejuvenateAll();
      if (  mapRepeatable.equals("no")) {
                WonBattle(curMapName);
      }
      SwitchMap(nextMap);
      return false;
    } else if (!f1lives) { // lose
      rejuvenateAll(); // Change in the future to add penalties?
      SwitchMap("gameover");
      return false;
    }
    return true;
  }

  /*
   * KEYBOARD BUTTON HANDLING
   */

  public void TransitionTurn(boolean coming_out_of_animation) {
    if (coming_out_of_animation) {
      c.remove(cur_panel);
      c.add(screen);
    }

    this.paint(this.getGraphics());

    // code for going to next player
        getCurMap().setValue(Player().s.x / tilesize,
        Player().s.y / tilesize, 5, (playerIndex() + 1));
    if (checkFactionsAlive()) {

      movestring = nextPlayer();
      resetMovement();

      screen.Update(Player().s.x, Player().s.y);
      mode = 0;
      atk_type = 0;
            PlayWalkTune();
    }
  }

  public void HandleStartScript(KeyEvent e) {
    int key = e.getKeyCode();
    /*
     * Conversation at the start of battle. TODO: Prompts are not implemented
     * yet!
     */
    if (key == VK_A || key == VK_D) {
            out.println("Startup key pressed");
      if (current_event == null) {
        mode = 0;
        start_script = false;
        return;
      }
      if (current_event.type.equals("text")) {
        next_event = ResolveTextEvent(current_event);
        current_event = next_event;
        return;
      }
      if (current_event.type.equals("end")) {
        mode = 0;
        start_script = false;
        current_event = null;
        return;
      }
            out.println("Error: Unsupported event type: " + current_event.type
          + ", in scriptfile.");
    }
  }

  public void keyPressed(KeyEvent e) {

    if (start_script) {
      HandleStartScript(e);
      return;
    }

    if (Player().s.ai == true && mode < 5) {
      return;
    }

    /* key becomes "VK_<something>" */
    int key = e.getKeyCode();

    /* Arrow keys initiate movement by queueing direction */

    /* Overland walking controls */
    if (mode == 0) {
      if (key == VK_UP && up != 1) {
        /*
         * "movement.Move.up != 1" prevents from queueing movement while the
         * sprite is already moving in the corresponding direction
         */
                up = 3;
                opup = 1;
                down = 0;
                Player().s.f = 0 + anim_toggle;
      } else if (key == VK_DOWN && down != 1) {
                down = 3;
                opdown = 1;
                up = 0;
                Player().s.f = 4 + anim_toggle;
      } else if (key == VK_LEFT && left != 1) {
                left = 3;
                opleft = 1;
                right = 0;
                Player().s.f = 6 + anim_toggle;
      } else if (key == VK_RIGHT && right != 1) {
                right = 3;
                opright = 1;
                left = 0;
                Player().s.f = 2 + anim_toggle;
      }
    }

    /* Battle Menu Controls */
    else if (mode == 1) {
      if (key == VK_UP) {
        if (bm_option < 4)
          bm_option = 0;
        else if (bm_option > 10) {
          bm_option--;
          spell_lv_choice = Player().spell[bm_option - 10].level;
        }
      } else if (key == VK_DOWN) {
        if (bm_option < 4)
          bm_option = 3;
        else if (bm_option > 9 && bm_option < 13) {
          if (      Player().spell[bm_option - 9] != null) {
            bm_option++;
            spell_lv_choice = Player().spell[bm_option - 10].level;
          }
        }
      } else if (key == VK_LEFT) {
        if (bm_option < 4)
          bm_option = 1;
        else if (bm_option > 9 && bm_option < 13) {
          if (spell_lv_choice > 1) {
            spell_lv_choice--;
            // System.out.println("--:" +spell_lv_choice);
          }
        }
      } else if (key == VK_RIGHT) {
        if (bm_option < 4)
          bm_option = 2;
        else if (bm_option > 9 && bm_option < 13) {
          if (spell_lv_choice < Player().spell[bm_option - 10].level) {
            spell_lv_choice++;
            // System.out.println("++:"+spell_lv_choice);
          }
        }
      }
    }

    /* Target Selection Controls */
    else if (mode == 2) {
      if (key == VK_UP || key == VK_LEFT) {
        if (bm_option > 0) {
          bm_option--;
        } else {
          bm_option = targets.length - 1;
        }
      } else if (key == VK_DOWN || key == VK_RIGHT) {
        bm_option++;
        bm_option = bm_option % targets.length;
      }
    }

    /*
     * SSC is not a browser, but F5 does invoke a screen refresh. Just in case
     * really ;)
     */
    if (key == VK_F5) {
      this.paint(this.getGraphics());
    }

    // temporary win and lost conditions.
    else if (key == VK_N) {
            WonBattle(curMapName);
      SwitchMap(nextMap);
    } else if (key == VK_R) {
      SwitchMap(lastMapName);
    }

    else if (key == VK_A || key == VK_D) {

      if (mode == 0) { // this triggers zones and events, causing players to
                       // skip their turn...
                out.println("DetectTalk returns: " + DetectTalk());
        if (    DetectTalk() < -10) {
          // if DetectTalk returns -10 or less, a zone is triggered.
          bm_option = 0;
          int mode = BattleFrameExecZoneAdj((DetectTalk() + 10)
              * -1, this);
        } else if (getCurMap().getValue(Player().s.x / tilesize,
                Player().s.y / tilesize, 5) == 0) {
          /* TODO: Finish remaining movement */
          mode = 1;
          bm_option = 0;
        }
      }

      /* Mode 1 selection (Attack/Ability/Item/Stay menu) */
      else if (mode == 1 && bm_option == 0) { /* Select Attack */
        targets = getAdjacentEnts(true);
        if (targets.length > 0) {
          mode = 2;
          atk_type = 0;
        } // to targeting mode
        else {
          mode = 0;
        } // go back to mode 0 if nobody is in range
      } else if (mode == 1 && bm_option == 1) { /* Select Spell/Ability */
        bm_option = 0;
        if (    Player().spell[0] != null) {
          bm_option = 10;
          spell_lv_choice = Player().spell[0].level;
        } else {
          mode = 0;
          // if(Buffer.Player().s.spell0 == null)
          // System.out.println("spell0 is null?");
        }
      } else if (mode == 1 && bm_option == 3 && DetectTalk() > 0) {
        /* TODO: Add talk events. */
        mode = 7;
      } else if (mode == 1 && bm_option > 9 && bm_option < 14) {
        targets = getAdjacentEnts((new Spell(
                Player().spell[bm_option - 10].shortname, spell_lv_choice)));
        if (targets.length > 0
            &&  Player().s.curmp > (new Spell(
                Player().spell[bm_option - 10].shortname,
                spell_lv_choice)).mp_cost)
        // Buffer.Player().s.spell[bm_option-10].mp_cost)
        {
          mode = 2;
          atk_type = bm_option - 8;
          bm_option = 0;
        } // to targeting mode
      }

      else if (mode == 2) { /* Target selected */
        c.remove(screen);

        if (    Player().s.range > 2 && atk_type == 0) {
          atk_type = 1;
        }

        if (atk_type == 0) {
          battle_anim = new MeleeSequencePanel(Player(),
                    getEnt(getTarget()));
          cur_panel = battle_anim;
        }

        else if (atk_type == 1) {
          ranged_anim = new RangedSequencePanel(Player(),
                    getEnt(getTarget()));
          cur_panel = ranged_anim;
        }

        else if (atk_type > 1 && atk_type < 6) {
          int[] targets = getAdjacentEnts(getEnt(getTarget()),
              -1,   Player().spell[atk_type - 2].area_size - 1, false);
          Entity[] targ_ents = new Entity[targets.length];
          for (int i = 0; i < targets.length; i++) {
            targ_ents[i] = getEnt(targets[i]);
          }

          spell_anim = new SpellSequencePanel(Player(), targ_ents,
              new Spell(Player().spell[atk_type - 2].shortname,
                  spell_lv_choice));
          cur_panel = spell_anim;
        }

        cur_panel.setBounds(0, 0, screenx * (int) (ScaleRatio),
            (int) (screeny * ScaleRatio));
        c.add(cur_panel);

        this.paint(this.getGraphics());
        mode = 5;
        if (    Player().s.ai == true) {
                    PlayBattleTune(1);
        } else {
                    PlayBattleTune(0);
        }
      }

      else if (mode == 5) { // Attack animation is ongoing or ending
        if (atk_type == 0) {
          if (battle_anim.Force() == false) {
            TransitionTurn(true);
          }
        } else if (atk_type == 1) {
          if (ranged_anim.Force() == false) {
            TransitionTurn(true);
          }
        } else if (atk_type > 1 && atk_type < 6) {
          if (spell_anim.Force() == false) {
            TransitionTurn(true);
          }
        }
      } else if (mode == 6) {
        mode = 0;
      } else { // "Stay" option selected (or coming out of mode 7)

        if (mode == 7) {

          /* BATTLE SCRIPTED TALK EVENTS SECTION Specific for Mode 7! */

          /* implement join event after talk */
          if (      getEnt(DetectTalk()).s.battleevent.equals("join")) {
                        getEnt(DetectTalk()).s.faction = Player().s.faction;
                        getEnt(DetectTalk()).s.ai = false;
          }
          /* in this case. combat ends right after the talk */
          else if ( getEnt(DetectTalk()).s.battleevent
              .equals("end combat")) {
            SwitchMap(  nextMap);
          }
        } else {
                    out
              .println("Moving to the next turn... This is mode: " + mode);
          TransitionTurn(false);
        }
        /*
         * // code for going to next player
         * Buffer.getCurMap().setValue(Buffer.Player().s.x / Buffer.tilesize,
         * Buffer.Player().s.y / Buffer.tilesize, 5, (Buffer.playerIndex() +
         * 1)); if (checkFactionsAlive()) { movestring = Buffer.nextPlayer();
         * resetMovement(); screen.Update(Buffer.Player().s.x,
         * Buffer.Player().s.y); mode = 0; }
         */

      }
    } else if (key == VK_S) {
      if (mode == 0) {
        mode = 6;
      } else if (mode == 1 && bm_option < 10) {
        mode = 0;
      } else if (mode == 1 && bm_option > 9) {
        bm_option -= 10;
      } else if (mode == 2) {
        mode = 1;
      } else if (mode == 6) {
        mode = 0;
      }
    } else if (key == VK_F && mode == 0) {
            Player().s.f = (Player().s.f + 2) % 8;
    }
  }

  public void keyTyped(KeyEvent e) {
  }

  public void keyReleased(KeyEvent e) {

    int key = e.getKeyCode();

    // Releasing the arrow keys stops any future movement in that direction,
    // but finishes the current move to the next tile
    if (mode == 0) {
      if (key == VK_UP) {
                up = 2;
                opup = 0;
        if (    opdown == 1) {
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

      if (key == VK_DOWN) {
                down = 2;
                opdown = 0;
        if (    opup == 1) {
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

      if (key == VK_LEFT) {
                left = 2;
                opleft = 0;
        if (    opright == 1) {
                    left = 0;
                    right = 1;
        } else if (opup == 1) {
                    down = 0;
                    up = 3;
        } else if (opdown == 1) {
                    down = 3;
                    up = 0;
        }
      }

      if (key == VK_RIGHT) {
                right = 2;
                opright = 0;
        if (    opleft == 1) {
                    left = 1;
                    right = 0;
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

  public void rejuvenateAll() {
    // cycle through team members, make hp and mp = max.
    for (int i = 0; i < Party.size(); i++) {
      int hp_heal_limit = 7;
      if (  Party.get(i).s.curhp < hp_heal_limit) {
                Party.get(i).s.curhp = hp_heal_limit;
        if (    Party.elementAt(i).s.maxhp < hp_heal_limit) {
                    Party.get(i).s.curhp = Party.elementAt(i).s.maxhp;
        }
      }
            Party.get(i).s.curmp = Party.elementAt(i).s.maxmp;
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

  GameEvent activeEvent, nextEvent;
  static String tempresp;

  public static String TempResp() {
    return tempresp;
  }

  private void StartText(String entitytext) {
    tempresp = makeSpeech(Parse(entitytext),
        getP());
  }

  public GameEvent ResolveTextEvent(GameEvent e) {
    // set variables etc. accordingly for this event.
    mode = 1;
    bm_option = -1;

    if (e.type.equals("end")) {
      mode = 0;
      activeEvent = null;
      return null;
    } else if (e.type.equals("text")) {
      StartText(e.event_text.elementAt(0));
            out.println(e.name + " " + e.next_event.elementAt(0));
      if (e.event_text.size() < 2) {
        if (e.next_event.elementAt(0).equals("-1"))
          return null;
        return  findEvent(e.next_event
            .elementAt(0));
      } else {
        GameEvent f = new GameEvent();
        f.next_event = e.next_event;
        f.type = e.type;
        f.name = e.name;
        f.event_text = (Vector<String>) e.event_text.clone();
        f.event_text.remove(0);
        return f;
      }
    }
    return null;
  }

}
