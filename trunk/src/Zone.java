import event.GameEvent;
import static interface_elements.Notification.Add;
import static java.lang.Integer.parseInt;
import static java.lang.System.getProperty;
import static java.lang.System.out;
import static parsing.StringExtraction.getCharName;

public class Zone {

  public static String PrepareMapSwitch(int zonenum) {
    String target = cur_script
        .getProperty("zone." + zonenum + ".target");
        mapMarker = cur_script.getProperty("zone." + zonenum
        + ".mark", null);
    if (IsBattleNeeded(target) == false) {
      target = GetNextMapName(target);
    }

    if (target == null) {
            out.println("Error: Zone " + zonenum
          + " has no target map defined for the mapswitch. Ignoring...");
    }
    return target;
  }

  public static void noKey(WalkFrame f, String item, String key) {
    GameEvent e = new GameEvent();
    e.type = "text";
    e.event_text.add("This " + item + " is locked. It requires a " + key
        + " Key to open.");
    e.next_event.add("-1");
    f.ResolveEvent(e);
  }

  /* Execute Zones */
  public static void WalkFrameExecZone(int zonenum, int zone_x, int zone_y,
      WalkFrame f, boolean adjacent) {

    if (zonenum < 1)
      return;

    if (cur_script == null) {
            out.println("Error: The map script has not been buffered.");
      return;
    }

    /* Handle main condition for triggering zone or not. */
    String condition = cur_script.getProperty(
        "zone." + zonenum + ".condition", "always");
    if (!condition.equals("always")) {
      if (! compare(condition)) {
        return;
      }
    }

    String adj_zone = cur_script.getProperty("zone." + zonenum
        + ".adjacent", "false");

        /* Chests, doors and levers are always adjacent activated. */
        switch (cur_script.getProperty("zone." + zonenum + ".type")) {
            case "chest":
                adj_zone = "true";
                break;
            case "door":
                adj_zone = "true";
                break;
            case "lever":
                adj_zone = "true";
                break;
            default:
                break;
        }

    if (adj_zone.equalsIgnoreCase("false") && adjacent == true) {
      return;
    }
    if (adj_zone.equalsIgnoreCase("true") && adjacent == false) {
      return;
    }

    /*
     * Resolve probability...null event of random 0-100 number is less or equal
     * to probability
     */
    /*
     * double prob = Double.parseDouble(Buffer.cur_script.getProperty("zone." +
     * zonenum + ".probability", "1.0"));
     * 
     * if (prob <= Math.random()) { System.out.println(prob); return; }
     */

    String reventfile = cur_script.getProperty("zone." + zonenum
        + ".eventfile", "none");
    if (!reventfile.equals("none")) {
            out.println("Loading in eventfile: " + reventfile);
            initGameEventFile(getProperty("user.dir") + "/events/"
          + reventfile);
    }

    String type = cur_script.getProperty("zone." + zonenum + ".type");
    if (null == type) {
            out.println("Error: Zone " + zonenum
          + " has no defined type. Ignoring...");
      return;
    } else switch (type) {
            case "event":
                String ename = cur_script.getProperty("zone." + zonenum + ".event", "error");
                if (ename.equals("error")) {
                    out.println("ERROR: Field zone." + zonenum
                            + ".event does not appear to exist in the map .scriptfile!");
                } else {
                    f.nextEvent = f.ResolveEvent(findEvent(ename));
                    f.repaint();
                }
                break;
            case "mapswitch":
                String target = PrepareMapSwitch(zonenum);
                f.SwitchMap(target);
                break;
            case "notify":
                String text = cur_script.getProperty("zone." + zonenum + ".text");
                String charname = getCharName(text);
                if (InParty(charname) || charname.length() == 0) {
                    Add(f.getGraphics(), text);
                    stripZoneNumber();
                }
                break;
            case "text":
                {
                    GameEvent e = new GameEvent();
                    e.type = "text";
                    e.event_text.add(cur_script.getProperty("zone." + zonenum
                            + ".text", "Error: developer forgot to put text here!"));
                    e.next_event.add("-1");
                    f.ResolveEvent(e);
                    return;
                }
            case "bigtext":
                {
                    GameEvent e = new GameEvent();
                    e.type = "bigtext";
                    e.event_text.add(cur_script.getProperty("zone." + zonenum
                            + ".textfile"));
                    e.next_event.add("-1");
                    f.ResolveEvent(e);
                    return;
                }
            case "door":
                {
                    String key = cur_script.getProperty("zone." + zonenum + ".key", "");
                    if (key.length() > 0) {
                        if (!hasKey(key)) {
                            noKey(f, "door", key);
                            return;       }
                    }
                    GameEvent e = new GameEvent();
                    e.type = "open_door";
                    e.event_text.add("" + zonenum);
                    e.next_event.add("-1");
                    f.ResolveEvent(e);
                    return;
                }
            case "chest":
                {
                    /* Chest handling code. */
                    String chest_contents = cur_script.getProperty("zone." + zonenum
                            + ".contents");
                    String chest_flag = cur_script.getProperty("zone." + zonenum
                            + ".id", curMapName + "." + zonenum);
                    String key = cur_script.getProperty("zone." + zonenum + ".key", "");
                    if (getChestVar(chest_flag) == true) {
                        return;
                    }
                    if (key.length() > 0) {
                        if (!hasKey(key)) {
                            noKey(f, "chest", key);
                            return;       }
                    }
                    String[] itemList = chest_contents.split(",");
                    int item_count = 0;
                    for (String item : itemList) {
                        if (item.matches("[0-9]+G")) {
                            continue;
                        } else {
                            item_count++;
                        }
                    }             GameEvent e = new GameEvent();
                    e.type = "text";
                    /* If there are no slots available, then we don't even open the chest! */
                    if (item_count > getNumberOfAvailableItemSlots()) {
                        e.event_text
                                .add("We have too many items already! We can't carry this as well...");
                        e.next_event.add("-1");
                        f.ResolveEvent(e);
                        return;     }
                    for (String item : itemList) {
                        if (item.matches("[0-9]+G")) {
                            gold += parseInt(item.substring(0, item.length() - 1));
                        } else {
                            GiveItemToParty(item);
                        }
                    }
                    e.event_text.add("Received " + chest_contents);
                    e.next_event.add("-1");
                    f.ResolveEvent(e);
                    setChestVar(chest_flag, true); // chest is set as open
                    break;
                }
            case "trap":
                out.println("trap.");
                String tname = cur_script.getProperty("zone." + zonenum
                        + ".trapname", "error");
                if (tname.equals("error")) {
                    out.println("ERROR: Field zone." + zonenum
                            + ".trapname does not appear to exist in the map .scriptfile!");
                } else {
                    String tname2 = resolveTrapName(tname);
                    /* Remove the "trap" zone, so that it doesn't trigger multiple times. */
                    stripZone();
                    stripSpot();
                    /* ...and now we resolve the trap */
                    f.resolveTrap(tname2);
                    f.repaint();
                    return;
                }
                break;
            case "lever":
                int lever_off = parseInt(cur_script.getProperty("lever.off"));
                int lever_on = parseInt(cur_script.getProperty("lever.on"));
                int cur_tile_value = getCurMap().getValue(zone_x, zone_y, 1);
                boolean toggle_lever = false;
                if (cur_tile_value == lever_off) {
                    toggle_lever = true;
                    getCurMap().setValue(zone_x, zone_y, 1, lever_on);
                } else if (cur_tile_value == lever_on) {
                    toggle_lever = true;
                    getCurMap().setValue(zone_x, zone_y, 1, lever_off);
                }
                if (toggle_lever) {
                    getCurMap().setObsInZone(zonenum, -1);
                    getCurMap().setTileInZone(zonenum, 6, -parseInt(cur_script.getProperty("lever.covertile")));
                    getCurMap().setValue(zone_x, zone_y, 3, 1);
                    getCurMap().setValue(zone_x, zone_y, 6, 0);
                }
                break;
            default:
                break;
        }

  }

