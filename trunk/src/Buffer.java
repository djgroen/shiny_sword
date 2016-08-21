import java.util.*;
import java.awt.image.*;
import java.awt.*;

import javax.swing.JFrame;

import event.GameEvent;
import state.Item;
import state.GameState;
import item.Construction;

/*
 Buffer.java
 (c)1999-2008 SSC Development Team
 Function: Buffering tile images to increase performance
 Allowed Dependencies: All

 - Buffer.java effectively "buffers" the tile images. The source of the tile
 images are stored in Tile.java. The images themselves are not stored there
 because it prevents the Tiles from being serializable, making it much harder
 to write them to a file properly.
 - Buffer.java also saves some global variables like the current map and the
 currently selected layer for reference by other classes.
 */

public class Buffer {
  /* Game/SMEE Settings! */
  public static boolean FullDraw = true; // SMEE
  public static boolean AnimateAllEnts = true; // SSC
  public static int TimerDelay = 13; // SSC Timer Delay
  public static int AnimDelay = 20; // SSC Animation Delay
  public static int PixelSkip = 2; // SSC Pixel Skip
  public static boolean MusicOn = false; // Music disabled
  public static double ScaleRatio = 1.0; // Graphics scaling ratio
  public static int Intro = 1; // Whether intro is played or not.
  public static String mapname; // name of the current map
  public static String mapMarker; // marker point where the player starts.
  public static boolean roofs = true; // trigger roof rendering in the game.

  public static int tilesize = 48;
  public static int screenx = 720;
  public static int screeny = 480;

  /* Stockpile */
  public static int wood = 0;
  
  /* Map cache code */
  public static Hashtable<String,WalkMap> map_cache = new Hashtable<String,WalkMap>();
  
  public static boolean InMapCache(String name) {
    if(map_cache.get(name) != null) { return true; }
    return false;
  }
  
  public static WalkMap getFromMapCache(String name) {
    return map_cache.get(name);
  }
  
  public static void setInMapCache(String name, WalkMap m) {
    map_cache.put(name, m);
  }
  
  /* Save Globals to a GameState */
  public static void SaveGlobals(GameState g) {
    g.g.gold = gold;
    g.g.CurrentMap = mapname;
    g.g.wood = wood;
    
    Set<String> keys = map_cache.keySet();
    for(String key: keys){
      g.map_cache.put(key, Lib_Util.saveCachedMap(map_cache.get(key), linkedtileset));
    }
    System.out.println("Size of Map Cache in buffer: "+map_cache.size()+" / in globals: "+g.map_cache.size());
  }

  public static void LoadGlobals(GameState g) {
    System.out.println("Loading mapname " + g.g.CurrentMap);
    gold = g.g.gold;
    mapname = g.g.CurrentMap;
    wood = g.g.wood;
    
    System.out.println("MAP CACHE SIZE (before LoadGlobals): "+Buffer.map_cache.size());
    map_cache = new Hashtable<String,WalkMap>();
    System.out.println("MAP CACHE SIZE: "+Buffer.map_cache.size());
    Set<String> keys = g.map_cache.keySet();
    for(String key: keys){
      map_cache.put(key, Lib_Util.loadCachedMap(g.map_cache.get(key)));
    }
    System.out.println("MAP CACHE SIZE (after LoadGlobals): "+Buffer.map_cache.size());
    //System.out.println("Entry name = "+Buffer.map_cache.keys().nextElement());
    //System.out.println("Entry name (globals) = "+g.map_cache.keys().nextElement());
  }

  /* General Stuff */

  private static WalkMap cur_map; // current map
  public static Properties cur_script; // current script

  public static int ScrW() {
    return (int) (Buffer.screenx * Buffer.ScaleRatio);
  }

  public static int ScrH() {
    return (int) (Buffer.screeny * Buffer.ScaleRatio);
  }

  public static void setCurMap(Object map) {
    cur_map = (WalkMap) map;
  }

  public static WalkMap getCurMap() {
    return cur_map;
  }

  public static boolean visibleRoofs = true;

  /* Game Stuff */

  // scripting
  public static String nextMap;
  public static String lastMapName;
  public static String curMapName;
  public static String currentMusic;
  public static String entityFile;
  public static String mapFile;
  public static String frameFile;
  public static String mapRepeatable;
  public static int map_type;
  public static int StartX, StartY; // Party / Main char starting locations (in
                                    // tiles)

