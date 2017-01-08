import event.GameEvent;
import graphics.ConvertImage;
import graphics.LoadImage;
import io.TileGroup;
import item.Equip;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.io.*;

import roles.Personality;
import state.EntityStatsBlock;
import state.GameState;

/*
 Lib_Util.java
 (c)1999-2008 SSC Development Team
 Function: Managing generally useful functions.
 Allowed Dependencies: None
 */

public class Lib_Util {

  public static int dect(int i) {
    i -= 1;
    if (i < 0) {
      i = Buffer.tilesize - 1;
    }
    return i;
  }

  public static int inct(int i) {
    i += 1;
    if (i >= Buffer.tilesize) {
      i = 0;
    }
    return i;
  }

  /*
   * Calculate obstacles to be placed for player move range using Devlyn's ugly
   * Bucketfill algorithm ;)
   */

  public static int[][] calcMoveArea(EntityStatsBlock e) {
    int matrix[][] = new int[(e.move * 2) + 3][(e.move * 2) + 3];
    int mp[][] = new int[(e.move * 2) + 3][(e.move * 2) + 3];
    int width = (e.move * 2) + 2;
    int movepoints = e.move * 10;

    // System.out.println("width: "+Buffer.getCurMap().getWidth()+" height: "+Buffer.getCurMap().getHeight());

    matrix[e.move + 1][e.move + 1] = 1;

    int[] xoff = { -1, 1, 0, 0 };
    int[] yoff = { 0, 0, -1, 1 };
    int maxx = Buffer.getCurMap().getWidth() - 1;
    int maxy = Buffer.getCurMap().getHeight() - 1;

    for (int i = 1; i < width; i++) {
      for (int x = 1; x < width; x++) {
        for (int y = 1; y < width; y++) {
          if (matrix[x][y] == i) {

            int rx = (e.x / Buffer.tilesize) - e.move - 1 + x;
            int ry = (e.y / Buffer.tilesize) - e.move - 1 + y;

            // System.out.println(e.x+" "+e.y+" "+rx+" "+ry+" "+Buffer.getCurMap().getWidth()+" "+Buffer.getCurMap().getHeight());
            if (rx > maxx || ry > maxy) {
              continue;
            }

            // System.out.println("x/y:"+rx+" "+ry+" mp:"+mp[x][y]);

            for (int j = 0; j < 4; j++) {
              int adjx = x + xoff[j];
              int adjy = y + yoff[j];
              if (matrix[adjx][adjy] == 0) {

                mp[adjx][adjy] = mp[x][y]
                    + Stats.getTileMoveCost(rx + xoff[j], ry + yoff[j]);

                if (mp[adjx][adjy] <= movepoints) {
                  if (rx > 0 && ry > 0 && rx < maxx && ry < maxy) {
                    matrix[adjx][adjy] = i + 1;
                  } else {
                    matrix[adjx][adjy] = -1;
                  }
                } else {
                  matrix[adjx][adjy] = -1;
                }
              }
            }
          }
        }
      }
    }

    return (matrix);

  }

  public static Tileset ImportIntoTileset(String filename, Tileset b) {

    // TODO:Check if file exists and if it's the right kind of image!
    Tileset imported = new Tileset(filename, Buffer.tilesize, Buffer.tilesize,
        false);
    for (int i = 0; i < imported.getLength(); i++) {
      b.addTile();
      b.setTile(b.getLength() - 1, imported.getTile(i));
    }

    return b;
  }

  public static void configInit() {
    Properties config = Lib_Util.ReadProperties("config/settings.cfg");

    int fd = Integer.parseInt(config.getProperty("FullDraw", "0"));
    if (fd > 0) {
      Buffer.FullDraw = true;
    } else {
      Buffer.FullDraw = false;
    }

    int mo = Integer.parseInt(config.getProperty("MusicOn", "0"));
    if (mo > 0) {
      Buffer.MusicOn = true;
    } else {
      Buffer.MusicOn = false;
    }

    int aae = Integer.parseInt(config.getProperty("AnimateAllEnts", "0"));
    if (aae > 0) {
      Buffer.AnimateAllEnts = true;
    } else {
      Buffer.AnimateAllEnts = false;
    }

    Buffer.TimerDelay = Integer
        .parseInt(config.getProperty("TimerDelay", "13"));
    Buffer.AnimDelay = Integer.parseInt(config.getProperty("AnimDelay", "20"));
    Buffer.PixelSkip = Integer.parseInt(config.getProperty("PixelSkip", "2"));
    Buffer.ScaleRatio = Double.parseDouble(config.getProperty("ScaleRatio",
        "2.0"));
    Buffer.Intro = Integer.parseInt(config.getProperty("Intro", "1"));
  }

  public static String GetNextMapName(String map) {
    Properties scrfile = Lib_Util.ReadProperties("maps/" + map + ".scriptfile");
    return scrfile.getProperty("general.nextmap");
  }

