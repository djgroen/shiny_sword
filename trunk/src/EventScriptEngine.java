import java.util.Iterator;
import java.util.Properties;
import java.util.Set;
import java.util.Vector;

import state.GameState;
import state.Organisation;
import state.EntityStatsBlock;

import io.TileGroup;

public class EventScriptEngine {
  private static GameState g = new GameState();

  public static void BackupPartyToGameState() {
    g.party_stats = new Vector<EntityStatsBlock>();
    for (int i = 0; i < Buffer.Party.size(); i++) {
      g.party_stats.add(Buffer.Party.get(i).s);
    }
  }

  public static void QuickSave() {
    BackupPartyToGameState();
    Buffer.SaveGlobals(g);
    g.SaveState();
  }

  public static void QuickLoad() {
    Properties classfile = Lib_Util.ReadProperties(System
        .getProperty("user.dir") + "/gamefiles/classfile");

    g = (GameState) g.LoadState();
    Buffer.LoadGlobals(g);
    System.out.println("PARTY SIZE: " + Buffer.Party.size());
    if (Buffer.Party.size() == 0) {
      Lib_Util.addPartyMember(g.party_stats.get(0).name);
    }
    Buffer.Party.get(0).loadStatsBlock(g.party_stats.get(0));
    Buffer.Party.set(0, Stats.genSpells(classfile,
        Buffer.Party.get(0).s.classname, Buffer.Party.get(0)));
    Buffer.Party.setSize(1);

    for (int i = 1; i < g.party_stats.size(); i++) {
      Lib_Util.addPartyMember(g.party_stats.get(i).name);
      Buffer.Party.get(i).loadStatsBlock(g.party_stats.get(i));
      // System.out.println("He level = "+Buffer.Party.get(i).s.level+" "+i+" "+Buffer.Party.size());
      Buffer.Party.set(i, Stats.genSpells(classfile,
          Buffer.Party.get(i).s.classname, Buffer.Party.get(i)));
    }
  }

  public static boolean IsBattleNeeded(String a) {
    if (g.battles.containsKey(a)) {
      return false;
    } else {
      return true;
    }
  }

  public static void WonBattle(String a) {
    System.out.println("Won battle: " + a);
    g.battles.put(a, new Integer(1));
  }
  
  public static boolean IsMapVisited(String a) {
    if (g.visits.containsKey(a)) {
      return false;
    } else {
      return true;
    }
  }

  public static void VisitMap(String a) {
    System.out.println("Visited map: " + a);
    g.visits.put(a, new Integer(1));
  }

  public static void giveKey(String a) {
    Integer keyval;
    Object k = g.keys.get(a);
    if (k == null) {
      keyval = 0;
    } else {
      keyval = (Integer) k;
    }
    g.keys.put(a, keyval + 1);
  }

  public static boolean hasKey(String a) {
    Integer keyval;
    Object k = g.keys.get(a);
    if (k == null) {
      return false;
    } else {
      keyval = (Integer) k;
    }
    if (keyval > 0) {
      return true;
    }
    return false;
  }

  public static void Error(String Message) {
    System.out.println("Entity Response Error: " + Message);
  }

  public static int[] getP() {
    return g.getPValues();
  }

  public static boolean getChestVar(String code) {
    return g.c.getOrDefault(code, false).booleanValue();
  }

  public static void setChestVar(String code, boolean value) {
    try {
      g.c.put(code, value);
    } catch (NumberFormatException e) {
      System.out
          .println("Critical error. This treasure chest does not have an id value set!");
    }
  }

  private static void setVar(String code, int value) {
    char c = code.charAt(0);

    if (code.toLowerCase().equals("wood")) {
      Buffer.wood = value;
      return;
    } else if (code.toLowerCase().equals("stone")) {
      Buffer.stone = value;
      return;
    } else if (code.toLowerCase().equals("gold")) {
      Buffer.gold = value;
      return;
    }

    switch (c) {
    case 'f':
      // System.out.println("set var "+ Integer.parseInt(code.substring(1)) +
      // " to " + value);
      g.f[Integer.parseInt(code.substring(1))] = value;
      break; // set a game flag
    case 'q':
      g.Quest(code.substring(1)).f = value;
      break; // set a quest flag
    case 'o':
      findOrg(code.substring(1)).rank = value;
      break; // set an organization flag
    case 'b': // for bonuses?
    default:
      Error("Unknown variable prefix.");
    }
  }