  // movie stuff
  public static int[] movieTicks;
  public static String[] movieFrames;

  // movement range matrix offsets
  public static int[] MMorig;

  public static CameraManager camera = new CameraManager();
  public static int anim_toggle = 0; // TODO: Make private?

  private static int player; /* Currently controlled entity */
  private static Vector<Entity> ents = new Vector<Entity>();

  /* Party Composition */
  public static Vector<Entity> Party = new Vector<Entity>();

  /* Item Composition */
  public static int gold; // have to put it somewhere.

  /* GameEvents */
  public static Vector<GameEvent> events = new Vector<GameEvent>();

  /* Shop Composition */
  public static Vector<Shop> shop = new Vector<Shop>();

  public static Font normaltxt, italictxt, smalltxt, tinytxt, tinyboldtxt, smallfixedtxt;

  // resets the whole entity vector
  public static void clearAllEnts() {
    ents.clear();
  }

  // give item to the party, if there is any space left!
  public static boolean GiveItemToParty(String item_name) {
    for (int i = 0; i < Party.size(); i++) {
      for (int k = 0; k < Buffer.Party.elementAt(i).s.item.length; k++) {
        if (Buffer.Party.elementAt(i).s.item[k] == null) {
          Buffer.Party.elementAt(i).s.item[k] = item.Construction.createItem(item_name);
          return true;
        }
      }
    }
    return false;
  }

  // give item to the party, if there is any space left!
  public static boolean TakeItemFromParty(String item_name) {
    for (int i = 0; i < Party.size(); i++) {
      for (int k = 0; k < Buffer.Party.elementAt(i).s.item.length; k++) {

        if (Buffer.Party.elementAt(i).s.item[k] != null) {
          //System.out.println(Buffer.Party.elementAt(i).s.item[k].wcallname+" "+Buffer.Party.elementAt(i).s.item[k].wname+" "+item_name);
          if (Buffer.Party.elementAt(i).s.item[k].wcallname.equals(item_name)) {
            Buffer.Party.elementAt(i).s.item[k] = null;
            return true;
          }
        }
      }
    }
    return false;
  }

  public static int getNumberOfAvailableItemSlots() {
    int slots = 0;
    for (int i = 0; i < Party.size(); i++) {
      for (int k = 0; k < Buffer.Party.elementAt(i).s.item.length; k++) {
        if (Buffer.Party.elementAt(i).s.item[k] == null) {
          slots++;
        }
      }
    }
    return slots;
  }

  public static int findNumItemsInParty(String name) {
    System.out.println(name);
    int slots = 0;
    for (int i = 0; i < Party.size(); i++) {
      for (int k = 0; k < Buffer.Party.elementAt(i).s.item.length; k++) {
        if (Buffer.Party.elementAt(i).s.item[k] != null) {
          if (Buffer.Party.elementAt(i).s.item[k].wcallname.equals(name)) {
            slots++;
          }
        }
      }
    }
    return slots;
  }

  // Checks whether a given coordinate contrains an entity.
  public static boolean hasEntity(int x, int y) {
    for(int i=0; i< ents.size(); i++) {
      if (ents.get(i).s.x == x && ents.get(i).s.y == y) {
        return true;
      }
    }
    return false;
  }
  
  // resets the entity vector to contain just the party.
  public static void resetToPartyOnly() {
    ents.clear();

    for (int i = 0; i < Party.size(); i++) {
      ents.addElement(Party.elementAt(i));
    }
  }

  /* Find a character in the party file by name */
  public static int findChar(String name) {
    for (int i = 0; i < Party.size(); i++) {
      if (Party.elementAt(i).s.name.equals(name)) {
        return i;
      }
    }
    return (-1);
  }

  /* Find a character in the party file by name */
  public static Entity findEnt(String name) {
    for (int i = 0; i < Party.size(); i++) {
      if (Party.elementAt(i).s.name.equals(name)) {
        return Party.elementAt(i);
      }
    }
    
    for (int i = 0; i < ents.size(); i++) {
      if (ents.elementAt(i).s.name.equals(name)) {
        return ents.elementAt(i);
      }
    }
    
    return null;
  }
  