  public static boolean SpawnTileGroup(int count, int xsize, int ysize, String name) {
    for (int i = 0; i < count; i++) {
      int x = (int) (Math.random() * ((double) xsize));
      int y = (int) (Math.random() * ((double) ysize));
      if (Buffer.getCurMap().getValue(x, y, 1) < 1
          && Buffer.getCurMap().getValue(x, y, 5) < 1 && !Buffer.hasEntity(x,y)) {
        //System.out.println(name+" PLACED " + x + " " + y);
        Lib_Map.DrawTileGroup(Buffer.getCurMap(), x, y, new TileGroup(name).tiles());
      } else {
        i--;
      }
    }
    return true;
  }
  
  public static boolean SpawnTile(int count, int xsize, int ysize, int layer, int value, boolean obs) {
    for (int i = 0; i < count; i++) {
      int x = (int) (Math.random() * ((double) xsize));
      int y = (int) (Math.random() * ((double) ysize));
      if (Buffer.getCurMap().getValue(x, y, 1) < 1
          && Buffer.getCurMap().getValue(x, y, 5) < 1 && !Buffer.hasEntity(x,y)) {
        //System.out.println(name+" PLACED " + x + " " + y);
       Buffer.getCurMap().setValue(x, y, layer, value);
       if(obs) {
         Buffer.getCurMap().setValue(x, y, 5, value);
       }
      } else {
        i--;
      }
    }
    return true;
  }
  
  public static void SpawnZoneLine(String direction, int value, int zone_num) {
    if(direction.toLowerCase().equals("x")) {
      for(int i = 0; i < Buffer.getCurMap().width; i++) {
        Buffer.getCurMap().setValue(value, i, 4, zone_num);
      }
    }
    if(direction.toLowerCase().equals("y")) {
      for(int i = 0; i < Buffer.getCurMap().height; i++) {
        Buffer.getCurMap().setValue(i, value, 4, zone_num);
      }
    }
  }

  /*
   * Loads a map along with all sprites and tiles: Game only! returns 0 if
   * battle map, 1 if walkabout map
   */
  public static int loadMap(String name) {
    // initPartyFile(); //temp!
    System.out.println("Loading: maps/" + name + ".scriptfile");
    int type = initScriptFile("maps/" + name + ".scriptfile");
    Buffer.map_type = type;
    // Added by elvenfyre to enable placement of entityfile name in scriptfile

    if (Buffer.map_type != 2) {
      if (Buffer.entityFile == null) {
        Buffer.entityFile = name;
      }
      if (Buffer.mapFile == null) {
        Buffer.mapFile = name;
      }
      // end elvenfyres addition
      boolean generated = false;
      if (Buffer.cur_script.getProperty("general.generated", "false").equals(
          "true")) {
        generated = true;
      }

      System.out.println("generated: "+generated+", in cache: "+Buffer.InMapCache(Buffer.mapFile)+", "+Buffer.map_cache.size());
      
      int xsize = 0;
      int ysize = 0;
      if (!generated) {
        try {
          // Deserialize from a file
          File file = new File("maps/" + Buffer.mapFile + ".smf"); // starting
                                                                   // map
                                                                   // is
                                                                   // start.smf!
          ObjectInputStream in = new ObjectInputStream(
              new FileInputStream(file));
          // Deserialize the object
          System.out.println("LOAD1");
          WalkMap o = Lib_Util.SMF_WalkMap12WalkMap((SMF_WalkMap1) in
              .readObject());
          System.out.println("LOAD2");
          Buffer.initializeTiles(o);
          Buffer.setCurMap(o);
          in.close();
        } catch (ClassNotFoundException e) {
          System.out.println(e);
          System.out.println("maps/" + Buffer.mapFile
              + ".smf seems to be corrupted or in an unrecognized format!");
        } catch (IOException e) {
          System.out.println(e);
          System.out
              .println("maps/" + Buffer.mapFile + ".smf refuses to load!");
        }
      }
      // else: we generate a map.
      else if (Buffer.InMapCache(Buffer.mapFile)) {
        Buffer.initializeTiles(Buffer.getFromMapCache(Buffer.mapFile));
        Buffer.setCurMap(Buffer.getFromMapCache(Buffer.mapFile));
        generated = false;
      }
      else {
        System.out.println("Map Cache size = "+Buffer.map_cache.size());
        String linkedtileset = Buffer.cur_script.getProperty("gen.tileset",
            "kalavia.tiles");
        xsize = Integer.parseInt(Buffer.cur_script.getProperty("gen.xsize",
            "30"));
        ysize = Integer.parseInt(Buffer.cur_script.getProperty("gen.ysize",
            "30"));

        Tileset t = Lib_Util.SMF_Tileset12Tileset((SMF_Tileset1) FileIO
            .LoadTileset("maps/" + linkedtileset));
        WalkMap o = new WalkMap(t, xsize, ysize, 48);
        Buffer.setCurMap(o);
        System.out.println("MAP CACHE SIZE: "+Buffer.map_cache.size());
        Buffer.setInMapCache(Buffer.mapFile, o);
        System.out.println("MAP CACHE SIZE: "+Buffer.map_cache.size());
      }

      // must be done after both entity file has been read as well as map
      // tileset painted on
      System.out.println("ENTITYFILE LOADED. Party Leader = "
          + Buffer.Party.get(0).s.name + " entitycount = " + Buffer.numEnts());
      initEntityFile("maps/" + Buffer.entityFile + ".entityfile", type);
      placeParty();

      // Trigger if map contents needs to be generated.
      if (generated) {
        int trees = Integer.parseInt(Buffer.cur_script.getProperty("gen.trees",
            "0"));
        SpawnTileGroup(trees, xsize, ysize, "smalltree.txt");
        
        int stones = Integer.parseInt(Buffer.cur_script.getProperty("gen.stones",
            "0"));
        SpawnTile(stones, xsize, ysize, 1, 440, true);
        
        int zone_num = 0;
        while(true) {
          zone_num++;
          String zone_type = Buffer.cur_script.getProperty("zone."+zone_num+".type",
              "None");
          if(zone_type.equals("None")) {
            break;
          }
          String zone_loc = Buffer.cur_script.getProperty("gen.zone."+zone_num,
            "None");
          if(zone_loc.toLowerCase().equals("east")) {
            SpawnZoneLine("x", xsize-1, zone_num); 
          }
          if(zone_loc.toLowerCase().equals("west")) {
            SpawnZoneLine("x", 0, zone_num); 
          }
          if(zone_loc.toLowerCase().equals("north")) {
            SpawnZoneLine("y", 0, zone_num); 
          }
          if(zone_loc.toLowerCase().equals("south")) {
            SpawnZoneLine("y", ysize-1, zone_num); 
          }
          
        }

      }

      // for(int i = 0; i < Buffer.numEnts(); i++) {
      // System.out.println("I:"+i+" resptext = "+Buffer.getEnt(i).resptext);
      // }

      // Load tiles as volatile images!

      Lib_Image.initMap(Buffer.getCurMap());
    } else {
      // movie
      if (Buffer.frameFile == null) {
        Buffer.frameFile = name;
      }
      initFrameFile("maps/" + Buffer.frameFile + ".framefile", type);
    }
    return type;
  }

