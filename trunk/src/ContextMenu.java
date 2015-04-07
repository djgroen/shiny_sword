import graphics.LoadImage;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.event.KeyEvent;
import java.util.Hashtable;

import state.EntityStatsBlock;
import state.Item;

public class ContextMenu {
  public static String Option = "Status";
  // MainMenu: Status, Item, Spells, Study

  public static int NumericalOption = 0; // numerical option currently being
                                         // selected
  public static int SavedOption = 0; // selection which is previously made, and
                                     // needs
                                     // to be saved to preserve context
                                     // information.
  public static int item_action = 0;
  // 0 = use, 1 = give, 2 = equip, 3 = inspect. Reset it periodically.

  public static int temp_x = 0;
  public static int temp_y = 0;

  public static String Screen = "MainMenu";
  // MainMenu, Status, Item, Spells, Study

  static Image status_image = LoadImage.getImage("interface\\new\\status.png");
  static Image study_image = LoadImage.getImage("interface\\new\\study.png");
  static Image item_image = LoadImage.getImage("interface\\new\\item.png");
  static Image spells_image = LoadImage.getImage("interface\\new\\spells.png");

  private static void MainMenu() {
    Option = "Status";
    Screen = "MainMenu";
    NumericalOption = 0;
    SavedOption = 0;
  }

  private static Hashtable<String, String> menuMessage = new Hashtable<String, String>();
  private static boolean menu_initialized = false;

  public static void InitMenus() {
    menuMessage.put("Item", "Please select a character.");
    menuMessage.put("Item2", "Please select an item slot.");
    menuMessage.put("ItemAction", "What shall we do with this item?");
    menuMessage.put("Give3", "To whom do you want to give this item?");
    menuMessage.put("Give4", "Item Given!");
    menuMessage.put("Equip3", "Item (Un-)Equipped!");
  }

  public static void Display(Graphics g) {    
    if (Screen.equals("Status")) {
      Lib_Image.statsPage(g, Buffer.Party.elementAt(NumericalOption));
    } else if (Screen.equals("MainMenu")) {
      int h = 48;
      int h2 = 24;
      int bh = h + 4;
      int bh2 = h2 + 2;

      g.drawImage(status_image, (Buffer.screenx / 2) - h2, Buffer.screeny - 2
          * bh, null);
      g.drawImage(item_image, (Buffer.screenx / 2) - h2 + bh, Buffer.screeny
          - 3 * bh2, null);
      g.drawImage(spells_image, (Buffer.screenx / 2) - h2 - bh, Buffer.screeny
          - 3 * bh2, null);
      g.drawImage(study_image, (Buffer.screenx / 2) - h2, Buffer.screeny - bh,
          null);

      g.setColor(new Color(0, 36, 128));

      int xs = (Buffer.screenx / 2) - h2;
      int ys = Buffer.screeny - 2 * bh;

      if (Option.equals("Item")) {
        xs = (Buffer.screenx / 2) - h2 + bh;
        ys = Buffer.screeny - 3 * bh2;
      } else if (Option.equals("Spells")) {
        xs = (Buffer.screenx / 2) - h2 - bh;
        ys = Buffer.screeny - 3 * bh2;
      } else if (Option.equals("Study")) {
        ys = Buffer.screeny - bh;
      }

      g.drawRect(xs, ys, h - 1, h - 1);
      g.drawRect(xs + 1, ys + 1, h - 3, h - 3);

    } else if (Screen.equals("Item") || Screen.equals("Item2")
        || Screen.startsWith("Give") || Screen.startsWith("Equip")
        || Screen.startsWith("Use") || Screen.startsWith("Inspect")) {
      Lib_Image.itemPage(g, Buffer.Party.elementAt(NumericalOption % 1000),
          NumericalOption / 1000);
    } else if (Screen.equals("ItemAction")) {
      /* Add options */
      Lib_Image.drawOption(g, 0, "Use item", item_action);
      Lib_Image.drawOption(g, 1, "Give item", item_action);
      Lib_Image.drawOption(g, 2, "Equip item", item_action);
      Lib_Image.drawOption(g, 3, "Inspect item", item_action);
    } else if (Screen.equals("Spells")) {
      Lib_Image.statsPage(g, Buffer.Party.elementAt(NumericalOption));
    } else if (Screen.equals("Study")) {
      Lib_Image.statsPage(g, Buffer.Party.elementAt(NumericalOption));
    } else if (Screen.equals("StatusNewLeader")) {
      Lib_Image.textBox(g, Buffer.Party.get(0).s.name
          + " has become the new party leader!");
    }
    
    if(!menuMessage.getOrDefault(Screen, "").equals("")) {
      Lib_Image.drawMenuBox(g, menuMessage.get(Screen));
    }
  }

  public static void ScrollBetweenCharacters(int key) {
    if (key == KeyEvent.VK_RIGHT) {
      NumericalOption = (NumericalOption + 1) % Buffer.Party.size();
    } else if (key == KeyEvent.VK_LEFT) {
      NumericalOption = (NumericalOption + Buffer.Party.size() - 1)
          % Buffer.Party.size();
    } else if (key == KeyEvent.VK_S) {
      MainMenu();
    }
  }

