import event.GameEvent;
import interface_elements.Notification;

public class Zone {

  public static String PrepareMapSwitch(int zonenum) {
    String target = Buffer.cur_script
        .getProperty("zone." + zonenum + ".target");
    Buffer.mapMarker = Buffer.cur_script.getProperty("zone." + zonenum
        + ".mark", null);
    if (EventScriptEngine.IsBattleNeeded(target) == false) {
      target = Lib_Util.GetNextMapName(target);
    }

    if (target == null) {
      System.out.println("Error: Zone " + zonenum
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

    if (Buffer.cur_script == null) {
      System.out.println("Error: The map script has not been buffered.");
      return;
    }

    /* Handle main condition for triggering zone or not. */
    String condition = Buffer.cur_script.getProperty(
        "zone." + zonenum + ".condition", "always");
    if (!condition.equals("always")) {
      if (!EventScriptEngine.compare(condition)) {
        return;
      }
    }

    String adj_zone = Buffer.cur_script.getProperty("zone." + zonenum
        + ".adjacent", "false");

    /* Chests, doors and levers are always adjacent activated. */
    if (Buffer.cur_script.getProperty("zone." + zonenum + ".type").equals(
        "chest")) {
      adj_zone = "true";
    } else if (Buffer.cur_script.getProperty("zone." + zonenum + ".type")
        .equals("door")) {
      adj_zone = "true";
    } else if (Buffer.cur_script.getProperty("zone." + zonenum + ".type")
        .equals("lever")) {
      adj_zone = "true";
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

    String reventfile = Buffer.cur_script.getProperty("zone." + zonenum
        + ".eventfile", "none");
    if (!reventfile.equals("none")) {
      System.out.println("Loading in eventfile: " + reventfile);
      Lib_Util.initGameEventFile(System.getProperty("user.dir") + "/events/"
          + reventfile);
    }

    String type = Buffer.cur_script.getProperty("zone." + zonenum + ".type");
    if (type == null) {
      System.out.println("Error: Zone " + zonenum
          + " has no defined type. Ignoring...");
      return;
    } else if (type.equals("event")) {

      String ename = Buffer.cur_script.getProperty(
          "zone." + zonenum + ".event", "error");
      if (ename.equals("error")) {
        System.out.println("ERROR: Field zone." + zonenum
            + ".event does not appear to exist in the map .scriptfile!");
      } else {
        f.nextEvent = f.ResolveEvent(Buffer.events.elementAt(Buffer
            .findEvent(ename)));
        f.repaint();
      }
    } else if (type.equals("mapswitch")) {
      String target = PrepareMapSwitch(zonenum);
      f.SwitchMap(target);

    } else if (type.equals("notify")) {
      String text = Buffer.cur_script.getProperty("zone." + zonenum + ".text");
      String charname = parsing.StringExtraction.getCharName(text);
      if (Buffer.InParty(charname) || charname.length() == 0) {
        Notification.Add(f.getGraphics(), text);
        Buffer.stripZoneNumber();
      }
    } else if (type.equals("text")) {
      GameEvent e = new GameEvent();
      e.type = "text";

      e.event_text.add(Buffer.cur_script.getProperty("zone." + zonenum
          + ".text", "Error: developer forgot to put text here!"));
      e.next_event.add("-1");
      f.ResolveEvent(e);
      return;

    } else if (type.equals("bigtext")) {
      GameEvent e = new GameEvent();
      e.type = "bigtext";
      e.event_text.add(Buffer.cur_script.getProperty("zone." + zonenum
          + ".textfile"));
      e.next_event.add("-1");
      f.ResolveEvent(e);
      return;
    } else if (type.equals("door")) {
      String key = Buffer.cur_script
          .getProperty("zone." + zonenum + ".key", "");

      if (key.length() > 0) {
        if (!EventScriptEngine.hasKey(key)) {
          noKey(f, "door", key);
          return;
        }
      }

      GameEvent e = new GameEvent();
      e.type = "open_door";
      e.event_text.add("" + zonenum);
      e.next_event.add("-1");
      f.ResolveEvent(e);
      return;
    } else if (type.equals("chest")) {
      /* Chest handling code. */

      String chest_contents = Buffer.cur_script.getProperty("zone." + zonenum
          + ".contents");
      String chest_flag = Buffer.cur_script.getProperty("zone." + zonenum
          + ".id", Buffer.curMapName + "." + zonenum);
      String key = Buffer.cur_script
          .getProperty("zone." + zonenum + ".key", "");

      if (EventScriptEngine.getChestVar(chest_flag) == true) {
        return;
      }
      if (key.length() > 0) {
        if (!EventScriptEngine.hasKey(key)) {
          noKey(f, "chest", key);
          return;
        }
      }
      String[] itemList = chest_contents.split(",");
      int item_count = 0;
      for (String item : itemList) {
        if (item.matches("[0-9]+G")) {
          continue;
        } else {
          item_count++;
        }
      }

      GameEvent e = new GameEvent();
      e.type = "text";

      /* If there are no slots available, then we don't even open the chest! */
      if (item_count > Buffer.getNumberOfAvailableItemSlots()) {
        e.event_text
            .add("We have too many items already! We can't carry this as well...");
        e.next_event.add("-1");
        f.ResolveEvent(e);
        return;
      }

      for (String item : itemList) {
        if (item.matches("[0-9]+G")) {
          Buffer.gold += Integer.parseInt(item.substring(0, item.length() - 1));
        } else {
          Buffer.GiveItemToParty(item);
        }
      }
      e.event_text.add("Received " + chest_contents);
      e.next_event.add("-1");
      f.ResolveEvent(e);
      EventScriptEngine.setChestVar(chest_flag, true); // chest is set as open

    } else if (type.equals("trap")) {
      System.out.println("trap.");
      String tname = Buffer.cur_script.getProperty("zone." + zonenum
          + ".trapname", "error");
      if (tname.equals("error")) {
        System.out.println("ERROR: Field zone." + zonenum
            + ".trapname does not appear to exist in the map .scriptfile!");
      } else {

        String tname2 = Traps.resolveTrapName(tname);

        /* Remove the "trap" zone, so that it doesn't trigger multiple times. */
        Buffer.stripZone();
        Buffer.stripSpot();

        /* ...and now we resolve the trap */
        f.resolveTrap(tname2);
        f.repaint();
        return;
      }
    } else if (type.equals("lever")) {
      int lever_off = Integer.parseInt(Buffer.cur_script
          .getProperty("lever.off"));
      int lever_on = Integer
          .parseInt(Buffer.cur_script.getProperty("lever.on"));

      int cur_tile_value = Buffer.getCurMap().getValue(zone_x, zone_y, 1);
      boolean toggle_lever = false;

      if (cur_tile_value == lever_off) {
        toggle_lever = true;
        Buffer.getCurMap().setValue(zone_x, zone_y, 1, lever_on);
      } else if (cur_tile_value == lever_on) {
        toggle_lever = true;
        Buffer.getCurMap().setValue(zone_x, zone_y, 1, lever_off);
      }
      if (toggle_lever) {
        Buffer.getCurMap().setObsInZone(zonenum, -1);
        Buffer.getCurMap()
            .setTileInZone(
                zonenum,
                6,
                -Integer.parseInt(Buffer.cur_script
                    .getProperty("lever.covertile")));
        Buffer.getCurMap().setValue(zone_x, zone_y, 3, 1);
        Buffer.getCurMap().setValue(zone_x, zone_y, 6, 0);
      }
    }

  }

  // public static int BattleFrameExecZoneStay(int zonenum, BattleFrame f) {
  // Create when player resides in a crucial zone at the end of a turn.
  // }

  public static int BattleFrameExecZoneAdj(int zonenum, BattleFrame f) {

    if (zonenum < 1)
      return 1;

    if (Buffer.cur_script == null) {
      System.out.println("Error: The map script has not been buffered.");
      return 1;
    }

    String type = Buffer.cur_script.getProperty("zone." + zonenum + ".type");

    /* Go over all the types. */
    if (type == null) {
      System.out.println("Error: Zone " + zonenum
          + " has no defined type. Ignoring...");
      return 1;
    } else if (type.equals("mapswitch")) {
      String target = PrepareMapSwitch(zonenum);
      f.SwitchMap(target);
      return 0;
    } else if (type.equals("chest")) {
      /* Chest handling code. */

      String chest_contents = Buffer.cur_script.getProperty("zone." + zonenum
          + ".contents");
      String chest_flag = Buffer.cur_script.getProperty("zone." + zonenum
          + ".id");

      if (EventScriptEngine.getChestVar(chest_flag) == true) {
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
      }

      GameEvent e = new GameEvent();
      e.type = "text";

      /* If there are no slots available, then we don't even open the chest! */
      if (item_count > Buffer.getNumberOfAvailableItemSlots()) {
        e.event_text
            .add("We have too many items already! We can't carry this as well...");
        e.next_event.add("-1");
        f.ResolveTextEvent(e);
        return 1;
      }

      for (String item : itemList) {
        if (item.matches("[0-9]+G")) {
          Buffer.gold += Integer.parseInt(item.substring(0, item.length() - 1));
        } else {
          Buffer.GiveItemToParty(item);
        }
      }
      e.event_text.add("Received " + chest_contents);
      e.next_event.add("-1");
      f.ResolveTextEvent(e);
      EventScriptEngine.setChestVar(chest_flag, true); // chest is set as open
      return 0;
    }
    return 1;
  }

}