  private static boolean compVar(String code, int value, int mode) {
    // mode 0: ==, mode 1: <=, mode 2: >=, mode 3: <, mode 4: >, mode 5: !=.
    char c = code.charAt(0);
    int var = 0;

    if (code.toLowerCase().equals("wood")) {
      var = Buffer.wood;
    } else if (code.toLowerCase().equals("stone")) {
      var = Buffer.stone;
    } else if (code.toLowerCase().equals("gold")) {
      var = Buffer.gold;
    } else if (code.toLowerCase().equals("spot")) {
      var = Buffer.Player().s.spot;
    } else {
    

      switch (c) {
      case 'f':
        var = g.f[Integer.parseInt(code.substring(1))];
        break; // set a game flag
      case 'q':
        var = g.Quest(code.substring(1)).f;
        break; // set a quest flag
      case 'o':
        var = (findOrg(code.substring(1))).rank;
        break; // set an organization flag
      case 'b': // for battles!
        System.out.println("comparing battle: " + code.substring(1));
        Object b = g.battles.getOrDefault(code.substring(1), null);
        if (b == null) {
          var = 0;
        } else {
          var = (Integer) b;
        }
        break;
      case 'k': // for keys!
        Object k = g.keys.getOrDefault(code.substring(1), null);
        if (k == null) {
          var = 0;
        } else {
          var = (Integer) k;
        }
        break;
      case 'p':
        var = g.getPersonalityValue(code.substring(1));
        break;
      // TODO: Move items from Buffer to GameState!
      case 'i':
        if (code.substring(1).equals("G")) {
          var = Buffer.gold;
        } else {
          var = Buffer.findNumItemsInParty(code.substring(1));
        }
        break;
      default:
        Error("Unknown variable prefix: " + code);
      }
    }

    // System.out.println("seeking value: "+value+", var value = "+var+", substr = "+code.substring(1)+", mode = "+mode);

    if (var < value) {
      if (mode == 1 || mode == 3 || mode == 5) {
        return true;
      }
      return false;
    } else if (var > value) {
      if (mode == 2 || mode == 4 || mode == 5) {
        return true;
      }
      return false;
    } else { // var == value.
      if (mode < 3) {
        return true;
      }
      return false;
    }
  }

  /* parse f<x>=y and tells if it is true or not */
  public static boolean compare(String a) {

    if (a.toLowerCase().equals("true")) {
      return true;
    }
    if (a.toLowerCase().equals("false")) {
      return false;
    }

    // position of comparison operators (-1 if non-existent in string).
    int comp[] = { a.indexOf("=="), a.indexOf("<="), a.indexOf(">="),
        a.indexOf('<'), a.indexOf('>'), a.indexOf("!=") };

    int mode = -1;
    for (int i = 0; i < 6; i++) {
      if (comp[i] >= 0) {
        mode = i;
        break;
      }
    }
    if (mode == -1) {
      Error("in if <something>: <something> did not contain a comparison operator.");
      return false;
    }

    int complen = 2; // length of comparison operator
    if (mode == 3 || mode == 4) {
      complen = 1;
    }

    /* Special case for comparing names, which are strings, not ints */
    if (a.substring(0, 4).equals("name")) {
      if (a.substring(6).equals(Buffer.Player().s.name)) {
        return true;
      }
      return false;
    }

    String code = a.substring(1, comp[mode]);
    int value = Integer.parseInt(a.substring(comp[mode] + complen));

    boolean c = compVar(a.substring(0, comp[mode]), value, mode);
    return c;
  }

