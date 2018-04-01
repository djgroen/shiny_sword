import event.GameEvent;
import static generators.DialogueBuilder.GenerateDialogueEvent;
import static generators.WordBuilder.Name;
import static graphics.ConvertImage.ChangeHue;
import static graphics.ConvertImage.Lighten;
import static graphics.ConvertImage.toBufferedImage;
import static graphics.LoadImage.getImage;
import io.TileGroup;
import static item.Equip.EquipItem;
import static item.Equip.isItemEquipable;
import java.io.*;
import static java.lang.Double.parseDouble;
import static java.lang.Integer.parseInt;
import static java.lang.Math.random;
import static java.lang.System.getProperty;
import static java.lang.System.out;
import java.util.*;
import static java.util.concurrent.TimeUnit.MINUTES;
import static parsing.StringExtraction.PickOne;
import roles.Personality;
import state.EntityStatsBlock;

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
      i =   tilesize - 1;
    }
    return i;
  }

  public static int inct(int i) {
    i += 1;
    if (i >= tilesize) {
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
    int maxx = getCurMap().getWidth() - 1;
    int maxy = getCurMap().getHeight() - 1;

    for (int i = 1; i < width; i++) {
      for (int x = 1; x < width; x++) {
        for (int y = 1; y < width; y++) {
          if (matrix[x][y] == i) {

            int rx = (e.x / tilesize) - e.move - 1 + x;
            int ry = (e.y / tilesize) - e.move - 1 + y;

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
                    +           getTileMoveCost(rx + xoff[j], ry + yoff[j]);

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
    Tileset imported = new Tileset(filename, tilesize, tilesize,
        false);
    for (int i = 0; i < imported.getLength(); i++) {
      b.addTile();
      b.setTile(b.getLength() - 1, imported.getTile(i));
    }

    return b;
  }

  public static void configInit() {
    Properties config = ReadProperties("config/settings.cfg");

    int fd = parseInt(config.getProperty("FullDraw", "0"));
    if (fd > 0) {
            FullDraw = true;
    } else {
            FullDraw = false;
    }

    int mo = parseInt(config.getProperty("MusicOn", "0"));
    if (mo > 0) {
            MusicOn = true;
    } else {
            MusicOn = false;
    }

    int aae = parseInt(config.getProperty("AnimateAllEnts", "0"));
    if (aae > 0) {
            AnimateAllEnts = true;
    } else {
            AnimateAllEnts = false;
    }

        TimerDelay = parseInt(config.getProperty("TimerDelay", "13"));
        AnimDelay = parseInt(config.getProperty("AnimDelay", "20"));
        PixelSkip = parseInt(config.getProperty("PixelSkip", "2"));
        ScaleRatio = parseDouble(config.getProperty("ScaleRatio",
        "2.0"));
        Intro = parseInt(config.getProperty("Intro", "1"));
  }

  public static String GetNextMapName(String map) {
    Properties scrfile = ReadProperties("maps/" + map + ".scriptfile");
    return scrfile.getProperty("general.nextmap");
  }

  public static boolean SpawnTileGroup(int count, int xsize, int ysize, String name) {
    for (int i = 0; i < count; i++) {
      int x = (int) (random() * ((double) xsize));
      int y = (int) (random() * ((double) ysize));
      if (  getCurMap().getValue(x, y, 1) < 1
          && getCurMap().getValue(x, y, 5) < 1 && !hasEntity(x,y)) {
        //System.out.println(name+" PLACED " + x + " " + y);
                DrawTileGroup(getCurMap(), x, y, new TileGroup(name).tiles());
      } else {
        i--;
      }
    }
    return true;
  }
  
  public static boolean SpawnTile(int count, int xsize, int ysize, int layer, int value, boolean obs) {
    for (int i = 0; i < count; i++) {
      int x = (int) (random() * ((double) xsize));
      int y = (int) (random() * ((double) ysize));
      if (  getCurMap().getValue(x, y, 1) < 1
          && getCurMap().getValue(x, y, 5) < 1 && !hasEntity(x,y)) {
        //System.out.println(name+" PLACED " + x + " " + y);
                getCurMap().setValue(x, y, layer, value);
       if(obs) {
                    getCurMap().setValue(x, y, 5, value);
       }
      } else {
        i--;
      }
    }
    return true;
  }
  
  public static void SpawnZoneLine(String direction, int value, int zone_num) {
    if(direction.toLowerCase().equals("x")) {
      for(int i = 0; i < getCurMap().width; i++) {
                getCurMap().setValue(value, i, 4, zone_num);
      }
    }
    if(direction.toLowerCase().equals("y")) {
      for(int i = 0; i < getCurMap().height; i++) {
                getCurMap().setValue(i, value, 4, zone_num);
      }
    }
  }

  /*
   * Loads a map along with all sprites and tiles: Game only! returns 0 if
   * battle map, 1 if walkabout map
   */
  public static int loadMap(String name) {
    // initPartyFile(); //temp!
        out.println("Loading: maps/" + name + ".scriptfile");
    int type = initScriptFile("maps/" + name + ".scriptfile");
        map_type = type;
    // Added by elvenfyre to enable placement of entityfile name in scriptfile

    if (map_type != 2) {
      if (  entityFile == null) {
                entityFile = name;
      }
      if (  mapFile == null) {
                mapFile = name;
      }
      // end elvenfyres addition
      boolean generated = false;
      if (  cur_script.getProperty("general.generated", "false").equals(
          "true")) {
        generated = true;
      }

            out.println("generated: "+generated+", in cache: "+InMapCache(mapFile)+", "+map_cache.size());
      
      int xsize = 0;
      int ysize = 0;
      if (!generated) {
        try {
          // Deserialize from a file
          File file = new File("maps/" + mapFile + ".smf"); // starting
                    // Deserialize the object
                    try ( // map
                    // is
                    // start.smf!
                            ObjectInputStream in = new ObjectInputStream(
                                    new FileInputStream(file))) {
                        // Deserialize the object
                        out.println("LOAD1");
                        WalkMap o = SMF_WalkMap12WalkMap((SMF_WalkMap1) in
                                .readObject());
                        out.println("LOAD2");
                        initializeTiles(o);
                        setCurMap(o);
                    }
        } catch (ClassNotFoundException e) {
                    out.println(e);
                    out.println("maps/" + mapFile
              + ".smf seems to be corrupted or in an unrecognized format!");
        } catch (IOException e) {
                    out.println(e);
                    out
              .println("maps/" + mapFile + ".smf refuses to load!");
        }
      }
      // else: we generate a map.
      else if (InMapCache(mapFile)) {
                initializeTiles(getFromMapCache(mapFile));
                setCurMap(getFromMapCache(mapFile));
        generated = false;
      }
      else {
                out.println("Map Cache size = "+map_cache.size());
        String linkedtileset = cur_script.getProperty("gen.tileset",
            "kalavia.tiles");
        xsize = parseInt(cur_script.getProperty("gen.xsize",
            "30"));
        ysize = parseInt(cur_script.getProperty("gen.ysize",
            "30"));

        Tileset t = SMF_Tileset12Tileset((SMF_Tileset1) LoadTileset("maps/" + linkedtileset));
        WalkMap o = new WalkMap(t, xsize, ysize, 48);
                setCurMap(o);
                out.println("MAP CACHE SIZE: "+map_cache.size());
                setInMapCache(mapFile, o);
                out.println("MAP CACHE SIZE: "+map_cache.size());
      }

      // must be done after both entity file has been read as well as map
      // tileset painted on
            out.println("ENTITYFILE LOADED. Party Leader = "
          + Party.get(0).s.name + " entitycount = " + numEnts());
      initEntityFile("maps/" + entityFile + ".entityfile", type);
      placeParty();

      // Trigger if map contents needs to be generated.
      if (generated) {
        int trees = parseInt(cur_script.getProperty("gen.trees",
            "0"));
        SpawnTileGroup(trees, xsize, ysize, "smalltree.txt");
        
        int stones = parseInt(cur_script.getProperty("gen.stones",
            "0"));
        SpawnTile(stones, xsize, ysize, 1, 440, true);
        
        int zone_num = 0;
        while(true) {
          zone_num++;
          String zone_type = cur_script.getProperty("zone."+zone_num+".type",
              "None");
          if(zone_type.equals("None")) {
            break;
          }
          String zone_loc = cur_script.getProperty("gen.zone."+zone_num,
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

            initMap(getCurMap());
    } else {
      // movie
      if (  frameFile == null) {
                frameFile = name;
      }
      initFrameFile("maps/" + frameFile + ".framefile", type);
    }
    return type;
  }

  /*
   * places the party members on reloads and initial load. called directly on
   * initial party file load, but through placeParty on subsequent map loads.
   */
  private static void place(int i) {
        Party.elementAt(i).s.x = tilesize * (StartX + i / 2);
        Party.elementAt(i).s.y = tilesize * (StartY + i % 2);
  }

  /*
   * On map reloads you don't want to reload all the stats as it resets level
   * advancements etc. instead, we keep all the stats and just adjust the x/y
   * values of the party members. This is where placeParty kicks in :)
   */
  public static void placeParty() {
    for (int i = 0; i < Party.size(); i++) {
      // Buffer.checkAlive(i);
      place(i);
    }
  }

  /* initItemFile is called by Shiny_Sword.class at the beginning of the game. */
  public static void initOrganisationFile() {
    Properties itemfile = ReadProperties(getProperty("user.dir") + "/gamefiles/organisationfile");

    boolean stop = false;
    int i = 0;
    while (!stop) {
      String orgname = itemfile.getProperty(i + ".name", "none");

      if (orgname.equals("none")) {
        stop = true;
      } else {

                addOrg(orgname);
        i++;

      }
    }
        out.println("Organisations loaded.");
  }

  /* initShopFile is called by Shiny_Sword.class at the beginning of the game. */
  public static void initShopFile() {
    Properties shopfile = ReadProperties(getProperty("user.dir") + "/gamefiles/shopfile");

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

                shop.addElement(h);

        i++;

      }
    }
  }

  public static void addPartyMember(int i, Properties entfile) {

    String source = entfile.getProperty(i + ".source", "none");

    String charname = entfile.getProperty(i + ".name");
    String charclass = entfile.getProperty(i + ".classname", "");
    String chartype = PickOne(entfile.getProperty(i
        + ".styles"));
    String element = PickOne(entfile.getProperty(i
        + ".elements"));
    int type = parseInt(entfile.getProperty(i + ".type", "0"));

    float hue = (float) parseDouble(entfile.getProperty(i + ".hue",
        "0.0"));
    float darken = (float) parseDouble(entfile.getProperty(
        i + ".darken", "0.0"));
    Sprite a = new Sprite(source);
    for (int j = 0; j < a.frames.size(); j++) {
      a.frames.setElementAt(Lighten(-darken,
              ChangeHue(hue,
                  toBufferedImage(a.frames.get(j)))), j);
    }
    Entity e = new Entity(a, 0, 0);

    EntityStatsBlock es = e.s;
    // place will set the right locations later on...

    int j = 0;

    while (j >= 0) {
      String temp = entfile.getProperty(i + ".atkimage[" + j + "]");
      if (temp != null) {
        e.addAtkImage(temp);
        e.img_attack[j] = ChangeHue(hue,
                toBufferedImage(e.img_attack[j]));
      } else {
        j = -2;
      }
      j++;
    }
    String prefix = "portraits/";
    e.portrait = getImage(prefix
        + entfile.getProperty(i + ".portrait"));

    es.strength = parseInt(entfile.getProperty(i + ".strength", "0"));
    es.precision = parseInt(entfile.getProperty(i + ".precision", "0"));
    es.reflexes = parseInt(entfile.getProperty(i + ".reflexes", "0"));
    es.endurance = parseInt(entfile.getProperty(i + ".endurance", "0"));
    es.speed = parseInt(entfile.getProperty(i + ".speed", "0"));
    es.willpower = parseInt(entfile.getProperty(i + ".willpower", "0"));
    es.presence = parseInt(entfile.getProperty(i + ".presence", "0"));

    int ai = parseInt(entfile.getProperty(i + ".ai", "0"));
        out.println("Char = "+i+", AI = "+ai);
    if (ai > 0) {
      es.ai = true;
      es.ai_style = entfile.getProperty(i + ".ai_style", "normal");
    } else {
      es.ai = false;
    } 

    if (type == 0) {
      int level = parseInt(entfile.getProperty(i + ".level"));
      // System.out.println("LEVEL READ is: "+level+" "+charclass+" "+charname);
            Party.add(genCharStats(e, charname, chartype, element, level));

      // new stuff
      for (int k = 0; k < Party.lastElement().s.item.length; k++) {
        String iname = entfile.getProperty(i + ".item" + k, "empty");
        if (iname.equals("empty")) {
                    Party.lastElement().s.item[k] = null;
        } else {
                    Party.lastElement().s.item[k] = findItem(iname);
        }
      }

      // need to change this so it gets it from the class, I'd say.
            Party.lastElement().s.weptype = entfile.getProperty(
          i + ".weptype", "none");
      // end new stuff

      /* Equip suitable item(s). */
      for (int k = 0; k < Party.lastElement().s.item.length; k++) {
        if (    Party.lastElement().s.item[k] != null) {
          if (      isItemEquipable(Party.lastElement().s,
                    Party.lastElement().s.item[k])) {
                        EquipItem(Party.lastElement().s,
                        Party.lastElement().s.item[k], k);
            break;
          }
        }
      }

    }
    if (type == 1) {

            addEnt(genMonster(e, charclass, 0));
    }

    /* Adjustments that affect both characters and monsters */
    String resp = entfile.getProperty(i + ".responsive");
    if (resp != null) {

      String rtext = entfile.getProperty(i + ".text");
      if (resp.equals("true") && rtext != null) {
                Party.lastElement().s.responsive = true;
                Party.lastElement().s.resptext = rtext;
                Party.lastElement().s.battleevent = entfile.getProperty(i
            + ".textevent", "none");
        // System.out.println(i+" has text: "+rtext);
      }

    }
  }

  public static void addPartyMember(String name) {

    Properties entfile = ReadProperties(getProperty("user.dir")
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
        out.println("Party member " + name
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

    Properties entfile = ReadProperties(getProperty("user.dir")
        + "/gamefiles/partyfile");

        gold = parseInt(entfile.getProperty("goldstart"));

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
            clearAllEnts();
    } else if (map_type == 0) {
            resetToPartyOnly();
    } else {
            clearAllEnts();
            addEnt(Party.elementAt(0));
    }

    Properties entfile = ReadProperties(name);
    Properties itemfile = ReadProperties(getProperty("user.dir") + "/gamefiles/itemfile");

    boolean stop = false;
    int i = 1;
    while (!stop) {

      /* Filters to check whether the entity exists here. */
      double probability = parseDouble(entfile.getProperty(i
          + ".probability", "1.0"));
      if (  random() > probability) {
        i++;
        continue;
      }

      String condition = entfile.getProperty(i + ".condition", "NotLeader");
      boolean triggered = false;
      if (condition.toLowerCase().contains("inparty")) {
        String charname = entfile.getProperty(i + ".name", "none");
        if (!   InParty(charname)) {
          i++;
          continue;
        }
        triggered=true;
      } if (condition.toLowerCase().contains("notinparty")) {
        String charname = entfile.getProperty(i + ".name", "none");
        if (    InParty(charname)) {
          i++;
          continue;
        }
        triggered=true;
      } if (condition.toLowerCase().contains("notleader")) {
        String charname = entfile.getProperty(i + ".name", "none");
        if (    Party.size() > 0) {
          if (      Party.get(0).s.name.equals(charname)) {
                        out.println(charname
                + " is recognized, and should not be on the map.");
            i++;
            continue;
          }
        }
        triggered=true;
      } if (!condition.equals("always") && !triggered) {
        if (condition.startsWith("{")) {
          if (!     SysParse(condition)) {
            i++;
            continue;
          }
        } else {
          if (!     compare(condition)) {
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
          tx =      parseInt(xys[0]);
          ty =      parseInt(xys[1]);
        }
        else { 
          tx =      parseInt(entfile.getProperty(i + ".tx"));
          ty =      parseInt(entfile.getProperty(i + ".ty"));
        }
        int type = parseInt(entfile.getProperty(i + ".type", "1"));

        float hue = (float) parseDouble(entfile.getProperty(i + ".hue",
            "0.0"));
        float darken = (float) parseDouble(entfile.getProperty(
            i + ".darken", "0.0"));
        
        Sprite a = new Sprite(source);
        for (int j = 0; j < a.frames.size(); j++) {
          a.frames.setElementAt(Lighten(-darken,
                    ChangeHue(hue,
                      toBufferedImage(a.frames.get(j)))), j);
        }
        
        Entity e = new Entity(a, tx, ty);
        EntityStatsBlock es = e.s;

        e.s.name = entfile.getProperty(i + ".name", "none");
        if (e.s.name.equals("none")) {
          e.s.name = Name();
        }
        e.s.classname = entfile.getProperty(i + ".charclass", "NPC");

        // roleplay stats.
        e.s.occupation = entfile.getProperty(i + ".occupation", "undefined");

        es.strength = parseInt(entfile
            .getProperty(i + ".strength", "0"));
        es.precision = parseInt(entfile.getProperty(i + ".precision",
            "0"));
        es.reflexes = parseInt(entfile
            .getProperty(i + ".reflexes", "0"));
        es.endurance = parseInt(entfile.getProperty(i + ".endurance",
            "0"));
        es.speed = parseInt(entfile.getProperty(i + ".speed", "0"));
        es.willpower = parseInt(entfile.getProperty(i + ".willpower",
            "0"));

        es.f =  parseInt(entfile.getProperty(i + ".f", "4"));

        int ai = parseInt(entfile.getProperty(i + ".ai", "0"));
        if (ai > 0) {
          es.ai = true;
        } else {
          es.ai = false;
        }

        if (type == 0) {
          int level = parseInt(entfile.getProperty(i + ".level"));
                    addEnt(genCharStats(e, e.s.name, e.s.style, e.s.element,
              level));
          String weapon = entfile.getProperty(i + ".weapon", "none");
                    lastEnt().s.damran = 3;
                    lastEnt().s.range = 1;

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

                    addEnt(genMonster(e, e.s.classname, map_type));
        }

        String tmp_ai_style = entfile.getProperty(i + ".ai_style", "-1");
        if (!tmp_ai_style.equals("-1")) {
          e.s.ai_style = tmp_ai_style;
        }

        String prefix = "portraits/";
                out.println("trying to load " + prefix
            + entfile.getProperty(i + ".portrait", ""));
        e.portrait = getImage(prefix
            + entfile.getProperty(i + ".portrait", ""));

        /* Adjustments that affect both characters and monsters */
        String resp = (String) entfile.getOrDefault(i + ".responsive",
            "personality");

        if (resp != null) {

          if (resp.equals("true")) {
            String rtext = entfile.getProperty(i + ".text");
            if (rtext != null) {
                            lastEnt().s.responsive = true;
              if (rtext.equals("shop")) {
                                lastEnt().s.resptext = rtext + ","
                    + entfile.getProperty(i + ".shoptype", "weapons");
              } else {
                                lastEnt().s.resptext = rtext;
              }
                            lastEnt().s.battleevent = entfile.getProperty(i
                  + ".textevent", "none");
              // System.out.println(i+" has text: "+rtext);
            }
          }
          if (resp.equals("smart")) {
            String revent = entfile.getProperty(i + ".event");
            String reventfile = entfile.getProperty(i + ".eventfile", "none");
            if (revent != null) {
              if (!reventfile.equals("none")) {
                                out.println("Loading in eventfile: " + reventfile);
                initGameEventFile(getProperty("user.dir") + "/events/"
                    + reventfile);
              } else {
                                out
                    .println("Possible Error: no \"eventfile\" field found for smart event "
                        + i
                        + ". Note: this not required for events that reside in the eventfile.");
              }
                            lastEnt().s.responsive = true;
                            lastEnt().s.resptext = "trigger:event";
                            out.println(revent);
                            lastEnt().loadEvent(revent);
            } else {
                            out
                  .println("Error in entityfile: responsive set to 'smart', but we did not find any .event property.");
            }
          }
          if (resp.equals("personality")) {
            String personalityfile = entfile.getProperty(
                i + ".personalityfile", "none");
            // TODO: parse personality file here.
                        out.println("RESP = PERSONALITY for "
                +       lastEnt().s.name);

            if (e.p == null) {
                            lastEnt().s.responsive = true;
              int numpieces = name.split("[./]").length;
                            lastEnt().p = new Personality(lastEnt().s,
                  name.split("[./]")[numpieces - 2]);
                            lastEnt().interactevent = GenerateDialogueEvent(lastEnt().p);
                            out.println("Interactevent generated for "
                  +         lastEnt().s.name);
              if (          lastEnt().p == null) {
                                out.println("But personality is 0? ");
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
    Properties framefile = ReadProperties(name);

    boolean stop = false;
    int i = 1;
    int totalFrames = parseInt(framefile.getProperty("totalframes"));
        movieTicks = new int[totalFrames];
        movieFrames = new String[totalFrames];

    while (!stop) {

      String source = framefile.getProperty(i + ".source", "none");
      if (source.equals("none")) {
        stop = true;
      } else {
        String frameName = framefile.getProperty(i + ".framename");
        String frameSource = framefile.getProperty(i + ".source");
        int frameTicks = parseInt(framefile.getProperty(i
            + ".frameticks"));
                movieTicks[i - 1] = frameTicks;
                movieFrames[i - 1] = frameSource;
                out.println("Here: " + movieFrames[i - 1]);
      }
      i++;
    }
  }

  /* Initialize a script file */
  public static int initScriptFile(String name) {
        out.println("initScriptFile: " + name);
    Properties scrfile = ReadProperties(name);

        nextMap = scrfile.getProperty("general.nextmap");
        currentMusic = scrfile.getProperty("general.music");
        StartX = parseInt(scrfile.getProperty("general.startx", "1"));
        StartY = parseInt(scrfile.getProperty("general.starty", "1"));
        mapFile = scrfile.getProperty("general.mapfile");
        entityFile = scrfile.getProperty("general.entityfile");
        mapRepeatable = scrfile.getProperty("general.repeating", "no");
        cur_script = scrfile;

    if (mapMarker != null) {
            StartX = parseInt(scrfile.getProperty("mark."
          + mapMarker + ".x", "1"));
            StartY = parseInt(scrfile.getProperty("mark."
          + mapMarker + ".y", "1"));
            mapMarker = null;
    }

        out
        .println("startX: " + StartX + " startY: " + StartY);

    if (scrfile.getProperty("general.maptype") == null) {
            out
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
    initGameEventFile(getProperty("user.dir") + "/gamefiles/eventfile");
  }

  public static void initGameEventFile(String name) {
    Properties itemfile = ReadProperties(name);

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
                        for (String i1 : is) {
                            e.event_text.add(i1.trim());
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
        if (    findEvent(e.name) == null) {
                    events.put(e.name, e);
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
            out
          .println("Error reading properties file! Attempted to read property: "
              + name);
      try {
                MINUTES.sleep(1);
      } catch (InterruptedException e1) {
                out.println("Sleep interrupted");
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
            out.println("Error writing properties file!");
    }
  }
 
  public static WalkMap loadCachedMap(state.CachedMap cm) {
    WalkMap m = new WalkMap(SMF_Tileset12Tileset((SMF_Tileset1) LoadTileset("maps/" + cm.tileset)), cm.width, cm.height, tilesize);
    m.setScriptfile(cm.Scriptfile);
    m.setEntityfile(cm.Entityfile);
    m.setTiles(cm.tiles, cm.width, cm.height);    
    return m;
  }
  
  public static state.CachedMap saveCachedMap(WalkMap m,
      String linkedtileset) {
    state.CachedMap cm = new state.CachedMap();
        out.println("Linked tile set: "+linkedtileset);
    cm.tileset = linkedtileset;
    cm.width = m.getWidth();
    cm.height = m.getHeight();
    cm.tiles = m.getTiles().clone();
    cm.Scriptfile = m.getScriptfile();
    cm.Entityfile = m.getEntityfile();
    return cm;
  }
}