  /*
   * places the party members on reloads and initial load. called directly on
   * initial party file load, but through placeParty on subsequent map loads.
   */
  private static void place(int i) {
    Buffer.Party.elementAt(i).s.x = Buffer.tilesize * (Buffer.StartX + i / 2);
    Buffer.Party.elementAt(i).s.y = Buffer.tilesize * (Buffer.StartY + i % 2);
  }

  /*
   * On map reloads you don't want to reload all the stats as it resets level
   * advancements etc. instead, we keep all the stats and just adjust the x/y
   * values of the party members. This is where placeParty kicks in :)
   */
  public static void placeParty() {
    for (int i = 0; i < Buffer.Party.size(); i++) {
      // Buffer.checkAlive(i);
      place(i);
    }
  }

  /* initItemFile is called by Shiny_Sword.class at the beginning of the game. */
  public static void initOrganisationFile() {
    Properties itemfile = Lib_Util.ReadProperties(System
        .getProperty("user.dir") + "/gamefiles/organisationfile");

    boolean stop = false;
    int i = 0;
    while (!stop) {
      String orgname = itemfile.getProperty(i + ".name", "none");

      if (orgname.equals("none")) {
        stop = true;
      } else {

        EventScriptEngine.addOrg(orgname);
        i++;

      }
    }
    System.out.println("Organisations loaded.");
  }

  /* initShopFile is called by Shiny_Sword.class at the beginning of the game. */
  public static void initShopFile() {
    Properties shopfile = Lib_Util.ReadProperties(System
        .getProperty("user.dir") + "/gamefiles/shopfile");

    boolean stop = false;
    int i = 0;
    while (!stop) {
      String sname = shopfile.getProperty(i + ".sname", "none");

      if (sname.equals("none")) {
        stop = true;
      } else {

        Shop h = new Shop();
        h.shopformap = sname;
        h.shoptype = shopfile.getProperty(i + ".shoptype", "weapons");

        int totalitems = 0;
        int j = 0;
        while (true) {
          String temp = shopfile.getProperty(i + ".product[" + j + "]",
              "INVALID");
          if (!temp.equals("INVALID")) {
            totalitems++;
          } else {
            break;
          }
          j++;
        }

        // creates the new array of products
        h.addProducts(totalitems);

        // adds the values to the array of products
        j = 0;
        while (true) {
          String temp = shopfile.getProperty(i + ".product[" + j + "]");
          if (temp != null) {
            h.product[j] = temp;
          } else {
            break;
          }
          j++;
        }

        Buffer.shop.addElement(h);

        i++;

      }
    }
  }