  /* assign a value to a flag */
  public static void assign(String a) {

    int d = a.indexOf('=');
    int p = a.indexOf('+');
    int m = a.indexOf('-');
    System.out.println(d + ":" + a + ":");
    if (d == -1) {
      Error("in set <something>: <something> did not contain a '='.");
      return;
    }

    int value = Integer.parseInt(a.substring(d + 1));
    if (p != -1 && d != -1 && p == d - 1) { // +=
      value += g.f[Integer.parseInt(a.substring(1, p))];
      setVar(a.substring(0, p), value);
    } else if (m != -1 && d != -1 && m == d - 1) { // -=
      value -= g.f[Integer.parseInt(a.substring(1, m))];
      setVar(a.substring(0, m), value);
    } else {
      setVar(a.substring(0, d), value);
    }
    System.out.println(value);
  }

  public static void join(String name) {
    if (!Buffer.InParty(name)) {
      Lib_Util.addPartyMember(name);
    }
  }

  /* give an item to the party */
  public static boolean give(String item) {
    if (item.matches("[0-9]+(G|g)")) {
      Buffer.gold += Integer.parseInt(item.substring(0, item.length() - 1));
    } else if (item.matches("[0-9]+(wood|Wood)")) {
      Buffer.wood += Integer.parseInt(item.substring(0, item.length() - 1));
    } else if (item.matches("[0-9]+(stone|Stone)")) {
      Buffer.stone += Integer.parseInt(item.substring(0, item.length() - 1));
    } else if (item.matches("[0-9]+(EXP|exp|Exp)")) {
      int exp_increase = Integer.parseInt(item.substring(0, item.length() - 3));
      for (int i = 0; i < Buffer.Party.size(); i++) {
        Entity e = Buffer.Party.elementAt(i);
        e.s.exp += exp_increase;
        if (Stats.checkLevelUp(e.s)) {
          Stats.levelupEntity(e);
        }
      }
    } else if (item.endsWith("Key")) {
      giveKey(item.substring(0, item.length() - 3));
    } else {
      return Buffer.GiveItemToParty(item);
    }
    return true;
  }

  /* Heals party up to a predefined amount of hit points. */
  public static boolean heal(String amount) {
    if (amount.matches("[0-9]+")) {
      int hp_limit = Integer.parseInt(amount);
      for (int i = 0; i < Buffer.Party.size(); i++) {
        if (Buffer.Party.get(i).s.curhp < hp_limit) {
          Buffer.Party.get(i).s.curhp = hp_limit;
          if (Buffer.Party.get(i).s.curhp > Buffer.Party.get(i).s.maxhp) {
            Buffer.Party.get(i).s.curhp = Buffer.Party.get(i).s.maxhp;
          }
        }
      }

    }
    return true;
  }

  /* take an item from the party */
  public static boolean take(String item) {
    System.out.println("Taking " + item);
    /* taking gold */
    if (item.matches("[0-9]+(g|G)")) {
      Buffer.gold -= Integer.parseInt(item.substring(0, item.length() - 1));
      if (Buffer.gold >= 0)
        return true;
      else
        return false;
    }

    if (item.matches("[0-9]+(wood|Wood)")) {
      Buffer.wood -= Integer.parseInt(item.substring(0, item.length() - 4));
      if (Buffer.wood >= 0)
        return true;
      else
        return false;
    }
    
    if (item.matches("[0-9]+(stone|Stone)")) {
      Buffer.stone -= Integer.parseInt(item.substring(0, item.length() - 5));
      if (Buffer.stone >= 0)
        return true;
      else
        return false;
    }

    if (item.startsWith("i")) {
      return Buffer.TakeItemFromParty(item.substring(1));
    }

    /* taking any other item */
    return Buffer.TakeItemFromParty(item);
  }

  public static boolean BranchParse(String script) {
    return SysParse(script.substring(1));
  }

  public static void generate(String script) {

    String splitted[] = script.split(" ");
    String coordinates[] = splitted[2].split(",");

    int tx = Integer.parseInt(coordinates[0]);
    int ty = Integer.parseInt(coordinates[1]);
    TileGroup t = new TileGroup(splitted[1] + ".txt");
    System.out.println(script + " " + tx + " " + ty + " " + splitted[1]);
    Lib_Map.ClearAndDrawTileGroup(Buffer.getCurMap(), tx, ty, t.tiles());
    Buffer.setInMapCache(Buffer.mapFile, Buffer.getCurMap());
  }
  
