import java.awt.*;
import java.io.*;
import static java.lang.System.out;
import state.EntityStatsBlock;
import static terrain.LandTypes.TypeActiveOnSecondLayer;

/*
 WalkMap.java 
 (c)1999-2003 SSC Development Team
 Function: Managing the area data structure
 Allowed Dependencies: Tileset.java, Tile.java	
 */

public class WalkMap implements Serializable {
  private static int[][] oldobs;
  public static int[][] move_matrix;
  private int tilesize;
  private int num_layers = 8; // 6 for SMF1, 7 for SMF2, 8 for SMF3
  
  // Tileset data structure containing the actual tile data
  private Tileset tileset;

  public Tileset getTileset() {
    return this.tileset;
  }

  public void setTileset(Tileset t) {
    this.tileset = t;
  }

  // The grid which holds the tile values for every map square.
  private int[][][] tiles;

  public int[][][] getTiles() {
    return tiles;
  }
  
  public int[][][] getClearedTiles() {
    int [][][] exported_tiles = tiles.clone();
    int width = this.tiles.length;
    int height = this.tiles[0].length;
    for(int i=0; i<width; i++) {
      for(int j=0; j<height; j++) {
         exported_tiles[i][j][5]=0;
      }
    }
           
    return exported_tiles;
  }

  public int TileValCheck(int i, int x, int y, int layer) {
    return i;
    /*int len=this.tileset.getLength();
    if(i<0 || i>=len) {
            out.println("Error: corrupted tile value " +i+ " on coords: " +x+ "/" +y+ ", layer "+layer+" reset to 0. Tileset has length "+len+".");
      return 0;
    }
    return i;*/
  }


  public void createLayer() {
    int x = this.tiles.length;
    int y = this.tiles[0].length;
    int z = this.tiles[0][0].length;
    
    int[][][] old_tiles = this.tiles.clone();
    
    this.tiles = new int[width][height][z+1];
    for(int i=0; i<x; i++) {
      for(int j=0; j<y; j++) {
        for(int k=0; k<z; k++) {
          this.tiles[i][j][k] = old_tiles[i][j][k];
        }
      }
    }
  }
  
  
  public void setObsInZone(int zone_num, int obs_value) {
    for (int i = 0; i < width; i++) {
      for (int j = 0; j < height; j++) {
        if(this.tiles[i][j][4] == zone_num) {
          if(obs_value == -1) {
            this.tiles[i][j][3] = 1 - this.tiles[i][j][3];
          } else {
            this.tiles[i][j][3] = obs_value;
          }
        }
      }
    }
  }
  
  public void setTileInZone(int zone_num, int layer, int tile_num) {
    //System.out.println(zone_num+" "+layer+" "+tile_num);
    for (int i = 0; i < width; i++) {
      for (int j = 0; j < height; j++) {
        if(tiles[i][j][4] == zone_num) {
          if(tile_num < 0) {
            if(tiles[i][j][layer] == -tile_num) {
              //System.out.println(i+" "+j+" "+layer+" 0");
              tiles[i][j][layer] = 0;
            }
            else if(tiles[i][j][layer] == 0) {
              //System.out.println(i+" "+j+" "+layer+" "+-tile_num);
              tiles[i][j][layer] = -tile_num;
            }
          } else {
            tiles[i][j][layer] = tile_num;
          }
        }
      }
    }
  }
  
  /* Usefd only in SMF1 to SMF2 walkmap conversions. */
  public void setTiles(int[][][] t, int width, int height) {
    this.tiles = new int[width][height][this.num_layers];
    
    int numlayers_smf = t[0][0].length;
    if (numlayers_smf < this.num_layers) {
      for (int i = 0; i < width; i++) {
        for (int j = 0; j < height; j++) {
          this.tiles[i][j][0] = TileValCheck(t[i][j][0],i,j,0);
          this.tiles[i][j][1] = TileValCheck(t[i][j][1],i,j,1);
          this.tiles[i][j][2] = TileValCheck(t[i][j][2],i,j,2);
          this.tiles[i][j][3] = t[i][j][3];
          this.tiles[i][j][3] = t[i][j][4];
          this.tiles[i][j][3] = t[i][j][5];
          if(numlayers_smf>6) {
            this.tiles[i][j][6] = TileValCheck(t[i][j][6],i,j,6);
            if(numlayers_smf>7) {
              this.tiles[i][j][7] = TileValCheck(t[i][j][7],i,j,7);
            }
          }
        }
      }
    } else {
      this.tiles = t;
    }
  }

  // Map width/height in tiles.
  int width;
  int height;

  public int getHeight() {
    return height;
  }

  public int getWidth() {
    return width;
  }

  // References to the corresponding Script and EntityFile
  private String Scriptfile, Entityfile;

  public String getScriptfile() {
    return this.Scriptfile;
  }

  public String getEntityfile() {
    return this.Entityfile;
  }