  /* Find a character in the party file by name */
  public static int findEvent(String name) {
    if (name.equals("none")) {
      return (-1);
    }
    for (int i = 0; i < events.size(); i++) {
      if (events.elementAt(i).name.equals(name)) {
        return i;
      }
    }
    //System.out.println("Unable to find event with name: " + name);
    return (-1);
  }

  // returns amount of sprites currently loaded
  public static int numEnts() {
    return ents.size();
  }

  // checks if entity is alive, kills it otherwise
  public static void checkAlive() {
    int i = 0;
    while (i < ents.size()) {
      if (checkAlive(i)) {
        i++;
      }
    }
  }

  public static boolean checkAlive(int k) {
    // System.out.println("CHECK: "+k+" hp:"+getEnt(k).s.curhp);
    if (getEnt(k).s.curhp < 1) {
      System.out.println(k + " " + getEnt(k).s.name + " is no longer alive.");
      cur_map
          .setValue(getEnt(k).s.x / tilesize, getEnt(k).s.y / tilesize, 5, 0);
      ents.removeElementAt(k);

      // clean entity layer!
      for (int i = 0; i < ents.size(); i++) {
        if (i != player) {
          cur_map.setValue(getEnt(i).s.x / tilesize, getEnt(i).s.y / tilesize,
              5, i + 1);
        }
      }
      return false;
    }
    return true;
  }

  // gets Sprite at given index
  public static Entity getEnt(int index) {
    return (Entity) ents.elementAt(index);
  }

  // gets adjacent Sprites who wish to talk ;)
  public static int DetectTalk() {
    int[] targets = new int[numEnts()];
    //System.out.println("DetectTalk() returns map type:"+map_type);
    Entity e = Player();

    /* In Battle */
    if (map_type == 0) {
      for (int i = 0; i < targets.length; i++) {
        int dist = Math.abs(e.s.x / tilesize - getEnt(i).s.x / tilesize)
            + Math.abs(e.s.y / tilesize - getEnt(i).s.y / tilesize);

        if (dist < 2) {
          if (getEnt(i).s.responsive == true
              && getEnt(i).s.faction != e.s.faction) {
            // System.out.println("DetectTalk() returns:"+i);
            return (i);
          }
        }
      }
    }

    int facing = e.s.f / 2;
    int ex = e.s.x / tilesize;
    int ey = e.s.y / tilesize;
    for (int i = 0; i < targets.length; i++) {
      int dist = Math.abs(e.s.x / tilesize - getEnt(i).s.x / tilesize)
          + Math.abs(e.s.y / tilesize - getEnt(i).s.y / tilesize);

      if (facing == 3 && ex - getEnt(i).s.x / tilesize <= 0) { // up
        dist = 99;
      }
      if (facing == 0 && ey - getEnt(i).s.y / tilesize <= 0) { // right
        dist = 99;
      }
      if (facing == 1 && ex - getEnt(i).s.x / tilesize >= 0) { // down
        dist = 99;
      }
      if (facing == 2 && ey - getEnt(i).s.y / tilesize >= 0) { // left
        dist = 99;
      }

      //System.out.println("DetectTalk() dist returns:"+dist+". ent responsive? "+getEnt(i).s.responsive);
      
      /* Walkabout only */
      if (dist < 2 && map_type == 1) {
        if (getEnt(i).s.responsive == true) {
            //&& getEnt(i).s.faction != e.s.faction) {
          System.out.println("DetectTalk() returns:"+i);
          return (i);
        }
      }
    }
    int zone = 0;
    if (facing == 0) {
      zone = getZone(ex, ey - 1);
    } else if (facing == 1) {
      zone = getZone(ex + 1, ey);
    } else if (facing == 2) {
      zone = getZone(ex, ey + 1);
    } else {
      zone = getZone(ex - 1, ey);
    }
    if (zone > 0) {
      System.out.println("zone." + zone + ".adjacent");
      
      /* Chests and doors are always adjacent activated. */
      if (Buffer.cur_script.getProperty("zone." + zone + ".type").equals(
          "chest")) {
        return (-zone - 10);
      }
      else if (Buffer.cur_script.getProperty("zone." + zone + ".type").equals(
          "door")) {
        return (-zone - 10);
      }
      else if (Buffer.cur_script.getProperty("zone." + zone + ".type").equals(
          "lever")) {
        return (-zone - 10);
      }
      else if (Buffer.cur_script.getOrDefault("zone." + zone + ".adjacent","false").equals(
          "true")) {
        return (-zone - 10);
      }
    }
    return (-1);
  }