  // public static int BattleFrameExecZoneStay(int zonenum, BattleFrame f) {
  // Create when player resides in a crucial zone at the end of a turn.
  // }

  public static int BattleFrameExecZoneAdj(int zonenum, BattleFrame f) {

    if (zonenum < 1)
      return 1;

    if (cur_script == null) {
            out.println("Error: The map script has not been buffered.");
      return 1;
    }

    String type = cur_script.getProperty("zone." + zonenum + ".type");


    if (null == type) {
            out.println("Error: Zone " + zonenum
          + " has no defined type. Ignoring...");
      return 1;
    } else /* Go over all the types. */ switch (type) {
            case "mapswitch":
                String target = PrepareMapSwitch(zonenum);
                f.SwitchMap(target);
                return 0;
            case "chest":
                /* Chest handling code. */
                String chest_contents = cur_script.getProperty("zone." + zonenum
                        + ".contents");
                String chest_flag = cur_script.getProperty("zone." + zonenum
                        + ".id");
                if (getChestVar(chest_flag) == true) {
                    return 1;
                }
                String[] itemList = chest_contents.split(",");
                int item_count = 0;
                for (String item : itemList) {
                    if (item.matches("[0-9]+G")) {
                        continue;
                    } else {
                        item_count++;
                    }
                }         GameEvent e = new GameEvent();
                e.type = "text";
                /* If there are no slots available, then we don't even open the chest! */
                if (item_count > getNumberOfAvailableItemSlots()) {
                    e.event_text
                            .add("We have too many items already! We can't carry this as well...");
                    e.next_event.add("-1");
                    f.ResolveTextEvent(e);
                    return 1;
                }
                for (String item : itemList) {
                    if (item.matches("[0-9]+G")) {
                        gold += parseInt(item.substring(0, item.length() - 1));
                    } else {
                        GiveItemToParty(item);
                    }
                }
                e.event_text.add("Received " + chest_contents);
                e.next_event.add("-1");
                f.ResolveTextEvent(e);
                setChestVar(chest_flag, true); // chest is set as open
                return 0;
            default:
                break;
        }
    return 1;
  }

}