  public void setScriptfile(String scr) {
    this.Scriptfile = scr;
  }

  public void setEntityfile(String ent) {
    this.Entityfile = ent;
  }

  public WalkMap(int tilesize) {
    this.tilesize = tilesize;
  }

  public WalkMap(Tileset tileset, int width, int height, int tilesize) { // Constructor
    this.tilesize = tilesize;
    this.tiles = new int[width][height][this.num_layers];
        oldobs = new int[width][height];
    this.tileset = tileset;
    this.width = width; // width in tiles
    this.height = height; // height in tiles

    for (int i = 0; i < width; i++) {
      for (int j = 0; j < height; j++) {
        tiles[i][j][0] = 1; // First layer
        tiles[i][j][1] = 0; // Second Layer
        tiles[i][j][2] = 0; // Third Layer
        tiles[i][j][3] = 0; // Obstruction Layer (Land Effect is a tile-specific property)
        tiles[i][j][4] = 0; // Event Layer
        tiles[i][j][5] = 0; // Entity Layer

        /* SMF "2" extensions */
        tiles[i][j][6] = 0; // Fourth Layer
        
        /* SMF "3" extensions */
        tiles[i][j][7] = 0; // Height Map Layer
      }
    }
  }

  /* Placement of movement obstacles */
  public int[] placeMoveObs(EntityStatsBlock e) {
    move_matrix = Lib_Util.calcMoveArea(e);
    // mappings of relative matrix values to absolute tile coords
    int rsx = (e.x / this.tilesize) - e.move - 1;
    int rsy = (e.y / this.tilesize) - e.move - 1;

    int mm_len = (e.move * 2) + 2;

    // Backup old obstructions
    // TODO: Tweak!
        out.println(width+ " "+ height);
    oldobs = new int[width][height];
    for (int x = 0; x < this.width; x++) {
      for (int y = 0; y < this.height; y++) {
        oldobs[x][y] = tiles[x][y][3]; 
      }
    }

    // Debug stuff
    // System.out.println(this.width+" "+this.height+" "+oldobs.length+" "+tiles.length);

    for (int x = 1; x < mm_len; x++) {
      // Border obs
      if (rsx + x >= 0 && rsy >= 0 && rsx + x < this.width && rsy < this.height) {
        tiles[rsx + x][rsy][3] = 1;
      }
      if (rsx >= 0 && rsy + x >= 0 && rsx < this.width && rsy + x < this.height) {
        tiles[rsx][rsy + x][3] = 1;
      }
      if (rsx + x >= 0 && rsy + mm_len >= 0 && rsx + x < this.width
          && rsy + mm_len < this.height) {
        tiles[rsx + x][rsy + mm_len][3] = 1;
      }
      if (rsx + mm_len >= 0 && rsy + x >= 0 && rsx + mm_len < this.width
          && rsy + x < this.height) {
        tiles[rsx + mm_len][rsy + x][3] = 1;
      }

      for (int y = 1; y < mm_len; y++) {
        if (move_matrix[x][y] == -1 && rsx + x >= 0 && rsy + y >= 0
            && rsx + x < this.width && rsy + y < this.height) {

          tiles[rsx + x][rsy + y][3] = 1;
        }
      }
    }
    int[] mmorig = {rsx,rsy};
    
    return mmorig;
  }

  public void restoreObs() {
    for (int x = 0; x < this.width; x++) {
      for (int y = 0; y < this.height; y++) {
        tiles[x][y][3] = oldobs[x][y];
      }
    }
  }

  /* Getters! */
  public Image getBlock(int x, int y, int layer) { // returns value of target
                                                   // Block on base layer.
    return tileset.getTileContents(tiles[x][y][layer]);
  }
  
  public int getTileColor(int x, int y, int layer) {
    int rgbs[] = tileset.getTile(tiles[x][y][layer]).getRgbs();
    int a=0;
    int r=0;
    int g=0;
    int b=0;
    int tile_area = this.tilesize*this.tilesize;
    for(int i=0; i<tile_area; i++) {
      a += (rgbs[i] >> 24) & 0xFF;
      r += (rgbs[i] >> 16) & 0xFF;
      g += (rgbs[i] >> 8) & 0xFF;
      b += rgbs[i] & 0xFF;
    }
    a /= tile_area;
    r /= tile_area;
    g /= tile_area;
    b /= tile_area;
    
    int rgb_return = ((a&0x0ff)<<24)|((r&0x0ff)<<16)|((g&0x0ff)<<8)|(b&0x0ff);
    //int[] rgb_return = {r/tile_area, g/tile_area, b/tile_area};
    return rgb_return;
  }
  
