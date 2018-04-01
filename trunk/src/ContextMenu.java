import static graphics.LoadImage.getImage;
import static item.Describe.MakeOneLiner;
import static item.Equip.ToggleEquip;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.event.KeyEvent;
import static java.awt.event.KeyEvent.VK_A;
import static java.awt.event.KeyEvent.VK_D;
import static java.awt.event.KeyEvent.VK_DOWN;
import static java.awt.event.KeyEvent.VK_LEFT;
import static java.awt.event.KeyEvent.VK_RIGHT;
import static java.awt.event.KeyEvent.VK_S;
import static java.awt.event.KeyEvent.VK_UP;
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

  static Image status_image = getImage("interface\\new\\status.png");
  static Image study_image = getImage("interface\\new\\study.png");
  static Image item_image = getImage("interface\\new\\item.png");
  static Image spells_image = getImage("interface\\new\\spells.png");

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
            statsPage(g, Party.elementAt(NumericalOption));
    } else if (Screen.equals("MainMenu")) {
      int h = 48;
      int h2 = 24;
      int bh = h + 4;
      int bh2 = h2 + 2;

      g.drawImage(status_image, (screenx / 2) - h2, screeny - 2
          * bh, null);
      g.drawImage(item_image, (screenx / 2) - h2 + bh, screeny
          - 3 * bh2, null);
      g.drawImage(spells_image, (screenx / 2) - h2 - bh, screeny
          - 3 * bh2, null);
      g.drawImage(study_image, (screenx / 2) - h2, screeny - bh,
          null);

      g.setColor(new Color(0, 36, 128));

      int xs = (screenx / 2) - h2;
      int ys = screeny - 2 * bh;

            switch (Option) {
                case "Item":
                    xs = (screenx / 2) - h2 + bh;
                    ys = screeny - 3 * bh2;
                    break;
                case "Spells":
                    xs = (screenx / 2) - h2 - bh;
                    ys = screeny - 3 * bh2;
                    break;
                case "Study":
                    ys = screeny - bh;
                    break;
                default:
                    break;
            }

      g.drawRect(xs, ys, h - 1, h - 1);
      g.drawRect(xs + 1, ys + 1, h - 3, h - 3);

    } else if (Screen.equals("Item") || Screen.equals("Item2")
        || Screen.startsWith("Give") || Screen.startsWith("Equip")
        || Screen.startsWith("Use") || Screen.startsWith("Inspect")) {
            itemPage(g, Party.elementAt(NumericalOption % 1000),
          NumericalOption / 1000);
    } else if (Screen.equals("ItemAction")) {
      /* Add options */
            drawOption(g, 0, "Use item", item_action);
            drawOption(g, 1, "Give item", item_action);
            drawOption(g, 2, "Equip item", item_action);
            drawOption(g, 3, "Inspect item", item_action);
    } else if (Screen.equals("Spells")) {
            statsPage(g, Party.elementAt(NumericalOption));
    } else if (Screen.equals("Study")) {
            statsPage(g, Party.elementAt(NumericalOption));
    } else if (Screen.equals("StatusNewLeader")) {
            textBox(g, Party.get(0).s.name
          + " has become the new party leader!");
    }
    
    if(!menuMessage.getOrDefault(Screen, "").equals("")) {
            drawMenuBox(g, menuMessage.get(Screen));
    }
  }

  public static void ScrollBetweenCharacters(int key) {
    if (key == VK_RIGHT) {
      NumericalOption = (NumericalOption + 1) % Party.size();
    } else if (key == VK_LEFT) {
      NumericalOption = (NumericalOption + Party.size() - 1)
          % Party.size();
    } else if (key == VK_S) {
      MainMenu();
    }
  }

  public static void ScrollBetweenItemActions(int key) {
    int num_options = 4;
    if (key == VK_DOWN) {
      item_action = (item_action + 1) % num_options;
    } else if (key == VK_UP) {
      item_action = (item_action + num_options - 1) % num_options;
    } else if (key == VK_S) {
      MainMenu();
    }
  }

  public static void ScrollBetweenAssets(int key, int SizeConstraint) {
    SizeConstraint *= 1000;
    if (key == VK_DOWN) {
      NumericalOption = (NumericalOption + 1000) % SizeConstraint;
    } else if (key == VK_UP) {
      NumericalOption = (NumericalOption + SizeConstraint - 1000)
          % SizeConstraint;
    } else if (key == VK_S) {
      MainMenu();
    }
  }

  public static int handleKeyEvent(KeyEvent e) {
    if (!menu_initialized) {
      InitMenus();
    }

    int key = e.getKeyCode();

        switch (Screen) {
            case "MainMenu":
                if (key == VK_RIGHT) {
                    Option = "Item";
                } else if (key == VK_LEFT) {
                    Option = "Spells";
                } else if (key == VK_UP) {
                    Option = "Status";
                } else if (key == VK_DOWN) {
                    Option = "Study";
                } else if (key == VK_S) {
                    return 0;
                } else if (key == VK_A || key == VK_D) {
                    if (Screen.equals("MainMenu")) {
                        Screen = Option;
                    }       }
                break;
            case "Status":
                ScrollBetweenCharacters(key);
                if (key == VK_A || key == VK_D) {
                    temp_x = Player().s.x;
                    temp_y = Player().s.y;
                    Entity ent = Party.get(NumericalOption % 1000);
                    Party.insertElementAt(ent, 0);
                    Party.remove((NumericalOption % 1000) + 1);
                    Screen = "StatusNewLeader";
                }
                break;
            case "Item":
                // select player to give/use/etc item.
                ScrollBetweenCharacters(key);
                if (key == VK_A || key == VK_D) {
                    Screen = "Item2";
                }
                break;
            case "Item2":
                // select item.
                ScrollBetweenAssets(key, Party.get(NumericalOption % 1000).s.item.length);
                if (key == VK_A || key == VK_D) {
                    if (Party.get(NumericalOption % 1000).s.item[NumericalOption / 1000] != null) {
                        Screen = "ItemAction";
                        SavedOption = NumericalOption;
                        NumericalOption = 0;
                        item_action = 0;
                    }
                }
                break;
            case "ItemAction":
                ScrollBetweenItemActions(key);
                if (key == VK_A || key == VK_D) {
                    if (item_action == 0) {
                        menuMessage.put("Use3", "Item Used!");
                        Screen = "Use3";
                    } else if (item_action == 1) {
                        Screen = "Give3";
                    } else if (item_action == 2) {
                        Screen = "Equip3";
                        EntityStatsBlock es = Party.get(SavedOption % 1000).s;
                        ToggleEquip(es, es.item[SavedOption / 1000], SavedOption / 1000);
                    } else if (item_action == 3) {
                        Screen = "Inspect3";
                        EntityStatsBlock es = Party.get(SavedOption % 1000).s;
                        menuMessage.put("Inspect3", MakeOneLiner(es.item[SavedOption / 1000]));
                    }
                }
                break;
            case "Equip3":
            case "Use3":
            case "Inspect3":
                if (key == VK_A || key == VK_D) {
                    MainMenu();
                }
                break;
            case "Give3":
                // (if give) select recipient.
                ScrollBetweenCharacters(key);
                if (key == VK_A || key == VK_D) {
                    Item i = Party.get(SavedOption % 1000).s.item[SavedOption / 1000];
                    boolean slot_available = GiveItem(Party.get(NumericalOption % 1000), i);
                    if (slot_available) {
                        Party.get(SavedOption % 1000).s.item[SavedOption / 1000] = null;
                        Screen = "Item4";
                    }
                }
                break;
            case "Give4":
                // (if give) select recipient.
                if (key == VK_A || key == VK_D) {
                    MainMenu();
                }
                break;
            case "Spells":
                ScrollBetweenCharacters(key);
                if (key == VK_A || key == VK_D) {
                    MainMenu();
                }
                break;
            case "Study":
                ScrollBetweenCharacters(key);
                if (key == VK_A || key == VK_D) {
                    MainMenu();
                }
                break;
            case "StatusNewLeader":
                return 2;
            default:
                break;
        }
    return 1;
  }
}
