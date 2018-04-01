import event.GameEvent;
import static generators.DialogueBuilder.ProcessInput;
import static interface_elements.Notification.Add;
import static interface_elements.Notification.Expire;
import java.awt.*;
import java.awt.event.*;
import static java.awt.event.KeyEvent.VK_0;
import static java.awt.event.KeyEvent.VK_1;
import static java.awt.event.KeyEvent.VK_2;
import static java.awt.event.KeyEvent.VK_3;
import static java.awt.event.KeyEvent.VK_4;
import static java.awt.event.KeyEvent.VK_5;
import static java.awt.event.KeyEvent.VK_6;
import static java.awt.event.KeyEvent.VK_7;
import static java.awt.event.KeyEvent.VK_8;
import static java.awt.event.KeyEvent.VK_9;
import static java.awt.event.KeyEvent.VK_A;
import static java.awt.event.KeyEvent.VK_D;
import static java.awt.event.KeyEvent.VK_F4;
import static java.awt.event.KeyEvent.VK_F5;
import static java.awt.event.KeyEvent.VK_F8;
import static java.awt.event.KeyEvent.VK_S;
import static java.lang.Integer.parseInt;
import static java.lang.Math.random;
import static java.lang.System.getProperty;
import static java.lang.System.out;
import java.util.Hashtable;
import java.util.Vector;
import javax.swing.*;
import static parsing.StringExtraction.getCharName;
import roles.Personality;
import static speech.SpeechFactory.makeSpeech;

/*
 WalkFrame.java
 (c)1999-2008 SSC Development Team
 Functions:
 -Managing the Game Walkabout GUI and input as a whole.
 Allowed Dependencies: WalkPanel.java
 */