  static int getZone(int tx, int ty) {
    return getCurMap().getValue(tx, ty, 4);
  }

  static void stripZone(int ptx, int pty) {
    //System.out.println("X = " + ptx + ", Y = " + pty);
    cur_map.setBlock(ptx, pty, 4, 0);
  }
  
  /* Strips all zones with the same number as the one the player is standing on. 
   * Zones will be restored on map reload. 
   * (automatically used for notify events on the WalkMap)*/
  static void stripZoneNumber() {
    int type = cur_map.getValue(Buffer.Player().s.x/tilesize, Buffer.Player().s.y/tilesize, 4);
    //System.out.println("We're looking for: "+type);
    for(int x=0; x<cur_map.getWidth(); x++) {
      for(int y=0; y<cur_map.getHeight(); y++) {
        if(cur_map.getValue(x, y, 4) == type) {
          //System.out.println("Found at "+x+" "+y);
          cur_map.setBlock(x, y, 4, 0);
        }
      }
    }
  }

  static void stripZone() {
    stripZone(Buffer.Player().s.x / tilesize, Buffer.Player().s.y / tilesize);
  }
  
  static void stripSpot() {
    cur_map.setBlock(Buffer.Player().s.x / tilesize, Buffer.Player().s.y / tilesize, 7, 0);
  }

  public static void filterZones() {
    /*
     * Resolve probability...null event of random 0-100 number is less or equal
     * to probability
     */
    // System.out.println("filterZones()");

    for (int x = 0; x < cur_map.getWidth(); x++) {
      for (int y = 0; y < cur_map.getHeight(); y++) {
        if (cur_map.getValue(x, y, 4) > 0) {
          //System.out.println("trying to filter...");
          double prob = Double.parseDouble(Buffer.cur_script.getProperty(
              "zone." + cur_map.getValue(x, y, 4) + ".probability", "1.0"));
          double roll = Math.random();

          if (prob <= roll) {
            // System.out.println("zone " + cur_map.getValue(x, y, 4)
            // +
            // " filtered out! Prob: "+prob+", roll: "+roll+", x: "+x+", y: "+y);
            stripZone(x, y);
          }
        }
      }
    }

  }

  public static void createSpotLayer() {

    // Add a spot layer to the current map.
    Buffer.cur_map.createSpotLayer();

    for (int x = 0; x < cur_map.getWidth(); x++) {
      for (int y = 0; y < cur_map.getHeight(); y++) {
        if (cur_map.getValue(x, y, 4) > 0) {
          String traptype = Buffer.cur_script.getProperty(
              "zone." + cur_map.getValue(x, y, 4) + ".trapname", "none");
          //System.out.println("Trap = "+traptype+" zone = "+cur_map.getValue(x, y, 4));
          if (!traptype.equals("none")) {

            int trap_id = Traps.getTrapId(traptype);
            int spot_modifier = Traps.Spot(trap_id);
            
            double roll = Math.random();

            double spot = (Buffer.Player().s.spot + spot_modifier) / 100.0;
            if (spot < 0.01) {
              spot = 0.01;
            }
            
            System.out.println("Spot: "+spot+" roll: "+roll);
            
            if (spot >= roll) {
              Buffer.cur_map.setBlock(x, y, 7, 1);
            }
          }
        }
      }
    }

  }

  // Gets adjacent Sprites
  public static int[] getAdjacentEnts(boolean offensive) {
    System.out.println("Player is: "+Player().s.name+", faction: "+Player().s.faction+", offensive = "+offensive);
    return (getAdjacentEnts(Player(), Player().s.range / 3, Player().s.range, offensive));
  }

  // Determine range for spells
  public static int[] getAdjacentEnts(Spell s) {
    if (s.offensive == false) {
      return (getAdjacentEnts(Player(), -1, s.range, false));
      // minrange = -1 so that you can target yourself with non-offensive
      // spells.
    } else {
      return (getAdjacentEnts(Player(), 0, s.range, true));
    }
  }