  public static void camera(String script) {
    String splitted[] = script.split(" ");
    String coordinates[] = splitted[1].split(",");
    int tx = 0;
    int ty = 0;
    if(coordinates.length == 2) {
      tx = Integer.parseInt(coordinates[0]);
      ty = Integer.parseInt(coordinates[1]);
    } else {
      tx = Buffer.findEnt(coordinates[0]).s.x/Buffer.tilesize;
      ty = Buffer.findEnt(coordinates[0]).s.y/Buffer.tilesize;
    }
    CameraManager.CameraOverride = true;
    CameraManager.setDestX(tx*Buffer.tilesize);
    CameraManager.setDestY(ty*Buffer.tilesize);
  }

  /* Parses System Commands */
  public static boolean SysParse(String script) {

    while (!script.equals("")) {
      // if statements
      if (script.substring(0, 2).equals("if")) {
        script = script.substring(3);
        boolean branch;
        // if this is the last statement
        if (script.indexOf(' ') == -1) {
          if (compare(script.substring(0, script.indexOf('}')))) {
            System.out.println(script + " = true");
            return true;
          } else {
            System.out.println(script + " = false");
            return false;
          }
        }
        // if there are statements after this
        else {
          branch = compare(script.substring(0, script.indexOf(' ')));
          if (!branch) {
            script = "";
            System.out.println(script + " = false2");
            return false;
          } else {
            script = script.substring(script.indexOf(' ') + 1);
            System.out.println(script + " = true2");
            // System.out.println(script);
            // script = ""; //TEMP
          }
        }

        // System.out.println("if statement recognized.");
      } else if (script.substring(0, 3).equals("say")) {
        return true;
      } else if (script.substring(0, 6).equals("camera")) {
        camera(script.substring(0, script.indexOf('}')));
        script = "";
      } else if (script.substring(0, 3).equals("gen")) {
        generate(script.substring(0, script.indexOf('}')));
        script = "";
      } else if (script.substring(0, 3).equals("set")) {
        script = script.substring(4);
        if (script.indexOf(' ') == -1) {
          assign(script.substring(0, script.indexOf('}')));
          script = "";
        } else {
          assign(script.substring(0, script.indexOf(' ')));
        }
      } else if (script.substring(0, 4).equals("give")) {
        script = script.substring(5);
        if (script.indexOf(' ') == -1) {
          give(script.substring(0, script.indexOf('}')));
          script = "";
        } else {
          give(script.substring(0, script.indexOf(' ')));
        }
      } else if (script.substring(0, 4).equals("join")) {
        script = script.substring(5);
        if (script.indexOf(' ') == -1) {
          System.out.println("join event: "
              + script.substring(0, script.indexOf('}')) + "<-");
          join(script.substring(0, script.indexOf('}')));
          script = "";
        } else {
          join(script.substring(0, script.indexOf(' ')));
        }
      } else if (script.substring(0, 4).equals("heal")) {
        script = script.substring(5);
        if (script.indexOf(' ') == -1) {
          heal(script.substring(0, script.indexOf('}')));
          script = "";
        } else {
          heal(script.substring(0, script.indexOf(' ')));
        }
      } else if (script.substring(0, 4).equals("take")) {
        script = script.substring(5);
        if (script.indexOf(' ') == -1) {
          take(script.substring(0, script.indexOf('}')));
          script = "";
        } else {
          take(script.substring(0, script.indexOf(' ')));
        }
      } else if (script.substring(0, 11).equals("reset_chest")) {
        int triggered_chest_count = 0;
        // for (int i = 0; i < g.c.length; i++) {
        // if (g.c.get(i) == true) {
        // triggered_chest_count++;
        // }
        // }
        int chest_unlocked = (int) (Math.random() * triggered_chest_count);
        int chest_lookup = 0;
        // for (int i = 0; i < g.c.length; i++) {
        // if (g.c[i] == true) {
        // if (chest_lookup == chest_unlocked) {
        // g.c[i] = false;
        // break;
        // }
        // chest_lookup++;
        // }
        // }
      }
    }
    return true;
  }