  public static void addPartyMember(int i, Properties entfile) {

    String source = entfile.getProperty(i + ".source", "none");

    String charname = entfile.getProperty(i + ".name");
    String charclass = entfile.getProperty(i + ".classname", "");
    String chartype = parsing.StringExtraction.PickOne(entfile.getProperty(i
        + ".styles"));
    String element = parsing.StringExtraction.PickOne(entfile.getProperty(i
        + ".elements"));
    int type = Integer.parseInt(entfile.getProperty(i + ".type", "0"));

    float hue = (float) Double.parseDouble(entfile.getProperty(i + ".hue",
        "0.0"));
    float darken = (float) Double.parseDouble(entfile.getProperty(
        i + ".darken", "0.0"));
    Sprite a = new Sprite(source);
    for (int j = 0; j < a.frames.size(); j++) {
      a.frames.setElementAt(
          ConvertImage.Lighten(
              -darken,
              ConvertImage.ChangeHue(hue,
                  ConvertImage.toBufferedImage(a.frames.get(j)))), j);
    }
    Entity e = new Entity(a, 0, 0);

    EntityStatsBlock es = e.s;
    // place will set the right locations later on...

    int j = 0;

    while (j >= 0) {
      String temp = entfile.getProperty(i + ".atkimage[" + j + "]");
      if (temp != null) {
        e.addAtkImage(temp);
        e.img_attack[j] = ConvertImage.ChangeHue(hue,
            ConvertImage.toBufferedImage(e.img_attack[j]));
      } else {
        j = -2;
      }
      j++;
    }
    String prefix = "portraits/";
    e.portrait = LoadImage.getImage(prefix
        + entfile.getProperty(i + ".portrait"));

    es.strength = Integer.parseInt(entfile.getProperty(i + ".strength", "0"));
    es.precision = Integer.parseInt(entfile.getProperty(i + ".precision", "0"));
    es.reflexes = Integer.parseInt(entfile.getProperty(i + ".reflexes", "0"));
    es.endurance = Integer.parseInt(entfile.getProperty(i + ".endurance", "0"));
    es.speed = Integer.parseInt(entfile.getProperty(i + ".speed", "0"));
    es.willpower = Integer.parseInt(entfile.getProperty(i + ".willpower", "0"));
    es.presence = Integer.parseInt(entfile.getProperty(i + ".presence", "0"));

    int ai = Integer.parseInt(entfile.getProperty(i + ".ai", "0"));
    System.out.println("Char = "+i+", AI = "+ai);
    if (ai > 0) {
      es.ai = true;
      es.ai_style = entfile.getProperty(i + ".ai_style", "normal");
    } else {
      es.ai = false;
    } 

    if (type == 0) {
      int level = Integer.parseInt(entfile.getProperty(i + ".level"));
      // System.out.println("LEVEL READ is: "+level+" "+charclass+" "+charname);
      Buffer.Party.add(Stats
          .genCharStats(e, charname, chartype, element, level));

      // new stuff
      for (int k = 0; k < Buffer.Party.lastElement().s.item.length; k++) {
        String iname = entfile.getProperty(i + ".item" + k, "empty");
        if (iname.equals("empty")) {
          Buffer.Party.lastElement().s.item[k] = null;
        } else {
          Buffer.Party.lastElement().s.item[k] = Buffer.findItem(iname);
        }
      }

      // need to change this so it gets it from the class, I'd say.
      Buffer.Party.lastElement().s.weptype = entfile.getProperty(
          i + ".weptype", "none");
      // end new stuff

      /* Equip suitable item(s). */
      for (int k = 0; k < Buffer.Party.lastElement().s.item.length; k++) {
        if (Buffer.Party.lastElement().s.item[k] != null) {
          if (Equip.isItemEquipable(Buffer.Party.lastElement().s,
              Buffer.Party.lastElement().s.item[k])) {
            Equip.EquipItem(Buffer.Party.lastElement().s,
                Buffer.Party.lastElement().s.item[k], k);
            break;
          }
        }
      }

    }
    if (type == 1) {

      Buffer.addEnt(Stats.genMonster(e, charclass, 0));
    }

    /* Adjustments that affect both characters and monsters */
    String resp = entfile.getProperty(i + ".responsive");
    if (resp != null) {

      String rtext = entfile.getProperty(i + ".text");
      if (resp.equals("true") && rtext != null) {
        Buffer.Party.lastElement().s.responsive = true;
        Buffer.Party.lastElement().s.resptext = rtext;
        Buffer.Party.lastElement().s.battleevent = entfile.getProperty(i
            + ".textevent", "none");
        // System.out.println(i+" has text: "+rtext);
      }

    }
  }

  public static void addPartyMember(String name) {

    Properties entfile = Lib_Util.ReadProperties(System.getProperty("user.dir")
        + "/gamefiles/partyfile");

    String source = "";
    int i = 1;
    while (!source.equals("none")) {

      source = entfile.getProperty(i + ".source", "none");
      String charname = entfile.getProperty(i + ".name", "none");
      if (charname.equals(name)) {
        addPartyMember(i, entfile);
        return;
      }
      // System.out.println(source+" "+charname);
      i++;
    }
    System.out.println("Party member " + name
        + " not found in partyfile unfortunately. We checked " + i
        + " entries.");
    return;
  }