  public static void ScrollBetweenItemActions(int key) {
    int num_options = 4;
    if (key == KeyEvent.VK_DOWN) {
      item_action = (item_action + 1) % num_options;
    } else if (key == KeyEvent.VK_UP) {
      item_action = (item_action + num_options - 1) % num_options;
    } else if (key == KeyEvent.VK_S) {
      MainMenu();
    }
  }

  public static void ScrollBetweenAssets(int key, int SizeConstraint) {
    SizeConstraint *= 1000;
    if (key == KeyEvent.VK_DOWN) {
      NumericalOption = (NumericalOption + 1000) % SizeConstraint;
    } else if (key == KeyEvent.VK_UP) {
      NumericalOption = (NumericalOption + SizeConstraint - 1000)
          % SizeConstraint;
    } else if (key == KeyEvent.VK_S) {
      MainMenu();
    }
  }

  public static int handleKeyEvent(KeyEvent e) {
    if (!menu_initialized) {
      InitMenus();
    }

    int key = e.getKeyCode();

    if (Screen.equals("MainMenu")) {
      if (key == KeyEvent.VK_RIGHT) {
        Option = "Item";
      } else if (key == KeyEvent.VK_LEFT) {
        Option = "Spells";
      } else if (key == KeyEvent.VK_UP) {
        Option = "Status";
      } else if (key == KeyEvent.VK_DOWN) {
        Option = "Study";
      } else if (key == KeyEvent.VK_S) {
        return 0;
      } else if (key == KeyEvent.VK_A || key == KeyEvent.VK_D) {
        if (Screen.equals("MainMenu")) {
          Screen = Option;
        }
      }
    } else if (Screen.equals("Status")) {
      ScrollBetweenCharacters(key);
      if (key == KeyEvent.VK_A || key == KeyEvent.VK_D) {
        temp_x = Buffer.Player().s.x;
        temp_y = Buffer.Player().s.y;

        Entity ent = Buffer.Party.get(NumericalOption % 1000);
        Buffer.Party.insertElementAt(ent, 0);
        Buffer.Party.remove((NumericalOption % 1000) + 1);

        Screen = "StatusNewLeader";
      }
    } else if (Screen.equals("Item")) { // select player to give/use/etc item.
      ScrollBetweenCharacters(key);
      if (key == KeyEvent.VK_A || key == KeyEvent.VK_D) {
        Screen = "Item2";
      }
    } else if (Screen.equals("Item2")) { // select item.
      ScrollBetweenAssets(key,
          Buffer.Party.get(NumericalOption % 1000).s.item.length);
      if (key == KeyEvent.VK_A || key == KeyEvent.VK_D) {
        if (Buffer.Party.get(NumericalOption % 1000).s.item[NumericalOption / 1000] != null) {
          Screen = "ItemAction";
          SavedOption = NumericalOption;
          NumericalOption = 0;
          item_action = 0;
        }
      }
    } else if (Screen.equals("ItemAction")) {
      ScrollBetweenItemActions(key);
      if (key == KeyEvent.VK_A || key == KeyEvent.VK_D) {
        if (item_action == 0) {
          menuMessage.put("Use3", "Item Used!");
          Screen = "Use3";
        } else if (item_action == 1) {
          Screen = "Give3";
        } else if (item_action == 2) {
          Screen = "Equip3";
          EntityStatsBlock es = Buffer.Party.get(SavedOption % 1000).s;
          item.Equip.ToggleEquip(es, es.item[SavedOption / 1000],
              SavedOption / 1000);
        } else if (item_action == 3) {
          Screen = "Inspect3";
          EntityStatsBlock es = Buffer.Party.get(SavedOption % 1000).s;
          menuMessage.put("Inspect3",
              item.Describe.MakeOneLiner(es.item[SavedOption / 1000]));
        }
      }
    } else if (Screen.equals("Equip3") || Screen.equals("Use3")
        || Screen.equals("Inspect3")) {
      if (key == KeyEvent.VK_A || key == KeyEvent.VK_D) {
        MainMenu();
      }
    } else if (Screen.equals("Give3")) { // (if give) select recipient.
      ScrollBetweenCharacters(key);
      if (key == KeyEvent.VK_A || key == KeyEvent.VK_D) {
        Item i = Buffer.Party.get(SavedOption % 1000).s.item[SavedOption / 1000];
        boolean slot_available = Stats.GiveItem(
            Buffer.Party.get(NumericalOption % 1000), i);
        if (slot_available) {
          Buffer.Party.get(SavedOption % 1000).s.item[SavedOption / 1000] = null;
          Screen = "Item4";
        }
      }
    } else if (Screen.equals("Give4")) { // (if give) select recipient.
      if (key == KeyEvent.VK_A || key == KeyEvent.VK_D) {
        MainMenu();
      }
    } else if (Screen.equals("Spells")) {
      ScrollBetweenCharacters(key);
      if (key == KeyEvent.VK_A || key == KeyEvent.VK_D) {
        MainMenu();
      }
    } else if (Screen.equals("Study")) {
      ScrollBetweenCharacters(key);
      if (key == KeyEvent.VK_A || key == KeyEvent.VK_D) {
        MainMenu();
      }
    } else if (Screen.equals("StatusNewLeader")) {
      return 2;
    }
    return 1;
  }
}