public class WalkFrame extends JFrame implements ActionListener, KeyListener,
    WindowFocusListener {

  Container c = getContentPane();

  javax.swing.Timer timer;
  private JTextField prompt;

  WalkPanel screen;

  private Personality activePersonality;

  /*
   * Mode var: 0 = just walking around. 1 = talking to nearest entity
   */
  private static int shopping = 0;

  public static int Shopping() {
    return shopping;
  }

  private static int mode = 0;

  public static int Mode() {
    return mode;
  }

  /* Flags Adder!! */
  private static String tempresp = "";
  private static boolean bigtext = false;
  private static int contextmenu = 0;
  private static Entity activeEnt = null;
  public static int HighlightedEnt = 0;

  public static String TempResp() {
    return tempresp;
  }

  public static Entity activeEnt() {
    return activeEnt;
  }

  public static boolean BigText() {
    return bigtext;
  }

  public static boolean ShowStats() {
    if (Option.equals("Stats")) {
      return true;
    }
    return false;
  }

  public static int ContextMenu() {
    return contextmenu;
  }

  /* Constructor */
  public WalkFrame(WalkMap cur_map) {
    this.setVisible(false);

    if (playerIndex() > numEnts() - 1) {
            firstPlayer();
    }

    // this.init();
    this.setDefaultCloseOperation(EXIT_ON_CLOSE);

    screen = new WalkPanel(cur_map, Player().s.x, Player().s.y);

    timer = new javax.swing.Timer(TimerDelay, this); // Timer
                                                            // delay.TWEAKABLE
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
  }

  /* initialization after map switches */
  public void init() {
        out.println("Set Player location: " + Player().s.x + " "
        + Player().s.y);
    screen = new WalkPanel(getCurMap(), Player().s.x,
        Player().s.y);

    javax.swing.Timer timer = new javax.swing.Timer(TimerDelay, this); // Timer
                                                                              // delay.
                                                                              // TWEAKABLE
    JTextField prompt = new JTextField("");

    screen.setBounds(0, 0, (int) (screenx * ScaleRatio),
        (int) (screeny * ScaleRatio));

    c.setLayout(null);

    c.add(screen);
    c.add(prompt);

    // Buffer.filterZones();
        Init();

    prompt.addKeyListener(this);
    this.addWindowFocusListener(this);

    this.setVisible(true);

        PlayWalkTune();
    startAnimation();
        out.println("Set Player location: " + Player().s.x + " "
        + Player().s.y);

    String start_file = cur_script
        .getProperty("start.eventfile", "none");
    if (!(start_file.equals("none"))) {
            initGameEventFile(getProperty("user.dir") + "/events/"
          + start_file);
    }
    String start_event = cur_script.getProperty("start.event", "none");
    String start_once = cur_script
        .getProperty("start.once_only", "true");
    if (!(start_event.equals("none"))) {
      if (! IsMapVisited(curMapName)
          || start_once.equals("true")) {
                VisitMap(curMapName);
        nextEvent = ResolveEvent(findEvent(start_event));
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

        firstPlayer();

    c.remove(screen);
    c.remove(prompt);

        cur_script.clear(); // TODO: build a better script caching system
                               // using Hashtables?

        initMap(1, this, mapname);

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

  public int chk1(int a) // tiny math
  {
    if (a == 1) {
      return (1);
    }
    return (0);
  }

  private int last_zone_x = 0;
  private int last_zone_y = 0;

  int pixelskips[] = { 1, 2, 3, 4, 6, 8, 12, 16, 24, 48 };

  /* This function modifies the entity movement on the walkabout map only. */
  public int getPixelSkip() {
    int p = PixelSkip;
    int slot = 0;
    for (int i = 0; i < pixelskips.length; i++) {
      if (pixelskips[i] == p) {
        slot = i;
      }
    }

    if (Player().s.curhp * 3 < Player().s.maxhp * 2) {
      slot -= 1;
      if (  Player().s.curhp * 3 < Player().s.maxhp) {
        slot -= 1;
        if (    Player().s.curhp * 10 < Player().s.maxhp) {
          slot -= 1;
          if (      Player().s.curhp == 1 && Player().s.maxhp > 20) {
            slot -= 1;
          }
        }
      }
    }

    if (slot > 9) {
      slot = 9;
    } else if (slot < 0) {
      slot = 0;
    }

    return pixelskips[slot];
  }

  public void actionPerformed(ActionEvent e) {

    // System.out.println("Set PlayerQ location: "+Buffer.StartX+" "+Buffer.Player().s.x+" "+Buffer.Player().s.y);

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

    int newdirection = 0;

    // block next movement if obstructed!

    int px = Player().s.x;
    int py = Player().s.y;
    int bt = tilesize;

    int ptx = px / bt; // player tx
    int pty = py / bt; // player ty
    int fac = Player().s.faction;
    int spritenum = 0;
    int zonenum = 0;

    if (MoveStringIsActive()) {
      if (py % bt == 0) {
        if (px % bt == 0) {
                    ProcessMoveString();
        }
      }
    } else {
      if (py % bt == 0) {
        if (px % bt == 0) {

          zonenum = getZone(ptx, pty);
          /* Zone handling */
          if (ptx != last_zone_x || pty != last_zone_y) {
                        out.println(ptx + " " + pty + " " + zonenum);
                        WalkFrameExecZone(zonenum, ptx, pty, this, false);
                        Expire();

            last_zone_x = ptx;
            last_zone_y = pty;

            /* Poison mechanism on walkabout map */
            Hashtable<String, Integer> stat = Player().s.status;
            if (stat.containsKey("Poisoned")) {
              if (          random() * 100 < stat.get("Poisoned")) {
                                Player().s.curhp -= 1;
                if (            Player().s.curhp < 1) {
                                    Player().s.curhp = 1;
                } else {
                                    Add(this.getGraphics(),
                                    Player().s.name + " received 1 poison damage.");
                }
              }
            }

            /*
             * Recalculate position variables, because the zone could have been
             * doing a mapswitch or teleport here.
             */
            px =        Player().s.x;
            py =        Player().s.y;
            ptx = px / bt; // player tx
            pty = py / bt; // player ty
          }
        }

        spritenum = getCurMap().getValue(ptx, pty - 1, 5);
        if ((   getCurMap().getValue(ptx, pty - 1, 3) == 1 || spritenum > 0)
            &&  up == 1) {
                    up = 0;
                    opup = 1;
          newdirection = 1;
        }
        spritenum = getCurMap().getValue(ptx, pty + 1, 5);
        if ((   getCurMap().getValue(ptx, pty + 1, 3) == 1 || spritenum > 0)
            &&  down == 1) {
                    down = 0;
                    opdown = 1;
          newdirection = 1;
        }
      }

      if (px % bt == 0) {
        spritenum = getCurMap().getValue(ptx + 1, pty, 5);
        if ((   getCurMap().getValue(ptx + 1, pty, 3) == 1 || spritenum > 0)
            &&  right == 1) {
                    right = 0;
                    opright = 1;
          newdirection = 1;
        }
        spritenum = getCurMap().getValue(ptx - 1, pty, 5);
        if ((   getCurMap().getValue(ptx - 1, pty, 3) == 1 || spritenum > 0)
            &&  left == 1) {
                    left = 0;
                    opleft = 1;
          newdirection = 1;
        }
      }

      // just added.
      if (newdirection == 1) {
        if (    up == 3) {
                    up = 1;
        } else if (down == 3) {
                    down = 1;
        } else if (left == 3) {
                    left = 1;
        } else if (right == 3) {
                    right = 1;
        }
        newdirection = 0;
      }
    }

    // actual movement
    int d = getPixelSkip();

    if (up == 1 && py > 1) {
      py -= d;
    } else if (down == 1
        && py < (getCurMap().getHeight() * bt) - bt) {
      py += d;
    } else if (left == 1 && px > 1) {
      px -= d;
    } else if (right == 1
        && px < (getCurMap().getWidth() * bt) - bt) {
      px += d;
    }

    // finish old movement!

    else if (up == 2 && py > 1) {
      if (py % bt != 0) {
        py -= d;
      }
      if (py % bt == 0) {
                up = 0;
        newdirection = 1;
      }
    }

    else if (down == 2
        && py < (getCurMap().getHeight() * bt) - bt) {
      if (py % bt != 0) {
        py += d;
      }
      if (py % bt == 0) {
                down = 0;
        newdirection = 1;
      }
    }

    else if (left == 2 && px > 1) {
      if (px % bt != 0) {
        px -= d;
      }
      if (px % bt == 0) {
                left = 0;
        newdirection = 1;
      }
    }

    else if (right == 2
        && px < (getCurMap().getWidth() * bt) - bt) {
      if (px % bt != 0) {
        px += d;
      }
      if (px % bt == 0) {
                right = 0;
        newdirection = 1;
      }
    } else {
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

    screen.Update(px, py);
    screen.repaint();
  }

  /* Launch a shop on this panel. */
  private void StartShop(String shoptype) {
        createShop(curMapName, shoptype);
    shopping = 1;
  }

  private void StartShop(Vector<String> shoptype) {
    if (shoptype.size() == 1) {
      StartShop(shoptype.get(0));
    }

    if (shoptype.size() > 1) {
            createShop(curMapName, shoptype);
      shopping = 1;
    }
  }

  private void StartText(String entitytext) {
    tempresp = makeSpeech(Parse(entitytext),
        getP());
  }

  int promptchoice = 0;

  private void StartPrompt(GameEvent e) {
    tempresp = makeSpeech(Parse(e.event_text.elementAt(0)),
        getP());
        text = (Vector<String>) e.event_text.clone();
        next = (Vector<String>) e.next_event.clone();
    /*
     * This part eliminates prompt options that are empty due to a
     * non-triggering if statement.
     */
    int i=0;
    while (i < text.size()) {
      if (  Parse(text.get(i)) == "") {
                out.println("removing: "+text.get(i) + " ");
                text.remove(i);
                next.remove(i);
      } else {
        i++;
      }
    }
        dtext = makeSpeech(filterTildeAndBrackets(text),
        getP());
        setMode("prompt");
  }

  GameEvent activeEvent;
  GameEvent nextEvent;

  public void resetEventState() {
    activeEvent = null;
    nextEvent = null;
    mode = 0;
    tempresp = "";
    activeEnt = null;
  }

  public GameEvent NextEvent(GameEvent e) {
    if (e.next_event.elementAt(0).equals("-1")) {
      return null;
    }
    return findEvent(e.next_event.elementAt(0));
  }

  public GameEvent GoToNextEvent(GameEvent e) {
    if (NextEvent(e) != null) {
      return ResolveEvent(NextEvent(e));
    } else {
      mode = 0;
      return null;
    }
  }

  public GameEvent ResolveEvent(GameEvent e) {
    // set variables etc. accordingly for this event.
    mode = 1;
    bigtext = false;
    if (e == null) {
      resetEventState();
      return null;
    }

        switch (e.type) {
            case "end":
                resetEventState();
                return null;
            case "notify":
                String charname = getCharName(e.event_text
                        .get(0));
                if (InParty(charname) || charname.length() == 0) {
                    Add(this.getGraphics(), e.event_text.get(0));
                    stripZoneNumber();
                }
                return GoToNextEvent(e);
            case "open_door":
            case "opendoor":
                {
                    int zonenum = parseInt(e.event_text.elementAt(0));
                    getCurMap().setObsInZone(zonenum, 0);
                    getCurMap().setTileInZone(zonenum, 2, 0);
                    // open_door removes the tile in the third layer (hopefully a door!)
                    return GoToNextEvent(e);
                }
            case "remove_obs":
            case "removeobs":
                {
                    int zonenum = parseInt(e.event_text.elementAt(0));
                    getCurMap().setObsInZone(zonenum, 0);
                    return GoToNextEvent(e);
                }
            case "add_obs":
            case "addobs":
                {
                    int zonenum = parseInt(e.event_text.elementAt(0));
                    getCurMap().setObsInZone(zonenum, 1);
                    return GoToNextEvent(e);
                }
            case "set_tiles":
            case "settiles":
                {
                    int zonenum = parseInt(e.event_text.elementAt(0));
                    int layer = parseInt(e.event_text.elementAt(1));
                    int tilenum = parseInt(e.event_text.elementAt(2));
                    getCurMap().setTileInZone(zonenum, layer, tilenum);
                    return GoToNextEvent(e);
                }
            case "shop":
                StartShop(e.event_text);
                out.println("shop started: " + shopping);
                return NextEvent(e);
            case "prompt":
                if (!((e.event_text.get(0)).contains("::")) && activeEnt != null) {
                    out.println("Appending " + activeEnt.s.name
                            + " to prompt eventtext.");
                    e.event_text.set(0, activeEnt.s.name + "::" + e.event_text.get(0));
                    out.println(e.event_text.get(0));
                }
                StartPrompt(e);
                out.println(e.name + " " + e.next_event.elementAt(0));
                return NextEvent(e);
            case "text":
                out.println("trying to append to " + e.event_text.get(0));
                if (!((e.event_text.get(0)).contains("::")) && activeEnt != null) {
                    out.println("Appending " + activeEnt.s.name
                            + " to text eventtext.");
                    e.event_text.set(0, activeEnt.s.name + "::" + e.event_text.get(0));
                }
                StartText(e.event_text.elementAt(0));
                out.println(e.name + " " + e.next_event.elementAt(0));
                if (e.event_text.size() < 2) {
                    return NextEvent(e);
                } else {
                    out.println("Making a follow-up text event");
                    GameEvent f = new GameEvent();
                    f.next_event = e.next_event;
                    f.type = e.type;
                    f.name = e.name;
                    f.event_text = (Vector<String>) e.event_text.clone();
                    f.event_text.remove(0);
                    return f;
                }
            case "join":
                StartText(e.event_text.elementAt(0));
                addPartyMember(e.event_text.elementAt(1));
                return GoToNextEvent(e);
        // TODO: implement
            case "camera":
                break;
            case "switch":
                for (int i = 0; i < e.event_text.size(); i++) {
                    if (BranchParse(e.event_text.elementAt(i))) {
                        if (e.next_event.elementAt(i).equals("-1")) {
                            mode = 0;
                            return null;} else {
                            activeEvent = findEvent(e.next_event
                                    .elementAt(i));
                            return ResolveEvent(activeEvent);
                        }
                    }
                }
                /* No branch was triggered, so we end the sequence */
                mode = 0; return null;
            case "random":
                double selected = random() * e.event_text.size();
                // System.out.println("Random gives: "+selected+", size="+e.event_text.size());
                return ResolveEvent(findEvent(e.next_event
                        .elementAt((int) selected)));
            case "bigtext":
                out.println("texts/" + e.event_text.elementAt(0));
                tempresp = loadText("texts/" + e.event_text.elementAt(0));
                bigtext = true;
                return NextEvent(e);
            case "mapswitch":
                String target = e.event_text.elementAt(0);
                if (IsBattleNeeded(target) == false) {
                    target = GetNextMapName(target);
                }
                if (target == null) {
                    out.println("Error: Event " + e.name
                            + " has no target map defined for the mapswitch. Ignoring...");
                    return null;
                }
                mode = 0;
                SwitchMap(target);
                break;
            case "trap":
                resolveTrap(e.event_text.get(0));
                return GoToNextEvent(e);
            default:
                break;
        }
    return null;
  }

  public void resolveTrap(String trapname) {
    /* TODO: Write!! */
        out.println("resolveTrap");
    int id = getTrapId(trapname);

    String targets = Targets(id);
    if (targets.equals("all")) {
      for (int i = 0; i < Party.size(); i++) {
                applyTrap(trapname, Party.get(i).s);
      }
    } else {
      int num_targets = parseInt(targets);
      if (num_targets > Party.size()) {
        num_targets = Party.size();
      }
      for (int i = 0; i < num_targets; i++) {
                applyTrap(trapname, Party.get(i).s);
      }

    }
  }

  private void EnableContextMenu() {
    contextmenu = 1;
        Option = "Status";
        Screen = "MainMenu";
  }

  /*
   * KEYBOARD BUTTON HANDLING
   */

  public boolean activePersonality() {
    if (activeEnt != null) {
      if (activeEnt.p != null) {
        return true;
      }
    }
    return false;
  }

  public void keyPressed(KeyEvent e) {

    // System.out.println("KeyPress: "+KeyEvent.getKeyText(e.getKeyCode())+", mode = "+mode);

    /* key becomes "VK_<something>" */
    int key = e.getKeyCode();

    /* Arrow keys initiate movement by queueing direction */

    if (mode == 0) {
            WalkAroundKeyPress(e);

      /* Shortcut buttons. */
      if (key == VK_F5) {
        this.paint(this.getGraphics());
      } else if (key == VK_F4) {
                QuickSave();
      } else if (key == VK_F8) {
                QuickLoad();
        int px = Player().s.x;
        int py = Player().s.y;
        SwitchMap(curMapName);
                Player().s.x = px;
                Player().s.y = py;
      }
    }

    if (mode == 0) {

      int choice = 0;

      switch (key) {
      case  VK_1:
        choice = 1;
        break;
      case  VK_2:
        choice = 2;
        break;
      case  VK_3:
        choice = 3;
        break;
      case  VK_4:
        choice = 4;
        break;
      case  VK_5:
        choice = 5;
        break;
      case  VK_6:
        choice = 6;
        break;
      case  VK_7:
        choice = 7;
        break;
      case  VK_8:
        choice = 8;
        break;
      case  VK_9:
        choice = 9;
        break;
      case  VK_0:
        choice = 10;
        break;
      }

      if (choice > 0 && choice < Party.size()) {
        int temp_x = Player().s.x;
        int temp_y = Player().s.y;

        Entity ent = Party.get(choice);
                Party.insertElementAt(ent, 0);
                Party.remove(choice + 1);

        SwitchMap(curMapName);
                Player().s.x = temp_x;
                Player().s.y = temp_y;

      }
    }

    if (mode == 1) {
      if (ContextMenu() > 0) {
        contextmenu = handleKeyEvent(e);

        if (contextmenu == 2) {
          SwitchMap(curMapName);
                    Player().s.x = temp_x;
                    Player().s.y = temp_y;
          contextmenu = 0;
        }
        if (contextmenu == 0) {
          mode = 0;
        }
        return;
      } else if (shopping == 1) {
                ResolveShopNavigation(e);
      } else if (getMode().equals("prompt")) {
        boolean triggered = false;
        int vklist[] = { VK_1, VK_2, VK_3, VK_4, VK_5, VK_6, VK_7, VK_8, VK_9};
        for (int i = 1; i < 10; i++) {
          if (key == vklist[i - 1] && i < text.size()) {
            if (        next.elementAt(i).equals("-1")) {
              nextEvent = null;
            } else {
              if (          next.elementAt(i).equals("-1")) {
                nextEvent = null;
              } else {
                nextEvent =     findEvent(next.elementAt(i));
              }
            }
                        setMode("");
            triggered = true;
                        applyEffects(text.elementAt(i));
                        out.println("prompt trigger at " + i);
          }
        }
        if (triggered) {
          if (nextEvent != null) {
            activeEvent = nextEvent;
            nextEvent = ResolveEvent(activeEvent);
          } else {
            resetEventState();
          }
        }
        /*
         * Return statement here, because only the numerical keys should work
         * when prompting.
         */
        return;
      }
    }

    if (key == VK_A || key == VK_D) {

            Screen = "MainMenu"; // always remove the stats page and
                                       // ensure it doesn't
      // return unless called upon.

      /* Thanks to Elvenfyre for this functionality. */
      if (shopping == 1) {
        if (    menuplace == 4) {
          mode = 0;
          shopping = 0;
          if (activePersonality()) {
                        ProcessInput(activeEnt.p);
          }
        } else {
                    ResolveShoppingAction();
        }
      } else {
        if (mode == 1) {
          if (activePersonality()) {
                        out.println("Personality active.");
                        ProcessInput(activeEnt.p);
            activeEnt.loadEvent("personality");
            ResolveEvent(activeEnt.interactevent);
          }
          if (nextEvent != null) {
                        out.println("next event triggered: " + nextEvent.name);
            activeEvent = nextEvent;
            nextEvent = ResolveEvent(activeEvent);
          } else {
                        out.println("No next event present?");
            resetEventState();
          }
        } else if (mode == 0 && DetectTalk() >= 0) {
          mode = 1;

          activeEnt = getEnt(DetectTalk());

                    out.println("talking...");

          if (activePersonality()) {
            activeEnt.loadEvent("personality"); // load a new interactevent
          }

          if (activeEnt.interactevent != null) {
                        out.println("ActiveEnt event triggered: "
                + activeEnt.interactevent.type);
            activeEvent = activeEnt.interactevent;

            nextEvent = ResolveEvent(activeEnt.interactevent);
            // ResolveEvent(DialogueBuilder.GenerateDialogueEvent(activeEnt.p));
          } else if (activeEvent != null) {
            nextEvent = ResolveEvent(activeEvent);
            // System.out.println("next event will be event " + nextEvent.name);

          } else {
            String entitytext = activeEnt.s.resptext;
            if (entitytext.startsWith("shop")) {
              String[] chunks = entitytext.split(",");
              if (chunks.length > 1) {
                                out.println(entitytext + " " + chunks[1]);
                StartShop(chunks[1]);
              } else {
                StartShop("weapons");
              }
            } else {
              if (!entitytext.contains("::")) {
                                out.println("Appending " + activeEnt.s.name
                    + " to entitytext.");
                entitytext = activeEnt.s.name + "::" + entitytext;
              }

              /* Adjusted Flags Adder */
              tempresp =    makeSpeech(Parse(entitytext),
                            getP());
            }
          }
        } else if (mode == 0 && DetectTalk() < -10) {
          // if DetectTalk returns -10 or less, a zone is triggered.
          int zone_x = Player().s.x / tilesize; // player tx
          int zone_y = Player().s.y / tilesize; // player ty

          if (      Player().s.f / 2 == 0) {
            zone_y -= 1;
          } else if (Player().s.f / 2 == 1) {
            zone_x += 1;
          } else if (Player().s.f / 2 == 2) {
            zone_y += 1;
          } else {
            zone_x -= 1;
          }

                    WalkFrameExecZone((DetectTalk() + 10) * -1, zone_x,
              zone_y, this, true);
        }
      }
    } else if (key == VK_S) // Cancel button
    {
      if (mode == 0) {
        mode = 1;
        EnableContextMenu();
        HighlightedEnt = 0;
      } else if (shopping == 0) {
        if (activePersonality()) {
                    ProcessInput(activeEnt.p);
        }
        mode = 0;
        contextmenu = 0;
      } else {
        // Useful but shallow routines for getting back in the shop system ;)
        if (    menuplace == 3) {
                    menuplace = 4;
        }
        if (    menuplace == 5 || menuplace == 51) {
                    menuplace = 3;
        } else if (menuplace == 6 || menuplace == 10
            ||  menuplace == 11 || menuplace == 13) {
                    menuplace = 7;
        } else if (menuplace == 52) {
                    menuplace = 51;
        } else if (menuplace == 53) {
                    menuplace = 54;
        }
      }
      // END ELVENS INSERTION
    }
  }

  public void keyTyped(KeyEvent e) {
  }

  public void keyReleased(KeyEvent e) {
        WalkAroundKeyRelease(e);
  }

  public void Refocus() {
    prompt.requestFocus();
  }

  /* Start animation routine on focus */
  public void windowGainedFocus(WindowEvent e) {
    Refocus();
    timer.start();
  }

  /* Halt animation routine on unfocus */
  public void windowLostFocus(WindowEvent e) {
    timer.stop();
  }

}