  /*
   * Initialize a party file by copying the contents of "partyfile" to the
   * "Party" Vector in the Buffer. The Party Vector serves as a generic storage
   * space for the characters the itemfile is needed too..
   */
  public static void initPartyFile() {
    /*
     * Process:
     * 
     * set up global variable gold. set up party vector, giving each member
     * their startup items, whether they're in the team their sprite, their
     * portrait, their name, etc.
     */

    Properties entfile = Lib_Util.ReadProperties(System.getProperty("user.dir")
        + "/gamefiles/partyfile");

    Buffer.gold = Integer.parseInt(entfile.getProperty("goldstart"));

    boolean stop = false;
    int i = 1; // cycles over entries in partyfile.
    int p = 1; // counter for current partymembers.
    while (!stop) {

      String source = entfile.getProperty(i + ".source", "none");
      String join_later = entfile.getProperty(i + ".joins_later", "yes");

      if (source.equals("none")) {
        stop = true;
      } else if (join_later.equals("no")) {
        addPartyMember(i, entfile);
        place(p - 1);
        p++;
      }
      i++;
    }
  }

  /* Initialize a entity file */
  public static void initEntityFile(String name, int map_type) {
    if (map_type == -1) {
      Buffer.clearAllEnts();
    } else if (map_type == 0) {
      Buffer.resetToPartyOnly();
    } else {
      Buffer.clearAllEnts();
      Buffer.addEnt(Buffer.Party.elementAt(0));
    }

    Properties entfile = Lib_Util.ReadProperties(name);
    Properties itemfile = Lib_Util.ReadProperties(System
        .getProperty("user.dir") + "/gamefiles/itemfile");

    boolean stop = false;
    int i = 1;
    while (!stop) {

      /* Filters to check whether the entity exists here. */
      double probability = Double.parseDouble(entfile.getProperty(i
          + ".probability", "1.0"));
      if (Math.random() > probability) {
        i++;
        continue;
      }

      String condition = entfile.getProperty(i + ".condition", "NotLeader");
      boolean triggered = false;
      if (condition.toLowerCase().contains("inparty")) {
        String charname = entfile.getProperty(i + ".name", "none");
        if (!Buffer.InParty(charname)) {
          i++;
          continue;
        }
        triggered=true;
      } if (condition.toLowerCase().contains("notinparty")) {
        String charname = entfile.getProperty(i + ".name", "none");
        if (Buffer.InParty(charname)) {
          i++;
          continue;
        }
        triggered=true;
      } if (condition.toLowerCase().contains("notleader")) {
        String charname = entfile.getProperty(i + ".name", "none");
        if (Buffer.Party.size() > 0) {
          if (Buffer.Party.get(0).s.name.equals(charname)) {
            System.out.println(charname
                + " is recognized, and should not be on the map.");
            i++;
            continue;
          }
        }
        triggered=true;
      } if (!condition.equals("always") && !triggered) {
        if (condition.startsWith("{")) {
          if (!EventScriptEngine.SysParse(condition)) {
            i++;
            continue;
          }
        } else {
          if (!EventScriptEngine.compare(condition)) {
            i++;
            continue;
          }
        }
      }

      /* Code to create the entity (we assume it does exist here now). */

      String source = entfile.getProperty(i + ".source", "none");

      if (source.equals("none")) {
        stop = true;
      } else {
        String xy = entfile.getProperty(i + ".xy","");
        int tx, ty;
        if(xy.contains(",")) {
          String xys[] = xy.split(",");
          tx = Integer.parseInt(xys[0]);
          ty = Integer.parseInt(xys[1]);
        }
        else { 
          tx = Integer.parseInt(entfile.getProperty(i + ".tx"));
          ty = Integer.parseInt(entfile.getProperty(i + ".ty"));
        }
        int type = Integer.parseInt(entfile.getProperty(i + ".type", "1"));

        float hue = (float) Double.parseDouble(entfile.getProperty(i + ".hue",
            "0.0"));
        float darken = (float) Double.parseDouble(entfile.getProperty(
            i + ".darken", "0.0"));
        
        Sprite a = new Sprite(source);
        for (int j = 0; j < a.frames.size(); j++) {
          a.frames.setElementAt(
              ConvertImage.Lighten(
                  -darken,
                  ConvertImage.ChangeHue(hue,
                      ConvertImage.toBufferedImage(a.frames.get(j)))), j);
        }
        
        Entity e = new Entity(a, tx, ty);
        EntityStatsBlock es = e.s;

        e.s.name = entfile.getProperty(i + ".name", "none");
        if (e.s.name.equals("none")) {
          e.s.name = generators.WordBuilder.Name();
        }
        e.s.classname = entfile.getProperty(i + ".charclass", "NPC");

        // roleplay stats.
        e.s.occupation = entfile.getProperty(i + ".occupation", "undefined");

        es.strength = Integer.parseInt(entfile
            .getProperty(i + ".strength", "0"));
        es.precision = Integer.parseInt(entfile.getProperty(i + ".precision",
            "0"));
        es.reflexes = Integer.parseInt(entfile
            .getProperty(i + ".reflexes", "0"));
        es.endurance = Integer.parseInt(entfile.getProperty(i + ".endurance",
            "0"));
        es.speed = Integer.parseInt(entfile.getProperty(i + ".speed", "0"));
        es.willpower = Integer.parseInt(entfile.getProperty(i + ".willpower",
            "0"));

        es.f = Integer.parseInt(entfile.getProperty(i + ".f", "4"));

        int ai = Integer.parseInt(entfile.getProperty(i + ".ai", "0"));
        if (ai > 0) {
          es.ai = true;
        } else {
          es.ai = false;
        }

        if (type == 0) {
          int level = Integer.parseInt(entfile.getProperty(i + ".level"));
          Buffer.addEnt(Stats.genCharStats(e, e.s.name, e.s.style, e.s.element,
              level));
          String weapon = entfile.getProperty(i + ".weapon", "none");
          Buffer.lastEnt().s.damran = 3;
          Buffer.lastEnt().s.range = 1;

          /*
           * //NEED TO APPLY THIS TO MONSTERS FOR ITEM DROPS
           * Buffer.Party.lastElement().item1 = entfile.getProperty(i+".item1");
           * Buffer.Party.lastElement().item2 = entfile.getProperty(i+".item2");
           * Buffer.Party.lastElement().item3 = entfile.getProperty(i+".item3");
           * Buffer.Party.lastElement().item4 = entfile.getProperty(i+".item4");
           * //need to change this so it gets it from the class, I'd say.
           * Buffer.Party.lastElement().weptype =
           * entfile.getProperty(i+".weptype"); //end new stuff
           */

          /* Add in attack animations for player characters */
          int j = 0;
          if (map_type == 0) {
            while (j >= 0) {
              String temp = entfile.getProperty(i + ".atkimage[" + j + "]");
              if (temp != null) {
                e.addAtkImage(temp);
              } else {
                j = -2;
              }
              j++;
            }
          }
        } else if (type == 1) {

          Buffer.addEnt(Stats.genMonster(e, e.s.classname, map_type));
        }

        String tmp_ai_style = entfile.getProperty(i + ".ai_style", "-1");
        if (!tmp_ai_style.equals("-1")) {
          e.s.ai_style = tmp_ai_style;
        }

        String prefix = "portraits/";
        System.out.println("trying to load " + prefix
            + entfile.getProperty(i + ".portrait", ""));
        e.portrait = graphics.LoadImage.getImage(prefix
            + entfile.getProperty(i + ".portrait", ""));

        /* Adjustments that affect both characters and monsters */
        String resp = (String) entfile.getOrDefault(i + ".responsive",
            "personality");

        if (resp != null) {

          if (resp.equals("true")) {
            String rtext = entfile.getProperty(i + ".text");
            if (rtext != null) {
              Buffer.lastEnt().s.responsive = true;
              if (rtext.equals("shop")) {
                Buffer.lastEnt().s.resptext = rtext + ","
                    + entfile.getProperty(i + ".shoptype", "weapons");
              } else {
                Buffer.lastEnt().s.resptext = rtext;
              }
              Buffer.lastEnt().s.battleevent = entfile.getProperty(i
                  + ".textevent", "none");
              // System.out.println(i+" has text: "+rtext);
            }
          }
          if (resp.equals("smart")) {
            String revent = entfile.getProperty(i + ".event");
            String reventfile = entfile.getProperty(i + ".eventfile", "none");
            if (revent != null) {
              if (!reventfile.equals("none")) {
                System.out.println("Loading in eventfile: " + reventfile);
                initGameEventFile(System.getProperty("user.dir") + "/events/"
                    + reventfile);
              } else {
                System.out
                    .println("Possible Error: no \"eventfile\" field found for smart event "
                        + i
                        + ". Note: this not required for events that reside in the eventfile.");
              }
              Buffer.lastEnt().s.responsive = true;
              Buffer.lastEnt().s.resptext = "trigger:event";
              System.out.println(revent);
              Buffer.lastEnt().loadEvent(revent);
            } else {
              System.out
                  .println("Error in entityfile: responsive set to 'smart', but we did not find any .event property.");
            }
          }
          if (resp.equals("personality")) {
            String personalityfile = entfile.getProperty(
                i + ".personalityfile", "none");
            // TODO: parse personality file here.
            System.out.println("RESP = PERSONALITY for "
                + Buffer.lastEnt().s.name);

            if (e.p == null) {
              Buffer.lastEnt().s.responsive = true;
              int numpieces = name.split("[./]").length;
              Buffer.lastEnt().p = new Personality(Buffer.lastEnt().s,
                  name.split("[./]")[numpieces - 2]);
              Buffer.lastEnt().interactevent = generators.DialogueBuilder
                  .GenerateDialogueEvent(Buffer.lastEnt().p);
              System.out.println("Interactevent generated for "
                  + Buffer.lastEnt().s.name);
              if (Buffer.lastEnt().p == null) {
                System.out.println("But personality is 0? ");
              }
            }
          }

        }

      }
      i++;
    }
  }

