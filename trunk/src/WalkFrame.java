import interface_elements.Notification;

import java.awt.*;
import java.awt.event.*;
import java.util.Arrays;
import java.util.Enumeration;
import java.util.Hashtable;
import java.util.Vector;

import javax.swing.*;

import event.GameEvent;
import generators.DialogueBuilder;
import roles.Personality;
import speech.SpeechFactory;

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
    if (ContextMenu.Option.equals("Stats")) {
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

    if (Buffer.playerIndex() > Buffer.numEnts() - 1) {
      Buffer.firstPlayer();
    }

    // this.init();
    this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

    screen = new WalkPanel(cur_map, Buffer.Player().s.x, Buffer.Player().s.y);

    timer = new javax.swing.Timer(Buffer.TimerDelay, this); // Timer
                                                            // delay.TWEAKABLE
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
  }

  /* initialization after map switches */
  public void init() {
    System.out.println("Set Player location: " + Buffer.Player().s.x + " "
        + Buffer.Player().s.y);
    screen = new WalkPanel(Buffer.getCurMap(), Buffer.Player().s.x,
        Buffer.Player().s.y);

    javax.swing.Timer timer = new javax.swing.Timer(Buffer.TimerDelay, this); // Timer
                                                                              // delay.
                                                                              // TWEAKABLE
    JTextField prompt = new JTextField("");

    screen.setBounds(0, 0, (int) (Buffer.screenx * Buffer.ScaleRatio),
        (int) (Buffer.screeny * Buffer.ScaleRatio));

    c.setLayout(null);

    c.add(screen);
    c.add(prompt);

    // Buffer.filterZones();
    JukeBox.Init();

    prompt.addKeyListener(this);
    this.addWindowFocusListener(this);

    this.setVisible(true);

    JukeBox.PlayWalkTune();
    startAnimation();
    System.out.println("Set Player location: " + Buffer.Player().s.x + " "
        + Buffer.Player().s.y);

    String start_file = Buffer.cur_script
        .getProperty("start.eventfile", "none");
    if (!(start_file.equals("none"))) {
      Lib_Util.initGameEventFile(System.getProperty("user.dir") + "/events/"
          + start_file);
    }
    String start_event = Buffer.cur_script.getProperty("start.event", "none");
    String start_once = Buffer.cur_script
        .getProperty("start.once_only", "true");
    if (!(start_event.equals("none"))) {
      if (!EventScriptEngine.IsMapVisited(Buffer.curMapName)
          || start_once.equals("true")) {
        EventScriptEngine.VisitMap(Buffer.curMapName);
        nextEvent = ResolveEvent(Buffer
            .findEvent(start_event));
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

    Buffer.firstPlayer();

    c.remove(screen);
    c.remove(prompt);

    Buffer.cur_script.clear(); // TODO: build a better script caching system
                               // using Hashtables?

    Lib_Map.initMap(1, this, mapname);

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
    int p = Buffer.PixelSkip;
    int slot = 0;
    for (int i = 0; i < pixelskips.length; i++) {
      if (pixelskips[i] == p) {
        slot = i;
      }
    }

    if (Buffer.Player().s.curhp * 3 < Buffer.Player().s.maxhp * 2) {
      slot -= 1;
      if (Buffer.Player().s.curhp * 3 < Buffer.Player().s.maxhp) {
        slot -= 1;
        if (Buffer.Player().s.curhp * 10 < Buffer.Player().s.maxhp) {
          slot -= 1;
          if (Buffer.Player().s.curhp == 1 && Buffer.Player().s.maxhp > 20) {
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

    int newdirection = 0;

    // block next movement if obstructed!

    int px = Buffer.Player().s.x;
    int py = Buffer.Player().s.y;
    int bt = Buffer.tilesize;

    int ptx = px / bt; // player tx
    int pty = py / bt; // player ty
    int fac = Buffer.Player().s.faction;
    int spritenum = 0;
    int zonenum = 0;

    if (Interactions.MoveStringIsActive()) {
      if (py % bt == 0) {
        if (px % bt == 0) {
          Interactions.ProcessMoveString();
        }
      }
    } else {
      if (py % bt == 0) {
        if (px % bt == 0) {

          zonenum = Buffer.getZone(ptx, pty);
          /* Zone handling */
          if (ptx != last_zone_x || pty != last_zone_y) {
            System.out.println(ptx + " " + pty + " " + zonenum);
            Zone.WalkFrameExecZone(zonenum, ptx, pty, this, false);
            interface_elements.Notification.Expire();

            last_zone_x = ptx;
            last_zone_y = pty;

            /* Poison mechanism on walkabout map */
            Hashtable<String, Integer> stat = Buffer.Player().s.status;
            if (stat.containsKey("Poisoned")) {
              if (Math.random() * 100 < stat.get("Poisoned").intValue()) {
                Buffer.Player().s.curhp -= 1;
                if (Buffer.Player().s.curhp < 1) {
                  Buffer.Player().s.curhp = 1;
                } else {
                  interface_elements.Notification.Add(this.getGraphics(),
                      Buffer.Player().s.name + " received 1 poison damage.");
                }
              }
            }

            /*
             * Recalculate position variables, because the zone could have been
             * doing a mapswitch or teleport here.
             */
            px = Buffer.Player().s.x;
            py = Buffer.Player().s.y;
            ptx = px / bt; // player tx
            pty = py / bt; // player ty
          }
        }

        spritenum = Buffer.getCurMap().getValue(ptx, pty - 1, 5);
        if ((Buffer.getCurMap().getValue(ptx, pty - 1, 3) == 1 || spritenum > 0)
            && Interactions.up == 1) {
          Interactions.up = 0;
          Interactions.opup = 1;
          newdirection = 1;
        }
        spritenum = Buffer.getCurMap().getValue(ptx, pty + 1, 5);
        if ((Buffer.getCurMap().getValue(ptx, pty + 1, 3) == 1 || spritenum > 0)
            && Interactions.down == 1) {
          Interactions.down = 0;
          Interactions.opdown = 1;
          newdirection = 1;
        }
      }

      if (px % bt == 0) {
        spritenum = Buffer.getCurMap().getValue(ptx + 1, pty, 5);
        if ((Buffer.getCurMap().getValue(ptx + 1, pty, 3) == 1 || spritenum > 0)
            && Interactions.right == 1) {
          Interactions.right = 0;
          Interactions.opright = 1;
          newdirection = 1;
        }
        spritenum = Buffer.getCurMap().getValue(ptx - 1, pty, 5);
        if ((Buffer.getCurMap().getValue(ptx - 1, pty, 3) == 1 || spritenum > 0)
            && Interactions.left == 1) {
          Interactions.left = 0;
          Interactions.opleft = 1;
          newdirection = 1;
        }
      }

      // just added.
      if (newdirection == 1) {
        if (Interactions.up == 3) {
          Interactions.up = 1;
        } else if (Interactions.down == 3) {
          Interactions.down = 1;
        } else if (Interactions.left == 3) {
          Interactions.left = 1;
        } else if (Interactions.right == 3) {
          Interactions.right = 1;
        }
        newdirection = 0;
      }
    }

    // actual movement
    int d = getPixelSkip();

    if (Interactions.up == 1 && py > 1) {
      py -= d;
    } else if (Interactions.down == 1
        && py < (Buffer.getCurMap().getHeight() * bt) - bt) {
      py += d;
    } else if (Interactions.left == 1 && px > 1) {
      px -= d;
    } else if (Interactions.right == 1
        && px < (Buffer.getCurMap().getWidth() * bt) - bt) {
      px += d;
    }

    // finish old movement!

    else if (Interactions.up == 2 && py > 1) {
      if (py % bt != 0) {
        py -= d;
      }
      if (py % bt == 0) {
        Interactions.up = 0;
        newdirection = 1;
      }
    }

    else if (Interactions.down == 2
        && py < (Buffer.getCurMap().getHeight() * bt) - bt) {
      if (py % bt != 0) {
        py += d;
      }
      if (py % bt == 0) {
        Interactions.down = 0;
        newdirection = 1;
      }
    }

    else if (Interactions.left == 2 && px > 1) {
      if (px % bt != 0) {
        px -= d;
      }
      if (px % bt == 0) {
        Interactions.left = 0;
        newdirection = 1;
      }
    }

    else if (Interactions.right == 2
        && px < (Buffer.getCurMap().getWidth() * bt) - bt) {
      if (px % bt != 0) {
        px += d;
      }
      if (px % bt == 0) {
        Interactions.right = 0;
        newdirection = 1;
      }
    } else {
      newdirection = 1;
    }

    if (newdirection == 1) {
      if (Interactions.up == 3) {
        Interactions.up = 1;
      } else if (Interactions.down == 3) {
        Interactions.down = 1;
      } else if (Interactions.left == 3) {
        Interactions.left = 1;
      } else if (Interactions.right == 3) {
        Interactions.right = 1;
      }
    }

    screen.Update(px, py);
    screen.repaint();
  }

  /* Launch a shop on this panel. */
  private void StartShop(String shoptype) {
    ShopPanel.createShop(Buffer.curMapName, shoptype);
    shopping = 1;
  }

  private void StartShop(Vector<String> shoptype) {
    if (shoptype.size() == 1) {
      StartShop(shoptype.get(0));
    }

    if (shoptype.size() > 1) {
      ShopPanel.createShop(Buffer.curMapName, shoptype);
      shopping = 1;
    }
  }

  private void StartText(String entitytext) {
    tempresp = SpeechFactory.makeSpeech(EventScriptEngine.Parse(entitytext),
        EventScriptEngine.getP());
  }

  int promptchoice = 0;

  private void StartPrompt(GameEvent e) {
    tempresp = SpeechFactory.makeSpeech(
        EventScriptEngine.Parse(e.event_text.elementAt(0)),
        EventScriptEngine.getP());
    Interactions.text = (Vector<String>) e.event_text.clone();
    Interactions.next = (Vector<String>) e.next_event.clone();
    /*
     * This part eliminates prompt options that are empty due to a
     * non-triggering if statement.
     */
    int i=0;
    while (i < Interactions.text.size()) {
      if (EventScriptEngine.Parse(Interactions.text.get(i)) == "") {
        System.out.println("removing: "+Interactions.text.get(i) + " ");
        Interactions.text.remove(i);
        Interactions.next.remove(i);
      } else {
        i++;
      }
    }
    Interactions.dtext = SpeechFactory.makeSpeech(
        EventScriptEngine.filterTildeAndBrackets(Interactions.text),
        EventScriptEngine.getP());
    Interactions.setMode("prompt");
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
    return Buffer.findEvent(e.next_event.elementAt(0));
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

    if (e.type.equals("end")) {
      resetEventState();
      return null;
    } else if (e.type.equals("notify")) {
      String charname = parsing.StringExtraction.getCharName(e.event_text
          .get(0));
      if (Buffer.InParty(charname) || charname.length() == 0) {
        Notification.Add(this.getGraphics(), e.event_text.get(0));
        Buffer.stripZoneNumber();
      }
      return GoToNextEvent(e);
    } else if (e.type.equals("open_door") || e.type.equals("opendoor")) {
      int zonenum = Integer.parseInt(e.event_text.elementAt(0));
      Buffer.getCurMap().setObsInZone(zonenum, 0);
      Buffer.getCurMap().setTileInZone(zonenum, 2, 0);
      // open_door removes the tile in the third layer (hopefully a door!)
      return GoToNextEvent(e);
    } else if (e.type.equals("remove_obs") || e.type.equals("removeobs")) {
      int zonenum = Integer.parseInt(e.event_text.elementAt(0));
      Buffer.getCurMap().setObsInZone(zonenum, 0);
      return GoToNextEvent(e);
    } else if (e.type.equals("add_obs") || e.type.equals("addobs")) {
      int zonenum = Integer.parseInt(e.event_text.elementAt(0));
      Buffer.getCurMap().setObsInZone(zonenum, 1);
      return GoToNextEvent(e);
    } else if (e.type.equals("set_tiles") || e.type.equals("settiles")) {
      int zonenum = Integer.parseInt(e.event_text.elementAt(0));
      int layer = Integer.parseInt(e.event_text.elementAt(1));
      int tilenum = Integer.parseInt(e.event_text.elementAt(2));
      Buffer.getCurMap().setTileInZone(zonenum, layer, tilenum);
      return GoToNextEvent(e);
    } else if (e.type.equals("shop")) {
      StartShop(e.event_text);
      System.out.println("shop started: " + shopping);
      return NextEvent(e);
    } else if (e.type.equals("prompt")) {
      if (!((e.event_text.get(0)).contains("::")) && activeEnt != null) {
        System.out.println("Appending " + activeEnt.s.name
            + " to prompt eventtext.");
        e.event_text.set(0, activeEnt.s.name + "::" + e.event_text.get(0));
        System.out.println(e.event_text.get(0));
      }
      StartPrompt(e);
      System.out.println(e.name + " " + e.next_event.elementAt(0));
      return NextEvent(e);
    } else if (e.type.equals("text")) {
      System.out.println("trying to append to " + e.event_text.get(0));
      if (!((e.event_text.get(0)).contains("::")) && activeEnt != null) {
        System.out.println("Appending " + activeEnt.s.name
            + " to text eventtext.");
        e.event_text.set(0, activeEnt.s.name + "::" + e.event_text.get(0));
      }
      StartText(e.event_text.elementAt(0));
      System.out.println(e.name + " " + e.next_event.elementAt(0));
      if (e.event_text.size() < 2) {
        return NextEvent(e);
      } else {
        System.out.println("Making a follow-up text event");
        GameEvent f = new GameEvent();
        f.next_event = e.next_event;
        f.type = e.type;
        f.name = e.name;
        f.event_text = (Vector<String>) e.event_text.clone();
        f.event_text.remove(0);
        return f;
      }
    } else if (e.type.equals("join")) {
      StartText(e.event_text.elementAt(0));
      Lib_Util.addPartyMember(e.event_text.elementAt(1));
      return GoToNextEvent(e);
    } else if (e.type.equals("camera")) {
      // TODO: implement
    } else if (e.type.equals("switch")) {
      for (int i = 0; i < e.event_text.size(); i++) {
        if (EventScriptEngine.BranchParse(e.event_text.elementAt(i))) {
          if (e.next_event.elementAt(i).equals("-1")) {
            mode = 0;
            return null;
          } else {
            activeEvent = Buffer.findEvent(e.next_event
                .elementAt(i));
            return ResolveEvent(activeEvent);
          }
        }
      }
      /* No branch was triggered, so we end the sequence */
      mode = 0;
      return null;
    } else if (e.type.equals("random")) {
      double selected = Math.random() * e.event_text.size();
      // System.out.println("Random gives: "+selected+", size="+e.event_text.size());
      return ResolveEvent(Buffer.findEvent(e.next_event
          .elementAt((int) selected)));
    } else if (e.type.equals("bigtext")) {
      System.out.println("texts/" + e.event_text.elementAt(0));
      tempresp = FileIO.loadText("texts/" + e.event_text.elementAt(0));
      bigtext = true;
      return NextEvent(e);
    } else if (e.type.equals("mapswitch")) {
      String target = e.event_text.elementAt(0);
      if (EventScriptEngine.IsBattleNeeded(target) == false) {
        target = Lib_Util.GetNextMapName(target);
      }

      if (target == null) {
        System.out.println("Error: Event " + e.name
            + " has no target map defined for the mapswitch. Ignoring...");
        return null;
      }
      mode = 0;
      SwitchMap(target);
    } else if (e.type.equals("trap")) {
      resolveTrap(e.event_text.get(0));
      return GoToNextEvent(e);
    }
    return null;
  }

  public void resolveTrap(String trapname) {
    /* TODO: Write!! */
    System.out.println("resolveTrap");
    int id = Traps.getTrapId(trapname);

    String targets = Traps.Targets(id);
    if (targets.equals("all")) {
      for (int i = 0; i < Buffer.Party.size(); i++) {
        Traps.applyTrap(trapname, Buffer.Party.get(i).s);
      }
    } else {
      int num_targets = Integer.parseInt(targets);
      if (num_targets > Buffer.Party.size()) {
        num_targets = Buffer.Party.size();
      }
      for (int i = 0; i < num_targets; i++) {
        Traps.applyTrap(trapname, Buffer.Party.get(i).s);
      }

    }
  }

  private void EnableContextMenu() {
    contextmenu = 1;
    ContextMenu.Option = "Status";
    ContextMenu.Screen = "MainMenu";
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
      Interactions.WalkAroundKeyPress(e);

      /* Shortcut buttons. */
      if (key == KeyEvent.VK_F5) {
        this.paint(this.getGraphics());
      } else if (key == KeyEvent.VK_F4) {
        EventScriptEngine.QuickSave();
      } else if (key == KeyEvent.VK_F8) {
        EventScriptEngine.QuickLoad();
        int px = Buffer.Player().s.x;
        int py = Buffer.Player().s.y;
        SwitchMap(Buffer.curMapName);
        Buffer.Player().s.x = px;
        Buffer.Player().s.y = py;
      }
    }

    if (mode == 0) {

      int choice = 0;

      switch (key) {
      case KeyEvent.VK_1:
        choice = 1;
        break;
      case KeyEvent.VK_2:
        choice = 2;
        break;
      case KeyEvent.VK_3:
        choice = 3;
        break;
      case KeyEvent.VK_4:
        choice = 4;
        break;
      case KeyEvent.VK_5:
        choice = 5;
        break;
      case KeyEvent.VK_6:
        choice = 6;
        break;
      case KeyEvent.VK_7:
        choice = 7;
        break;
      case KeyEvent.VK_8:
        choice = 8;
        break;
      case KeyEvent.VK_9:
        choice = 9;
        break;
      case KeyEvent.VK_0:
        choice = 10;
        break;
      }

      if (choice > 0 && choice < Buffer.Party.size()) {
        int temp_x = Buffer.Player().s.x;
        int temp_y = Buffer.Player().s.y;

        Entity ent = Buffer.Party.get(choice);
        Buffer.Party.insertElementAt(ent, 0);
        Buffer.Party.remove(choice + 1);

        SwitchMap(Buffer.curMapName);
        Buffer.Player().s.x = temp_x;
        Buffer.Player().s.y = temp_y;

      }
    }

    if (mode == 1) {
      if (ContextMenu() > 0) {
        contextmenu = ContextMenu.handleKeyEvent(e);

        if (contextmenu == 2) {
          SwitchMap(Buffer.curMapName);
          Buffer.Player().s.x = ContextMenu.temp_x;
          Buffer.Player().s.y = ContextMenu.temp_y;
          contextmenu = 0;
        }
        if (contextmenu == 0) {
          mode = 0;
        }
        return;
      } else if (shopping == 1) {
        ShopPanel.ResolveShopNavigation(e);
      } else if (Interactions.getMode().equals("prompt")) {
        boolean triggered = false;
        int vklist[] = { KeyEvent.VK_1, KeyEvent.VK_2, KeyEvent.VK_3,
            KeyEvent.VK_4, KeyEvent.VK_5, KeyEvent.VK_6, KeyEvent.VK_7,
            KeyEvent.VK_8, KeyEvent.VK_9 };
        for (int i = 1; i < 10; i++) {
          if (key == vklist[i - 1] && i < Interactions.text.size()) {
            if (Interactions.next.elementAt(i).equals("-1")) {
              nextEvent = null;
            } else {
              if (Interactions.next.elementAt(i).equals("-1")) {
                nextEvent = null;
              } else {
                nextEvent = Buffer
                    .findEvent(Interactions.next.elementAt(i));
              }
            }
            Interactions.setMode("");
            triggered = true;
            EventScriptEngine.applyEffects(Interactions.text.elementAt(i));
            System.out.println("prompt trigger at " + i);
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

    if (key == KeyEvent.VK_A || key == KeyEvent.VK_D) {

      ContextMenu.Screen = "MainMenu"; // always remove the stats page and
                                       // ensure it doesn't
      // return unless called upon.

      /* Thanks to Elvenfyre for this functionality. */
      if (shopping == 1) {
        if (ShopPanel.menuplace == 4) {
          mode = 0;
          shopping = 0;
          if (activePersonality()) {
            DialogueBuilder.ProcessInput(activeEnt.p);
          }
        } else {
          ShopPanel.ResolveShoppingAction();
        }
      } else {
        if (mode == 1) {
          if (activePersonality()) {
            System.out.println("Personality active.");
            DialogueBuilder.ProcessInput(activeEnt.p);
            activeEnt.loadEvent("personality");
            ResolveEvent(activeEnt.interactevent);
          }
          if (nextEvent != null) {
            System.out.println("next event triggered: " + nextEvent.name);
            activeEvent = nextEvent;
            nextEvent = ResolveEvent(activeEvent);
          } else {
            System.out.println("No next event present?");
            resetEventState();
          }
        } else if (mode == 0 && Buffer.DetectTalk() >= 0) {
          mode = 1;

          activeEnt = Buffer.getEnt(Buffer.DetectTalk());

          System.out.println("talking...");

          if (activePersonality()) {
            activeEnt.loadEvent("personality"); // load a new interactevent
          }

          if (activeEnt.interactevent != null) {
            System.out.println("ActiveEnt event triggered: "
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
                System.out.println(entitytext + " " + chunks[1]);
                StartShop(chunks[1]);
              } else {
                StartShop("weapons");
              }
            } else {
              if (!entitytext.contains("::")) {
                System.out.println("Appending " + activeEnt.s.name
                    + " to entitytext.");
                entitytext = activeEnt.s.name + "::" + entitytext;
              }

              /* Adjusted Flags Adder */
              tempresp = SpeechFactory
                  .makeSpeech(EventScriptEngine.Parse(entitytext),
                      EventScriptEngine.getP());
            }
          }
        } else if (mode == 0 && Buffer.DetectTalk() < -10) {
          // if DetectTalk returns -10 or less, a zone is triggered.
          int zone_x = Buffer.Player().s.x / Buffer.tilesize; // player tx
          int zone_y = Buffer.Player().s.y / Buffer.tilesize; // player ty

          if (Buffer.Player().s.f / 2 == 0) {
            zone_y -= 1;
          } else if (Buffer.Player().s.f / 2 == 1) {
            zone_x += 1;
          } else if (Buffer.Player().s.f / 2 == 2) {
            zone_y += 1;
          } else {
            zone_x -= 1;
          }

          Zone.WalkFrameExecZone((Buffer.DetectTalk() + 10) * -1, zone_x,
              zone_y, this, true);
        }
      }
    } else if (key == KeyEvent.VK_S) // Cancel button
    {
      if (mode == 0) {
        mode = 1;
        EnableContextMenu();
        HighlightedEnt = 0;
      } else if (shopping == 0) {
        if (activePersonality()) {
          DialogueBuilder.ProcessInput(activeEnt.p);
        }
        mode = 0;
        contextmenu = 0;
      } else {
        // Useful but shallow routines for getting back in the shop system ;)
        if (ShopPanel.menuplace == 3) {
          ShopPanel.menuplace = 4;
        }
        if (ShopPanel.menuplace == 5 || ShopPanel.menuplace == 51) {
          ShopPanel.menuplace = 3;
        } else if (ShopPanel.menuplace == 6 || ShopPanel.menuplace == 10
            || ShopPanel.menuplace == 11 || ShopPanel.menuplace == 13) {
          ShopPanel.menuplace = 7;
        } else if (ShopPanel.menuplace == 52) {
          ShopPanel.menuplace = 51;
        } else if (ShopPanel.menuplace == 53) {
          ShopPanel.menuplace = 54;
        }
      }
      // END ELVENS INSERTION
    }
  }

  public void keyTyped(KeyEvent e) {
  }

  public void keyReleased(KeyEvent e) {
    Interactions.WalkAroundKeyRelease(e);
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