  public int[] getTileColors(int x, int y, int layer) {
    int rgbs[] = tileset.getTile(tiles[x][y][layer]).getRgbs();
    int a=0;
    int r=0;
    int g=0;
    int b=0;
    int tile_area = this.tilesize*this.tilesize;
    for(int i=0; i<tile_area; i++) {
      a += (rgbs[i] >> 24) & 0xFF;
      r += (rgbs[i] >> 16) & 0xFF;
      g += (rgbs[i] >> 8) & 0xFF;
      b += rgbs[i] & 0xFF;
    }
    a /= tile_area;
    r /= tile_area;
    g /= tile_area;
    b /= tile_area;
    
    int rgb1 = ((a&0x0ff)<<24)|((r&0x0ff)<<16)|((g&0x0ff)<<8)|(b&0x0ff);
    
    r /= 2;
    g /= 2;
    b /= 2;
    
    int rgb2 = ((a&0x0ff)<<24)|((r&0x0ff)<<16)|((g&0x0ff)<<8)|(b&0x0ff);
    int[] rgb_return = {rgb1, rgb2};
    return rgb_return;
  }
  
  public int getWallColor(int x, int y) {
    restoreObs(); //TODO: Move to sensible spot!
    y--;
    while(tiles[x][y][3] != 1 && tileset.getTile(tiles[x][y][0]).landEffect != Stats.getLE("Solid") && y>0) {
      y--;
            out.println("y = "+y+", tile: "+tiles[x][y][0]+", obs:"+tiles[x][y][3]);
    }
        out.println("y = "+y);
    return getTileColor(x,y,0);
  }

  public int getValue(int x, int y, int layer) {

    

    if (x >= 0 && y >= 0 && x < width && y < height) {
      //if(tiles[x][y][layer] >= this.tileset.getLength()) {
      //  System.out.println("XYL: "+x+" "+y+" "+layer+" "+tiles[x][y][layer]);
      //}
      return tiles[x][y][layer];
    }
    else {
      //System.out.println("ERROR: invalid tile value (-1) at "+x+" "+y+", layer: "+layer);
      return -1; // error output
    }
  }

  public int getLE(int x, int y) {
    if (x < width && y < height) {
      int le = tileset.getTile(tiles[x][y][0]).landEffect;
      int le2 = tileset.getTile(tiles[x][y][1]).landEffect;
      if(   TypeActiveOnSecondLayer(le2)) {
        return le2;
      }
      return le;
    } else {
            out
          .println("Error: the coordinates given to WalkMap.getLE are outside the map boundaries.");
      return (0);
    }
  }
  
  public void checkDims() {
    int i=0;
    try {
      for (i = 0; i < this.width; i++) {
        int a = tiles[i][0][0];
      }
    } catch(ArrayIndexOutOfBoundsException e) {
            out.println("Error: map inconsistency. Width is not "+this.width+ " but "+i+" instead.");
      this.width = i;
    }
    try {
      for (i = 0; i < this.height; i++) {
        int a = tiles[0][i][0];
      }
    } catch(ArrayIndexOutOfBoundsException e) {
            out.println("Error: map inconsistency. Height is not "+this.height+ " but "+i+" instead.");
      this.height = i;
    }
  }

  public void setBlock(int x, int y, int layer, int value) { // sets value of
                                                             // target block.
    if (x >= 0 && y >= 0 && x < width && y < height) {
      tiles[x][y][layer] = value;
    }
  }

  public void setValue(int x, int y, int layer, int value) { // purely for my
                                                             // convenience ;).
    setBlock(x, y, layer, value);
  }

  public void updateMap() {
    // Updates the map animation
    for (int i = 0; i < width; i++) {
      for (int j = 0; j < height; j++) {
        int next0 = tileset.getTile(this.getValue(i, j, 0)).getNextTile();
        int next1 = tileset.getTile(this.getValue(i, j, 1)).getNextTile();
        int next2 = tileset.getTile(this.getValue(i, j, 2)).getNextTile();
        int next3 = tileset.getTile(this.getValue(i, j, 6)).getNextTile();
        if (next0 > 0) {
          tiles[i][j][0] = next0;
        }
        if (next1 > 0) {
          tiles[i][j][1] = next1;
        }
        if (next2 > 0) {
          tiles[i][j][2] = next2;
        }
        if (next3 > 0) {
          tiles[i][j][6] = next3;
        }
      }
    }
  }

  public void resize(int w, int h) {
    int[][][] temp = this.tiles;
    
    for (int i = 0; i < this.width; i++) {
      for (int j = 0; j < this.height; j++) {
        for (int k = 0; k < this.num_layers; k++) {
          temp[i][j][k] = tiles[i][j][k];
        }
      }
    }

    if(w<30) w=30;
    if(h<30) h=30;
    
    this.tiles = new int[w][h][this.num_layers];

    //int xo = Math.max(0,w-width);
    //int yo = Math.max(0,h-height); //for opposite alignment (not recommended)
    
    for (int i = 0; i < w && i < width; i++) {
      for (int j = 0; j < h && j < height; j++) {
        for (int k = 0; k < this.num_layers; k++) {
          tiles[i][j][k] = temp[i][j][k];
        }
      }
    }

    this.width = w;
    this.height = h;
  }
}