  public static String insertGlobals(String s) {
    s = s.replace("<player>", Buffer.Player().s.name);
    return s.replace("<Player>", Buffer.Player().s.name);
  }

  public static String Parse(String script) {

    script = insertGlobals(script);

    script = script.trim();
    int mode = 0; // 0=speech, 1=system mode, 2=ignored comment.
    int prevmode = 0;
    boolean write = true;
    String response = "";

    while (script.length() > 0) {

      if (mode < 2) {
        // Context switch
        if (script.charAt(0) == '{' || script.charAt(0) == '}') {
          mode = 1 - mode;
          script = script.substring(1);
        }
        if (script.charAt(0) == '~') {
          prevmode = mode;
          mode = 2;
          script = script.substring(1);
        }
        // speech context, writing allowed (yes by default)
        else if (mode == 0) {
          if (write)
            response = response + script.charAt(0);

          script = script.substring(1);
        } else if (mode == 1) {
          int end = script.indexOf('}') + 1;
          if (end < 1) {
            System.out
                .println("The response text of this entity is ill-formatted. It shall therefore be ignored.");
            script = "";
            response = "";
          } else {
            write = SysParse(script.substring(0, end));
            script = script.substring(end);
            mode = 0;
          }
        }
      } else { // mode 2
        /*
         * mode 2 ignores pieces of string between tildes. These parts can
         * contain rewards or personality changes in prompt choices.
         */
        if (script.charAt(0) == '~') {
          mode = prevmode;
        }
        script = script.substring(1);
      }
    }
    return response;
  }

  public static void applyEffects(String script) {
    script = script.trim();
    int mode = 0; // 0=speech, 1=system mode, 2=ignored comment.

    while (script.length() > 0) {
      if (mode != 2) {
        if (script.charAt(0) == '~') {
          mode = 2;
        }
        script = script.substring(1);
      } else {
        if (script.charAt(0) == '~') {
          mode = 0;
          script = script.substring(1);
        }
        /* parse and process personality modifiers. */
        else if (script.charAt(0) == 'p') {
          if (script.charAt(2) == '+') {
            g.incPStat(script.charAt(1));
          } else if (script.charAt(2) == '-') {
            g.decPStat(script.charAt(1));
          } else {
            Error("p-statement unrecognized. Format must be p<[a-z]><+ or ->");
          }
          script = script.substring(3);
        } else {
          script = script.substring(1);
        }
      }

    }
  }

  public static String filterTildeAndBrackets(String t) {
    int mode = 0; // 0=speech, 1=system mode, 2=ignored comment.
    String u = "";

    while (t.length() > 0) {
      if (mode != 2) {
        if (t.charAt(0) == '~' || t.charAt(0) == '{' || t.charAt(0) == '}') {
          mode = 2;
        } else {
          u += t.charAt(0);
        }
        t = t.substring(1);
      } else {
        /*
         * mode 2 ignores pieces of string between tildes. These parts can
         * contain rewards or personality changes in prompt choices.
         */
        if (t.charAt(0) == '~' || t.charAt(0) == '{' || t.charAt(0) == '}') {
          mode = 0;
        }
        t = t.substring(1);
      }
    }
    return u;
  }

  public static Vector<String> filterTildeAndBrackets(Vector<String> t) {
    Vector<String> u = new Vector<String>();
    for (int i = 0; i < t.size(); i++) {
      u.addElement(insertGlobals(filterTildeAndBrackets(t.elementAt(i))));
    }
    return u;
  }

  /* Org getter and setter */
  public static Organisation findOrg(String name) {
    for (int i = 0; i < g.o.size(); i++) {
      System.out.println(g.o.elementAt(i).name + "/" + name);
      if (g.o.elementAt(i).name.equals(name)) {
        return g.o.elementAt(i);
      }
    }
    System.out.println("Error, organisation not found. Looking for name: "
        + name);
    return null;
  }

  public static void addOrg(String name) {
    System.out.println("adding a new organization");
    g.o.addElement(new Organisation(name));
  }
}