  /* Initialize a frame file - for movies */
  private static void initFrameFile(String name, int map_type) {
    Properties framefile = Lib_Util.ReadProperties(name);

    boolean stop = false;
    int i = 1;
    int totalFrames = Integer.parseInt(framefile.getProperty("totalframes"));
    Buffer.movieTicks = new int[totalFrames];
    Buffer.movieFrames = new String[totalFrames];

    while (!stop) {

      String source = framefile.getProperty(i + ".source", "none");
      if (source.equals("none")) {
        stop = true;
      } else {
        String frameName = framefile.getProperty(i + ".framename");
        String frameSource = framefile.getProperty(i + ".source");
        int frameTicks = Integer.parseInt(framefile.getProperty(i
            + ".frameticks"));
        Buffer.movieTicks[i - 1] = frameTicks;
        Buffer.movieFrames[i - 1] = frameSource;
        System.out.println("Here: " + Buffer.movieFrames[i - 1]);
      }
      i++;
    }
  }

  /* Initialize a script file */
  public static int initScriptFile(String name) {
    System.out.println("initScriptFile: " + name);
    Properties scrfile = Lib_Util.ReadProperties(name);

    Buffer.nextMap = scrfile.getProperty("general.nextmap");
    Buffer.currentMusic = scrfile.getProperty("general.music");
    Buffer.StartX = Integer
        .parseInt(scrfile.getProperty("general.startx", "1"));
    Buffer.StartY = Integer
        .parseInt(scrfile.getProperty("general.starty", "1"));
    Buffer.mapFile = scrfile.getProperty("general.mapfile");
    Buffer.entityFile = scrfile.getProperty("general.entityfile");
    Buffer.mapRepeatable = scrfile.getProperty("general.repeating", "no");
    Buffer.cur_script = scrfile;

    if (Buffer.mapMarker != null) {
      Buffer.StartX = Integer.parseInt(scrfile.getProperty("mark."
          + Buffer.mapMarker + ".x", "1"));
      Buffer.StartY = Integer.parseInt(scrfile.getProperty("mark."
          + Buffer.mapMarker + ".y", "1"));
      Buffer.mapMarker = null;
    }

    System.out
        .println("startX: " + Buffer.StartX + " startY: " + Buffer.StartY);

    if (scrfile.getProperty("general.maptype") == null) {
      System.out
          .println("Fatal Error: map type general.maptype is undefined in the scriptfile:"
              + name);
      return (-1);
    }

    if (scrfile.getProperty("general.maptype").equals("movie")) {
      return (2);
    }

    if (scrfile.getProperty("general.maptype").equals("walkabout")) {
      return (1);
    }

    return (0);
  }