  /* Basic adjacency function */
  public static int[] getAdjacentEnts(Entity e, int minrange, int maxrange,
      boolean offensive) {
    int[] targets = new int[numEnts()];
    int count = 0;

    for (int i = 0; i < targets.length; i++) {
      int dist = Math.abs(e.s.x / tilesize - getEnt(i).s.x / tilesize)
          + Math.abs(e.s.y / tilesize - getEnt(i).s.y / tilesize);

      if (dist <= maxrange && dist > minrange) {
        if (offensive == true && getEnt(i).s.faction != e.s.faction) {
          System.out.println("GetEnt: "+getEnt(i).s.faction+" "+e.s.faction);
          targets[count] = i;
          count++;
        } else if (offensive == false
            && (getEnt(i).s.faction == 0 || getEnt(i).s.faction == e.s.faction)) {
          System.out.println("GetEnt Friendly: "+getEnt(i).s.faction+" "+e.s.faction);
          targets[count] = i;
          count++;
        }
      }
    }

    System.out.println("getEnt Loop done: "+offensive);
    
    int[] selected = new int[count];
    for (int i = 0; i < count; i++) {
      selected[i] = targets[i];
    }
    return (selected);
  }

  /* Basic adjacency function from different locations */
  public static int[] getAdjacentEnts(int x, int y, int minrange, int maxrange,
      boolean offensive) {
    int[] targets = new int[numEnts()];
    int count = 0;

    for (int i = 0; i < targets.length; i++) {
      int dist = Math.abs(x - getEnt(i).s.x / tilesize)
          + Math.abs(y - getEnt(i).s.y / tilesize);

      if (dist <= maxrange && dist > minrange) {
        if (offensive == true && getEnt(i).s.faction != Player().s.faction) {
          targets[count] = i;
          count++;
        } else if (offensive == false
            && (getEnt(i).s.faction == 0 || getEnt(i).s.faction == Player().s.faction)) {
          targets[count] = i;
          count++;
        }
      }
    }

    int[] selected = new int[count];
    for (int i = 0; i < count; i++) {
      selected[i] = targets[i];
    }

    return (selected);
  }
  
  public static int[] getAdjacentEnts(int x, int y, boolean offensive) {
    return getAdjacentEnts(x, y, Player().s.range / 3, Player().s.range, offensive);
  }

  /*
   * Sequentially follows all players. Temporary?
   */
  public static String nextPlayer() {

    checkAlive();
    cur_map.restoreObs();

    player++;
    if (player > ents.size() - 1) {
      player = 0;
    }
    
    camera.CameraOverride = false;

    cur_map.setValue(Player().s.x / tilesize, Player().s.y / tilesize, 5, 0);

    Buffer.MMorig = cur_map.placeMoveObs(Buffer.Player().s);

    if (Player().s.ai == true) {
      return (AIengine.makeMoveString(Player(), Buffer.tilesize));
    }

    return (" ");
  }

  public static void firstPlayer() {
    player = 0;
  }
  
  public static void startGhost() {
    player = 0;
    //add ghost entity here?
  }

  // get player entity
  public static Entity Player() {
    return (Entity) ents.elementAt(player);
  }

  public static Entity lastEnt() {
    return (Entity) ents.elementAt(ents.size() - 1);
  }
  
  public static boolean InParty(String name) {
    if(name.equals("None")) {
      System.out.println("ERROR: Looking for a charname match in the Party, but one entity here has no .charname attribute!");
    }
    for(int j=0; j<Buffer.Party.size(); j++) {
      //System.out.println(j+": Matching character names: -"+Buffer.Party.get(j).s.name+"-, -"+name+"-");
      if(Buffer.Party.get(j).s.name.equals(name)) {
        return true;
      }
    }
    return false;
  }
  
  // get player index
  public static int playerIndex() {
    return player;
  }

  // sets Sprite at given index. Smee & Beta only!
  public static void setEnt(Entity s, int index) {
    /* TODO: clean up old entity layer value */
    ents.setElementAt(s, index);
    if (index != player) {
      cur_map.setValue(s.s.x / tilesize, s.s.y / tilesize, 5, ents.size());
    }
  }

  // sets all Sprites. Useful for loading entire new Spritesets
  /* TODO: set appopriate entity layer */
  public static void setEnts(Vector<Entity> s) {
    ents = s;
  }

