import java.awt.*;
import java.awt.event.*;
import java.util.Vector;

import javax.swing.*;

import event.GameEvent;
import speech.SpeechFactory;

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

    screen = new BattlePanel(cur_map, Buffer.Player().s.x, Buffer.Player().s.y);

    Buffer.MMorig = Buffer.getCurMap().placeMoveObs(Buffer.Player().s);

    timer = new Timer(Buffer.TimerDelay, this); // Timer delay.TWEAKABLE
    prompt = new JTextField("");

    screen.setBounds(0, 0, (int) (Buffer.screenx * Buffer.ScaleRatio),
        (int) (Buffer.screeny * Buffer.ScaleRatio));

    c.setLayout(null);

    c.add(screen);
    c.add(prompt);

    prompt.addKeyListener(this);
    this.addWindowFocusListener(this);

    this.setVisible(true);
    this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

    startAnimation();
    execStartEvent();
  }

  /* initialization after map switches */
  public void init() {
    screen = new BattlePanel(Buffer.getCurMap(), Buffer.Player().s.x,
        Buffer.Player().s.y);
    Buffer.MMorig = Buffer.getCurMap().placeMoveObs(Buffer.Player().s);

    Timer timer = new Timer(Buffer.TimerDelay, this); // Timer delay. TWEAKABLE
    JTextField prompt = new JTextField("");

    screen.setBounds(0, 0, (int) (Buffer.screenx * Buffer.ScaleRatio),
        (int) (Buffer.screeny * Buffer.ScaleRatio));

    c.setLayout(null);

    c.add(screen);
    c.add(prompt);

    JukeBox.Init();

    prompt.addKeyListener(this);
    this.addWindowFocusListener(this);

    this.setVisible(true);

    JukeBox.PlayWalkTune();
    startAnimation();
    execStartEvent();

  }

  void execStartEvent() {
    String start_file = Buffer.cur_script
        .getProperty("start.eventfile", "none");
    if (!(start_file.equals("none"))) {
      Lib_Util.initGameEventFile(System.getProperty("user.dir") + "/events/"
          + start_file);
    }
    String start_event = Buffer.cur_script.getProperty("start.event", "none");
    String start_once = Buffer.cur_script.getProperty("start.once_only", "true");
    if (!(start_event.equals("none"))) {
      if (!EventScriptEngine.IsMapVisited(Buffer.curMapName) || start_once.equals("true")) {
        EventScriptEngine.VisitMap(Buffer.curMapName);
        System.out.println("start_event");
        current_event = Buffer.findEvent(start_event);
        next_event = ResolveTextEvent(current_event);
        start_script = true;
      }
    }
  }

  /* Switch to a different map! */
  public void SwitchMap(String mapname) {
    Buffer.lastMapName = Buffer.curMapName;
    Buffer.curMapName = mapname;
    stopAnimation();
    JukeBox.StopAll();
    this.setVisible(false);

    c.remove(screen);
    c.remove(prompt);

    Buffer.cur_script.clear(); // TODO: build a better script caching system
                               // using Hashtables?

    Buffer.getCurMap().restoreObs();

    Lib_Map.initMap(0, this, mapname);

    Buffer.firstPlayer();
  }

  public synchronized void startAnimation() {
    timer.start();
    Interactions.disabled = false;
    Buffer.camera.timer.start();
    CameraManager.CameraOverride = false;
  }

  public synchronized void stopAnimation() {
    // timer.stop();
    Interactions.disabled = true;
    Buffer.camera.timer.stop();
  }

  private int anim_delay = Buffer.AnimDelay; // Animation delay per frame.
                                             // TWEAKABLE
  private int anim_iterator = 0;

  /*
   * DRAWING ROUTINE
   */

  private String movestring;
  private boolean curmove;

  /* Resets all movement stuff */
  public void resetMovement() {
    movement.Move.up = 0;
    movement.Move.down = 0;
    movement.Move.left = 0;
    movement.Move.right = 0;
    movement.Move.opup = 0;
    movement.Move.opdown = 0;
    movement.Move.opleft = 0;
    movement.Move.opright = 0;
  }

  int wait_counter = 0; // wait counter for end of AI movement.

  int eligibleForOffensiveSpells() {
    /* Check whether spell is actually offensive?? */
    for (int i = 0; i < Buffer.Player().s.numspells; i++) {
      Spell sp = Buffer.Player().spell[i];
      int[] temp_targets = Buffer.getAdjacentEnts(sp);
      /*
       * Criterium for ALL spells. Spell must be affordable and there must be a
       * target...
       */
      System.out.println("Probing spell " + i + " "
          + Buffer.Player().s.numspells);
      if (Buffer.Player().s.curmp > sp.mp_cost && temp_targets.length > 0) {
        if (!sp.offensive) {
          /* Criterium to select a Healing Spell */
          if (sp.effect == "Heal") {
            if (Buffer.getEnt(temp_targets[0]).s.maxhp
                - Buffer.getEnt(temp_targets[0]).s.curhp > (sp.power / 2)) {
              System.out.println("Healing target: " + Buffer.getEnt(i).s.name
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
    if (Buffer.Player().s.ai == true && mode == 2) {
      if (anim_iterator == anim_delay - 1) {
        c.remove(screen);

        if (Buffer.Player().s.range > 2 && atk_type == 0) {
          atk_type = 1;
        }

        if (atk_type == 0) {
          battle_anim = new MeleeSequencePanel(Buffer.Player(),
              Buffer.getEnt(targets[0]));
          System.out.println("Target: " + targets[0]);
          battle_anim.setBounds(0, 0,
              (int) (Buffer.screenx * Buffer.ScaleRatio),
              (int) (Buffer.screeny * Buffer.ScaleRatio));
          cur_panel = battle_anim;

          /* TODO: Stop local animation loop? */
          c.add(battle_anim);
        } else if (atk_type == 1) {
          ranged_anim = new RangedSequencePanel(Buffer.Player(),
              Buffer.getEnt(targets[0]));
          ranged_anim.setBounds(0, 0, Buffer.screenx
              * (int) (Buffer.ScaleRatio),
              (int) (Buffer.screeny * Buffer.ScaleRatio));
          cur_panel = ranged_anim;

          /* TODO: Stop local animation loop? */
          c.add(ranged_anim);
        } else if (atk_type == 2) {

          // TODO: Engine for spell selection
          System.out.println("About to cast spell #"
              + selected_spell_index_number + ".");
          System.out.println("With name "
              + Buffer.Player().spell[selected_spell_index_number].name + ".");
          Spell s = Buffer.Player().spell[selected_spell_index_number];

          // TODO: Engine for getting the targets of a spell.
          Entity[] t = new Entity[1];
          t[0] = Buffer.getEnt(targets[0]);

          spell_anim = new SpellSequencePanel(Buffer.Player(), t, s);
          spell_anim.setBounds(0, 0,
              Buffer.screenx * (int) (Buffer.ScaleRatio),
              (int) (Buffer.screeny * Buffer.ScaleRatio));
          cur_panel = spell_anim;

          /* TODO: Stop local animation loop? */
          c.add(spell_anim);
        }
        this.paint(this.getGraphics());
        mode = 5;
        if (Buffer.Player().s.faction != 0) {
          JukeBox.PlayBattleTune(1);
        } else {
          JukeBox.PlayBattleTune(0);
        }
      }
    }

    /* A.I. movescript execution code!!! */
    if (Buffer.Player().s.ai == true && mode == 0) {

      // Clear old moves
      if (curmove && Buffer.Player().s.y % Buffer.tilesize == 0
          && Buffer.Player().s.x % Buffer.tilesize == 0
          && movement.Move.left != 3 && movement.Move.right != 3
          && movement.Move.up != 3 && movement.Move.down != 3) {
        curmove = false;
        movement.Move.up = 0;
        movement.Move.down = 0;
        movement.Move.left = 0;
        movement.Move.right = 0;
        newdirection = 1;
      }

      // Grab next move from the movescript!
      if (curmove == false) {
        if (movestring.charAt(0) == 'r') {
          movement.Move.right = 1;
          movement.Move.opright = 1;
          movement.Move.left = 0;
          Buffer.Player().s.f = 2 + Buffer.anim_toggle;
          curmove = true;
          movestring = movestring.substring(1);
          // System.out.println("r:"+movestring);
        } else if (movestring.charAt(0) == 'u') {
          movement.Move.up = 1;
          movement.Move.opup = 1;
          movement.Move.down = 0;
          Buffer.Player().s.f = 0 + Buffer.anim_toggle;
          curmove = true;
          movestring = movestring.substring(1);
          // System.out.println("u:"+movestring);
        } else if (movestring.charAt(0) == 'd') {
          movement.Move.down = 1;
          movement.Move.opdown = 1;
          movement.Move.up = 0;
          Buffer.Player().s.f = 4 + Buffer.anim_toggle;
          curmove = true;
          movestring = movestring.substring(1);
          // System.out.println("d:"+movestring);
        } else if (movestring.charAt(0) == 'l') {
          movement.Move.left = 1;
          movement.Move.opleft = 1;
          movement.Move.right = 0;
          Buffer.Player().s.f = 6 + Buffer.anim_toggle;
          curmove = true;
          movestring = movestring.substring(1);
          // System.out.println("l:"+movestring);
        } else {
          /* Attempt an attack sequence! */
          System.out.println("Initial targeting.");
          targets = Buffer.getAdjacentEnts(true);
          System.out.println("Initial targeting done.");

          /* Only works when Heal is spell #0. */
          if (Buffer.Player().s.ai_style.contains("heal")
              && Buffer.Player().spell[0].mp_cost < Buffer.Player().s.curmp
              && wait_counter == 0) {
            System.out.println("Healing!");
            int[] ftargets = Buffer.getAdjacentEnts(Buffer.Player().spell[0]);
            selected_spell_index_number = 0;
            if (ftargets.length > 0
                && Buffer.getEnt(ftargets[0]).s.maxhp
                    - Buffer.getEnt(ftargets[0]).s.curhp > (Buffer.Player().spell[0].power / 4)) {
              mode = 2;
              atk_type = 2;
              targets = ftargets;
              return;
            }
          }
          if (eligibleForOffensiveSpells() > -1) {
            selected_spell_index_number = eligibleForOffensiveSpells();
            System.out.println("Aiming to cast a spell! Number: "
                + selected_spell_index_number);
            targets = Buffer
                .getAdjacentEnts(Buffer.Player().spell[selected_spell_index_number]);
            mode = 2;
            atk_type = 2;
            return;
          }
          if (targets.length > 0) {
            System.out.println("Regular attack! " + Buffer.Player().s.faction);
            System.out.println("Target: " + Buffer.getEnt(targets[0]).s.name
                + ", faction: " + Buffer.getEnt(targets[0]).s.faction);
            mode = 2;
            atk_type = 0;
            return;
          } // to targeting mode

          if (wait_counter < 20) {
            wait_counter++;
          } else {
            wait_counter = 0;
            // code for going to next player
            Buffer.getCurMap().setValue(Buffer.Player().s.x / Buffer.tilesize,
                Buffer.Player().s.y / Buffer.tilesize, 5,
                (Buffer.playerIndex() + 1));

            if (checkFactionsAlive()) {
              movestring = Buffer.nextPlayer();
              resetMovement(); // is this causing the problem of continued
              // movement?
              screen.Update(Buffer.Player().s.x, Buffer.Player().s.y);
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
      Buffer.getCurMap().updateMap();
      Buffer.anim_toggle = 1 - Buffer.anim_toggle;

      /* Entity animation */
      if (Buffer.AnimateAllEnts == true) { // Animate all
        for (int i = 0; i < Buffer.numEnts(); i++) {
          Buffer.getEnt(i).s.f = Buffer.getEnt(i).s.f
              - (Buffer.getEnt(i).s.f % 2) + Buffer.anim_toggle;
        }
      } else { // Animate player only
        Buffer.Player().s.f = Buffer.Player().s.f - (Buffer.Player().s.f % 2)
            + Buffer.anim_toggle;
      }
    }

    // block next movement if obstructed!

    int ptx = Buffer.Player().s.x / Buffer.tilesize; // player tx
    int pty = Buffer.Player().s.y / Buffer.tilesize; // player ty
    int fac = Buffer.Player().s.faction;
    int spritenum = 0;

    if (Buffer.Player().s.y % Buffer.tilesize == 0) {
      spritenum = Buffer.getCurMap().getValue(ptx, pty - 1, 5);
      if ((Buffer.getCurMap().getValue(ptx, pty - 1, 3) == 1 || (spritenum > 0 && Buffer
          .getEnt(spritenum - 1).s.faction != fac)) && movement.Move.up == 1) {
        movement.Move.up = 0;
        movement.Move.opup = 1;
        newdirection = 1;
        // if(Buffer.Player().s.f/2 != 0) { Buffer.Player().s.f = 0 +
        // Buffer.anim_toggle; }
      }
      spritenum = Buffer.getCurMap().getValue(ptx, pty + 1, 5);
      if ((Buffer.getCurMap().getValue(ptx, pty + 1, 3) == 1 || (spritenum > 0 && Buffer
          .getEnt(spritenum - 1).s.faction != fac)) && movement.Move.down == 1) {
        movement.Move.down = 0;
        movement.Move.opdown = 1;
        newdirection = 1;
        // if(Buffer.Player().s.f/2 != 2) { Buffer.Player().s.f = 4 +
        // Buffer.anim_toggle; }
      }
    }
    if (Buffer.Player().s.x % Buffer.tilesize == 0) {
      spritenum = Buffer.getCurMap().getValue(ptx + 1, pty, 5);
      if ((Buffer.getCurMap().getValue(ptx + 1, pty, 3) == 1 || (spritenum > 0 && Buffer
          .getEnt(spritenum - 1).s.faction != fac)) && movement.Move.right == 1) {
        movement.Move.right = 0;
        movement.Move.opright = 1;
        newdirection = 1;
        // if(Buffer.Player().s.f/2 != 1) { Buffer.Player().s.f = 2 +
        // Buffer.anim_toggle; }
      }
      spritenum = Buffer.getCurMap().getValue(ptx - 1, pty, 5);
      if ((Buffer.getCurMap().getValue(ptx - 1, pty, 3) == 1 || (spritenum > 0 && Buffer
          .getEnt(spritenum - 1).s.faction != fac)) && movement.Move.left == 1) {
        movement.Move.left = 0;
        movement.Move.opleft = 1;
        newdirection = 1;
        // if(Buffer.Player().s.f/2 != 3) { Buffer.Player().s.f = 6 +
        // Buffer.anim_toggle; }
      }
    }

    // actual movement
    int d = Buffer.PixelSkip;

    if (movement.Move.up == 1 && Buffer.Player().s.y > 1) {
      Buffer.Player().s.y -= d;
      screen.Update(Buffer.Player().s.x, Buffer.Player().s.y);
      // if(Buffer.Player().s.f/2 != 0) { Buffer.Player().s.f = 0 +
      // Buffer.anim_toggle; }
    } else if (movement.Move.down == 1
        && Buffer.Player().s.y < (Buffer.getCurMap().getHeight() * Buffer.tilesize)
            - Buffer.tilesize) {
      Buffer.Player().s.y += d;
      screen.Update(Buffer.Player().s.x, Buffer.Player().s.y);
      // if(Buffer.Player().s.f/2 != 2) { Buffer.Player().s.f = 4 +
      // Buffer.anim_toggle; }
    } else if (movement.Move.left == 1 && Buffer.Player().s.x > 1) {
      Buffer.Player().s.x -= d;
      screen.Update(Buffer.Player().s.x, Buffer.Player().s.y);
      // if(Buffer.Player().s.f/2 != 3) { Buffer.Player().s.f = 6 +
      // Buffer.anim_toggle; }
    } else if (movement.Move.right == 1
        && Buffer.Player().s.x < (Buffer.getCurMap().getWidth() * Buffer.tilesize)
            - Buffer.tilesize) {
      Buffer.Player().s.x += d;
      screen.Update(Buffer.Player().s.x, Buffer.Player().s.y);
      // if(Buffer.Player().s.f/2 != 1) { Buffer.Player().s.f = 2 +
      // Buffer.anim_toggle; }
    }

    // finish old movement!

    else if (movement.Move.up == 2 && Buffer.Player().s.y > 1) {
      if (Buffer.Player().s.y % Buffer.tilesize != 0) {
        Buffer.Player().s.y -= d;
        screen.Update(Buffer.Player().s.x, Buffer.Player().s.y);
      } else {
        movement.Move.up = 0;
        newdirection = 1;
      }
    }

    else if (movement.Move.down == 2
        && Buffer.Player().s.y < (Buffer.getCurMap().getHeight() * Buffer.tilesize)
            - Buffer.tilesize) {
      if (Buffer.Player().s.y % Buffer.tilesize != 0) {
        Buffer.Player().s.y += d;
        screen.Update(Buffer.Player().s.x, Buffer.Player().s.y);
      } else {
        movement.Move.down = 0;
        newdirection = 1;
      }
    }

    else if (movement.Move.left == 2 && Buffer.Player().s.x > 1) {
      if (Buffer.Player().s.x % Buffer.tilesize != 0) {
        Buffer.Player().s.x -= d;
        screen.Update(Buffer.Player().s.x, Buffer.Player().s.y);
      } else {
        movement.Move.left = 0;
        newdirection = 1;
      }
    }

    else if (movement.Move.right == 2
        && Buffer.Player().s.x < (Buffer.getCurMap().getWidth() * Buffer.tilesize)
            - Buffer.tilesize) {
      if (Buffer.Player().s.x % Buffer.tilesize != 0) {
        Buffer.Player().s.x += d;
        screen.Update(Buffer.Player().s.x, Buffer.Player().s.y);
      } else {
        movement.Move.right = 0;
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
      if (movement.Move.up == 3) {
        movement.Move.up = 1;
      } else if (movement.Move.down == 3) {
        movement.Move.down = 1;
      } else if (movement.Move.left == 3) {
        movement.Move.left = 1;
      } else if (movement.Move.right == 3) {
        movement.Move.right = 1;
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

    for (int i = 0; i < Buffer.numEnts(); i++) {
      if (Buffer.getEnt(i).s.faction == 1) {
        f1lives = true;
      }
      if (Buffer.getEnt(i).s.faction > 1) {
        f2lives = true;
      }
    }

    if (f1lives && !f2lives) { // win
      // go directly to next map for now...
      // Rejuvenate HP and MP on force(and auto revive)
      rejuvenateAll();
      if (Buffer.mapRepeatable.equals("no")) {
        EventScriptEngine.WonBattle(Buffer.curMapName);
      }
      SwitchMap(Buffer.nextMap);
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
    Buffer.getCurMap().setValue(Buffer.Player().s.x / Buffer.tilesize,
        Buffer.Player().s.y / Buffer.tilesize, 5, (Buffer.playerIndex() + 1));
    if (checkFactionsAlive()) {

      movestring = Buffer.nextPlayer();
      resetMovement();

      screen.Update(Buffer.Player().s.x, Buffer.Player().s.y);
      mode = 0;
      atk_type = 0;
      JukeBox.PlayWalkTune();
    }
  }

  public void HandleStartScript(KeyEvent e) {
    int key = e.getKeyCode();
    /*
     * Conversation at the start of battle. TODO: Prompts are not implemented
     * yet!
     */
    if (key == KeyEvent.VK_A || key == KeyEvent.VK_D) {
      System.out.println("Startup key pressed");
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
      System.out.println("Error: Unsupported event type: " + current_event.type
          + ", in scriptfile.");
    }
  }

  public void keyPressed(KeyEvent e) {

    if (start_script) {
      HandleStartScript(e);
      return;
    }

    if (Buffer.Player().s.ai == true && mode < 5) {
      return;
    }

    /* key becomes "VK_<something>" */
    int key = e.getKeyCode();

    /* Arrow keys initiate movement by queueing direction */

    /* Overland walking controls */
    if (mode == 0) {
      if (key == KeyEvent.VK_UP && movement.Move.up != 1) {
        /*
         * "movement.Move.up != 1" prevents from queueing movement while the
         * sprite is already moving in the corresponding direction
         */
        movement.Move.up = 3;
        movement.Move.opup = 1;
        movement.Move.down = 0;
        Buffer.Player().s.f = 0 + Buffer.anim_toggle;
      } else if (key == KeyEvent.VK_DOWN && movement.Move.down != 1) {
        movement.Move.down = 3;
        movement.Move.opdown = 1;
        movement.Move.up = 0;
        Buffer.Player().s.f = 4 + Buffer.anim_toggle;
      } else if (key == KeyEvent.VK_LEFT && movement.Move.left != 1) {
        movement.Move.left = 3;
        movement.Move.opleft = 1;
        movement.Move.right = 0;
        Buffer.Player().s.f = 6 + Buffer.anim_toggle;
      } else if (key == KeyEvent.VK_RIGHT && movement.Move.right != 1) {
        movement.Move.right = 3;
        movement.Move.opright = 1;
        movement.Move.left = 0;
        Buffer.Player().s.f = 2 + Buffer.anim_toggle;
      }
    }

    /* Battle Menu Controls */
    else if (mode == 1) {
      if (key == KeyEvent.VK_UP) {
        if (bm_option < 4)
          bm_option = 0;
        else if (bm_option > 10) {
          bm_option--;
          spell_lv_choice = Buffer.Player().spell[bm_option - 10].level;
        }
      } else if (key == KeyEvent.VK_DOWN) {
        if (bm_option < 4)
          bm_option = 3;
        else if (bm_option > 9 && bm_option < 13) {
          if (Buffer.Player().spell[bm_option - 9] != null) {
            bm_option++;
            spell_lv_choice = Buffer.Player().spell[bm_option - 10].level;
          }
        }
      } else if (key == KeyEvent.VK_LEFT) {
        if (bm_option < 4)
          bm_option = 1;
        else if (bm_option > 9 && bm_option < 13) {
          if (spell_lv_choice > 1) {
            spell_lv_choice--;
            // System.out.println("--:" +spell_lv_choice);
          }
        }
      } else if (key == KeyEvent.VK_RIGHT) {
        if (bm_option < 4)
          bm_option = 2;
        else if (bm_option > 9 && bm_option < 13) {
          if (spell_lv_choice < Buffer.Player().spell[bm_option - 10].level) {
            spell_lv_choice++;
            // System.out.println("++:"+spell_lv_choice);
          }
        }
      }
    }

    /* Target Selection Controls */
    else if (mode == 2) {
      if (key == KeyEvent.VK_UP || key == KeyEvent.VK_LEFT) {
        if (bm_option > 0) {
          bm_option--;
        } else {
          bm_option = targets.length - 1;
        }
      } else if (key == KeyEvent.VK_DOWN || key == KeyEvent.VK_RIGHT) {
        bm_option++;
        bm_option = bm_option % targets.length;
      }
    }

    /*
     * SSC is not a browser, but F5 does invoke a screen refresh. Just in case
     * really ;)
     */
    if (key == KeyEvent.VK_F5) {
      this.paint(this.getGraphics());
    }

    // temporary win and lost conditions.
    else if (key == KeyEvent.VK_N) {
      EventScriptEngine.WonBattle(Buffer.curMapName);
      SwitchMap(Buffer.nextMap);
    } else if (key == KeyEvent.VK_R) {
      SwitchMap(Buffer.lastMapName);
    }

    else if (key == KeyEvent.VK_A || key == KeyEvent.VK_D) {

      if (mode == 0) { // this triggers zones and events, causing players to
                       // skip their turn...
        System.out.println("DetectTalk returns: " + Buffer.DetectTalk());
        if (Buffer.DetectTalk() < -10) {
          // if DetectTalk returns -10 or less, a zone is triggered.
          bm_option = 0;
          int mode = Zone.BattleFrameExecZoneAdj((Buffer.DetectTalk() + 10)
              * -1, this);
        } else if (Buffer.getCurMap().getValue(
            Buffer.Player().s.x / Buffer.tilesize,
            Buffer.Player().s.y / Buffer.tilesize, 5) == 0) {
          /* TODO: Finish remaining movement */
          mode = 1;
          bm_option = 0;
        }
      }

      /* Mode 1 selection (Attack/Ability/Item/Stay menu) */
      else if (mode == 1 && bm_option == 0) { /* Select Attack */
        targets = Buffer.getAdjacentEnts(true);
        if (targets.length > 0) {
          mode = 2;
          atk_type = 0;
        } // to targeting mode
        else {
          mode = 0;
        } // go back to mode 0 if nobody is in range
      } else if (mode == 1 && bm_option == 1) { /* Select Spell/Ability */
        bm_option = 0;
        if (Buffer.Player().spell[0] != null) {
          bm_option = 10;
          spell_lv_choice = Buffer.Player().spell[0].level;
        } else {
          mode = 0;
          // if(Buffer.Player().s.spell0 == null)
          // System.out.println("spell0 is null?");
        }
      } else if (mode == 1 && bm_option == 3 && Buffer.DetectTalk() > 0) {
        /* TODO: Add talk events. */
        mode = 7;
      } else if (mode == 1 && bm_option > 9 && bm_option < 14) {
        targets = Buffer.getAdjacentEnts((new Spell(
            Buffer.Player().spell[bm_option - 10].shortname, spell_lv_choice)));
        if (targets.length > 0
            && Buffer.Player().s.curmp > (new Spell(
                Buffer.Player().spell[bm_option - 10].shortname,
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

        if (Buffer.Player().s.range > 2 && atk_type == 0) {
          atk_type = 1;
        }

        if (atk_type == 0) {
          battle_anim = new MeleeSequencePanel(Buffer.Player(),
              Buffer.getEnt(getTarget()));
          cur_panel = battle_anim;
        }

        else if (atk_type == 1) {
          ranged_anim = new RangedSequencePanel(Buffer.Player(),
              Buffer.getEnt(getTarget()));
          cur_panel = ranged_anim;
        }

        else if (atk_type > 1 && atk_type < 6) {
          int[] targets = Buffer.getAdjacentEnts(Buffer.getEnt(getTarget()),
              -1, Buffer.Player().spell[atk_type - 2].area_size - 1, false);
          Entity[] targ_ents = new Entity[targets.length];
          for (int i = 0; i < targets.length; i++) {
            targ_ents[i] = Buffer.getEnt(targets[i]);
          }

          spell_anim = new SpellSequencePanel(Buffer.Player(), targ_ents,
              new Spell(Buffer.Player().spell[atk_type - 2].shortname,
                  spell_lv_choice));
          cur_panel = spell_anim;
        }

        cur_panel.setBounds(0, 0, Buffer.screenx * (int) (Buffer.ScaleRatio),
            (int) (Buffer.screeny * Buffer.ScaleRatio));
        c.add(cur_panel);

        this.paint(this.getGraphics());
        mode = 5;
        if (Buffer.Player().s.ai == true) {
          JukeBox.PlayBattleTune(1);
        } else {
          JukeBox.PlayBattleTune(0);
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
          if (Buffer.getEnt(Buffer.DetectTalk()).s.battleevent.equals("join")) {
            Buffer.getEnt(Buffer.DetectTalk()).s.faction = Buffer.Player().s.faction;
            Buffer.getEnt(Buffer.DetectTalk()).s.ai = false;
          }
          /* in this case. combat ends right after the talk */
          else if (Buffer.getEnt(Buffer.DetectTalk()).s.battleevent
              .equals("end combat")) {
            SwitchMap(Buffer.nextMap);
          }
        } else {
          System.out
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
    } else if (key == KeyEvent.VK_S) {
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
    } else if (key == KeyEvent.VK_F && mode == 0) {
      Buffer.Player().s.f = (Buffer.Player().s.f + 2) % 8;
    }
  }

  public void keyTyped(KeyEvent e) {
  }

  public void keyReleased(KeyEvent e) {

    int key = e.getKeyCode();

    // Releasing the arrow keys stops any future movement in that direction,
    // but finishes the current move to the next tile
    if (mode == 0) {
      if (key == KeyEvent.VK_UP) {
        movement.Move.up = 2;
        movement.Move.opup = 0;
        if (movement.Move.opdown == 1) {
          movement.Move.down = 1;
          movement.Move.up = 0;
        } else if (movement.Move.opright == 1) {
          movement.Move.left = 0;
          movement.Move.right = 3;
        } else if (movement.Move.opleft == 1) {
          movement.Move.left = 3;
          movement.Move.right = 0;
        }
      }

      if (key == KeyEvent.VK_DOWN) {
        movement.Move.down = 2;
        movement.Move.opdown = 0;
        if (movement.Move.opup == 1) {
          movement.Move.down = 0;
          movement.Move.up = 1;
        } else if (movement.Move.opright == 1) {
          movement.Move.left = 0;
          movement.Move.right = 3;
        } else if (movement.Move.opleft == 1) {
          movement.Move.left = 3;
          movement.Move.right = 0;
        }
      }

      if (key == KeyEvent.VK_LEFT) {
        movement.Move.left = 2;
        movement.Move.opleft = 0;
        if (movement.Move.opright == 1) {
          movement.Move.left = 0;
          movement.Move.right = 1;
        } else if (movement.Move.opup == 1) {
          movement.Move.down = 0;
          movement.Move.up = 3;
        } else if (movement.Move.opdown == 1) {
          movement.Move.down = 3;
          movement.Move.up = 0;
        }
      }

      if (key == KeyEvent.VK_RIGHT) {
        movement.Move.right = 2;
        movement.Move.opright = 0;
        if (movement.Move.opleft == 1) {
          movement.Move.left = 1;
          movement.Move.right = 0;
        } else if (movement.Move.opup == 1) {
          movement.Move.down = 0;
          movement.Move.up = 3;
        } else if (movement.Move.opdown == 1) {
          movement.Move.down = 3;
          movement.Move.up = 0;
        }
      }
    }
  }

  public void rejuvenateAll() {
    // cycle through team members, make hp and mp = max.
    for (int i = 0; i < Buffer.Party.size(); i++) {
      int hp_heal_limit = 7;
      if (Buffer.Party.get(i).s.curhp < hp_heal_limit) {
        Buffer.Party.get(i).s.curhp = hp_heal_limit;
        if (Buffer.Party.elementAt(i).s.maxhp < hp_heal_limit) {
          Buffer.Party.get(i).s.curhp = Buffer.Party.elementAt(i).s.maxhp;
        }
      }
      Buffer.Party.get(i).s.curmp = Buffer.Party.elementAt(i).s.maxmp;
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
    tempresp = SpeechFactory.makeSpeech(EventScriptEngine.Parse(entitytext),
        EventScriptEngine.getP());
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
      System.out.println(e.name + " " + e.next_event.elementAt(0));
      if (e.event_text.size() < 2) {
        if (e.next_event.elementAt(0).equals("-1"))
          return null;
        return Buffer.findEvent(e.next_event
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