  public static void initGameEventFile() {
    initGameEventFile(System.getProperty("user.dir") + "/gamefiles/eventfile");
  }

  public static void initGameEventFile(String name) {
    Properties itemfile = Lib_Util.ReadProperties(name);

    boolean stop = false;
    int i = 0;
    while (!stop) {
      String eventname = itemfile.getProperty(i + ".name", "none");

      if (eventname.equals("none")) {
        stop = true;
      } else {

        GameEvent e = new GameEvent();
        e.name = eventname;
        e.type = itemfile.getProperty(i + ".type", "text");
        int j = 0;
        boolean stop2 = false;
        
        /* More intuitive parsing for shop events */
        if(e.type.equals("shop")) {
          String items = itemfile.getProperty(i + ".items", "");
          if(items.length()>0) {
            String[] is = items.split(",");
            e.event_text.add("generic");
            for(int k=0; k<is.length; k++) {
              e.event_text.add(is[k].trim());
            }
            stop2 = true;
          }
        }
        while (!stop2) {
          String t = itemfile.getProperty(i + ".text." + j, "none");
          if (t.equals("none")) {
            stop2 = true;
          } else if (t.contains(">>")) {
            String[] u = t.split(">>");
            e.event_text.addElement(u[0].trim());
            e.next_event.addElement(u[1].trim());
          } else {
            e.event_text.addElement(t);
            e.next_event.addElement(itemfile
                .getProperty(i + ".next." + j, "-1"));
          }
          j++;
        }
        if (e.type.equals("join")) {
          e.event_text.addElement(itemfile.getProperty(i + ".joinname", "-1"));
        }
        if (e.type.equals("bigtext")) {
          e.event_text.addElement(itemfile.getProperty(i + ".textfile", "-1"));
          e.next_event.add("-1");
        }

        /* TODO: make more scalable. */
        if (Buffer.findEvent(e.name) == null) {
          Buffer.events.put(e.name, e);
        } else {
          stop = true;
        }
        i++;
      }
    }
  }