  // adds a single new Sprite. Smee & Beta only!
  public static void addEnt(Entity s) {
    ents.addElement(s);
    if ((ents.size() - 1) != player) {
      cur_map.setValue(s.s.x / tilesize, s.s.y / tilesize, 5, ents.size());
    }

    // System.out.println("Entity #"+(ents.size()-1)+" has value "+cur_map.getValue(s.x/tilesize,s.y/tilesize,5));
    /*
     * WARNING: Watch out for this mapping! Entity 0 is mapped to value 1 on the
     * map entity layer etc!
     */
  }

  // deletes a single Sprite. Smee & Beta only!
  public static void delEnt(int index) {
    ents.removeElementAt(index);
  }

  /*
   * Note: Smee camera stuff is done within SmeePanel, because it's far less
   * complicated than the game camera system
   */

  /* SMEE Stuff */

  /* Graphic for obstructed tile! */
  static private Image obs, zone;

  public static void setObsImage(Image i) {
    obs = i;
  }

  public static void setZoneImage(Image i) {
    zone = i;
  }

  public static Image getObsImage() {
    return obs;
  }

  public static Image getZoneImage() {
    return zone;
  }

  static private Image[] flash = new Image[2];

  public static void setFlashImage(Image i, Image j) {
    flash[0] = i;
    flash[1] = j;
  }

  public static Image getFlashImage() {
    return flash[anim_toggle];
  }

  static private Image[] flash2 = new Image[2];

  public static void setAtkRangeImage(Image i, Image j) {
    flash2[0] = i;
    flash2[1] = j;
  }

  public static Image getAtkRangeImage() {
    return flash2[anim_toggle];
  }

  private static int cur_layer; // selected layer
  private static int[] curTile = new int[12]; // selected tile (12 slots)

  public static void setCurTile(int a, int slot) // 0 is left, 1 is right-mouse
  {
    curTile[slot] = a;
  }

  public static int getCurTile(int slot) {
    return curTile[slot];
  }

  public static void setCurLayer(int value) {
    Buffer.cur_layer = value;
  }

  public static int getCurLayer() {
    return Buffer.cur_layer;
  }

  /*
   * TILE-BUFFERING SECTIONNecessary for both game and Smee!
   */

  private static Vector<BufferedImage> tiles;
  public static String linkedtileset;

  public static void initializeTiles(WalkMap cur_map)
  /*
   * Retrieves and save the BufferedImage objects from the tiles of the current
   * map.
   */
  {

    linkedtileset = Buffer.cur_script.getProperty("general.linkedtileset",
        "none");
    String nm = Buffer.cur_script.getProperty("general.nextmap", "none");
    System.out.println("Linked tileset is: " + linkedtileset
        + ", Next map is: " + nm);
    if (linkedtileset.equals("none")) {

    } else {
      System.out.println("maps/" + linkedtileset);

      Tileset t = Lib_Util.SMF_Tileset12Tileset((SMF_Tileset1) FileIO
          .LoadTileset("maps/" + linkedtileset));
      cur_map.setTileset(t);
    }
    tiles = new Vector<BufferedImage>();

    int length = cur_map.getTileset().getLength();
    for (int i = 0; i < length; i++) {
      tiles.addElement(cur_map.getTileset().getTile(i).getSource(tilesize));
    }

  }

  public static BufferedImage getTile(int index)
  /*
   * Returns a specific tile image
   */
  {
    if (index < tiles.size()) {
      return (BufferedImage) tiles.elementAt(index);
    } else {
      return tiles.elementAt(0);
    }
  }

  public static void addTile() {
    tiles.addElement(new Tile(Buffer.tilesize).getSource(Buffer.tilesize));
  }

  public static Item findItem(String name) {
    return item.Construction.createItem(name);
  }

  public static int findShop(String name, String type) {
    for (int i = 0; i < shop.size(); i++) {
      if (shop.elementAt(i).shopformap.equals(name) == true
          && shop.elementAt(i).shoptype.equals(type) == true) {
        //System.out.println("Shop found: "+i+", name: "+name+", type: "+type);
        return i;
      }
    }
    System.out.println("ERROR: Shop not found. Name: "+name+", type: "+type);
    return (-1);
  }

  public static Shop getShop(int index) {
    return (Shop) shop.elementAt(index);
  }
}