  /* Read a properties file. */
  public static Properties ReadProperties(String name) {
    Properties p = new Properties();
    try {
      p.load(new FileInputStream(name));
    } catch (IOException e) {
      System.out
          .println("Error reading properties file! Attempted to read property: "
              + name);
      try {
        TimeUnit.MINUTES.sleep(1);
      } catch (InterruptedException e1) {
        System.out.println("Sleep interrupted");
      }
    }
    return (p);
  }

  /* Write a properties file. */
  public static void WriteProperties(Properties p, String name) {
    try {
      p.store(new FileOutputStream(name),
          "This is a Shiny Sword Configuration File");
    } catch (IOException e) {
      System.out.println("Error writing properties file!");
    }
  }

  /* Converts Tile to SMF1 format (max 100000 tiles per tileset) */
  public static SMF_Tile1 Tile2SMF_Tile1(Tile t) {
    SMF_Tile1 smf = new SMF_Tile1(Buffer.tilesize);
    smf.nextTile = t.getNextTile() + (t.landEffect * 100000);
    /* HACK: next tile is smf1 format stored land effect too! */
    smf.rgbs = t.getRgbs();
    return smf;
  }

  /* Converts Tile from SMF1 format */
  public static Tile SMF_Tile12Tile(SMF_Tile1 smf) {
    Tile t = new Tile(Buffer.tilesize);
    t.setRgbs(smf.rgbs);
    t.setNextTile(smf.nextTile % 100000);
    t.landEffect = smf.nextTile / 100000;
    return t;
  }

  /* Converts Tileset to SMF1 format */
  public static SMF_Tileset1 Tileset2SMF_Tileset1(Tileset t) {

    SMF_Tileset1 smf = new SMF_Tileset1(Buffer.tilesize);
    smf.tiles = new Vector<SMF_Tile1>();
    /*
     * Generates a warning but so be it. There shall be no messing around with
     * old classes ;)
     */

    smf.length = t.getLength();

    for (int i = 0; i < t.getLength(); i++) {
      smf.tiles.addElement(Tile2SMF_Tile1(t.getTile(i)));
    }

    return smf;
  }

  /* Converts Tileset from SMF1 format */
  public static Tileset SMF_Tileset12Tileset(SMF_Tileset1 smf) {
    Tileset t = new Tileset();

    /* Adjust size of the Tile vector */
    if (smf.length > t.getLength()) {
      for (int i = t.getLength(); i < smf.length; i++) {
        t.addTile();
      }
    }
    /* Move tiles to the new Tile vector */
    for (int i = 0; i < smf.length; i++) {
      t.setTile(i, SMF_Tile12Tile((SMF_Tile1) smf.tiles.elementAt(i)));
    }

    return t;
  }

  /* Converts Map to SMF1 Format */
  public static SMF_WalkMap1 WalkMap2SMF_WalkMap1(WalkMap m,
      String linkedtileset) {
    SMF_WalkMap1 smf = new SMF_WalkMap1();
    if (linkedtileset.equals("none")) {
      smf.tileset = Tileset2SMF_Tileset1(m.getTileset());
    } else {
      smf.tileset = Tileset2SMF_Tileset1(new Tileset());
    }
    smf.tiles = m.getClearedTiles();
    smf.width = m.getWidth();
    smf.height = m.getHeight();

    return smf;
  }

  /* Converts Map from SMF1 Format */
  public static WalkMap SMF_WalkMap12WalkMap(SMF_WalkMap1 smf) {
    WalkMap m = new WalkMap(Buffer.tilesize);
    m.setTileset(SMF_Tileset12Tileset(smf.tileset));
    m.resize(smf.width, smf.height);
    m.setTiles(smf.tiles, smf.width, smf.height);
    m.checkDims();

    return m;
  }
  
  public static WalkMap loadCachedMap(state.CachedMap cm) {
    WalkMap m = new WalkMap(Lib_Util.SMF_Tileset12Tileset((SMF_Tileset1) FileIO
        .LoadTileset("maps/" + cm.tileset)), cm.width, cm.height, Buffer.tilesize);
    m.setScriptfile(cm.Scriptfile);
    m.setEntityfile(cm.Entityfile);
    m.setTiles(cm.tiles, cm.width, cm.height);    
    return m;
  }
  
  public static state.CachedMap saveCachedMap(WalkMap m,
      String linkedtileset) {
    state.CachedMap cm = new state.CachedMap();
    System.out.println("Linked tile set: "+linkedtileset);
    cm.tileset = linkedtileset;
    cm.width = m.getWidth();
    cm.height = m.getHeight();
    cm.tiles = m.getTiles().clone();
    cm.Scriptfile = m.getScriptfile();
    cm.Entityfile = m.getEntityfile();
    return cm;
  }
}
