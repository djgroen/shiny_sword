import java.util.*;
import java.awt.*;
import java.io.*;
import java.awt.image.*;

import javax.swing.*;

/*
 Lib_Map.java
 (c)1999-2008 SSC Development Team
 Function: Managing map and map transition related methods.
 Allowed Dependencies: None
 */

public class Lib_Map {

  public static BattleFrame b;
  public static WalkFrame w;
  public static MovieFrame m;

  // mode 0 is old battle map
  // mode 1 is old walkabout map
  // mode 2 is old movie frame
  public static void initMap(int mode, JFrame context, String mapname) {
    Buffer.mapFile = null;
    Buffer.frameFile = null;
    Buffer.entityFile = null;
    Buffer.StartX = 0;
    Buffer.StartY = 0;
    Buffer.curMapName = mapname;
    
    Interactions.Reset();
    int type = Lib_Util.loadMap(mapname);

    if (mode == 0 && type == 0) {
      ((BattleFrame) context).init();
    } else if (mode == 1 && type == 1) {
      ((WalkFrame) context).init();
    } else if (mode == 2 && type == 2) {
      ((MovieFrame) context).init(Buffer.movieTicks, Buffer.movieFrames);
    } else if (type == 0) {
      b = new BattleFrame(Buffer.getCurMap());
      b.setTitle("Shiny Sword");
      // main.setSize(365, 265);
      b.setSize((int) (Buffer.screenx * Buffer.ScaleRatio + 5),
          (int) (Buffer.screeny * Buffer.ScaleRatio + 25));
      b.setResizable(false);
      b.setVisible(true);

      JukeBox.PlayWalkTune();
    } else if (type == 1) {
      w = new WalkFrame(Buffer.getCurMap());
      w.setTitle("Shiny Sword");
      // main.setSize(365, 265);
      w.setSize((int) (Buffer.screenx * Buffer.ScaleRatio + 5),
          (int) (Buffer.screeny * Buffer.ScaleRatio + 40)); //was 25
      w.init();
      w.setResizable(false);
      w.setVisible(true);
      
      // JukeBox.PlayWalkTune();
    } else if (type == 2) {
      // include movieticks int[] and movieframes=string[] in constructor call.

      m = new MovieFrame(Buffer.movieTicks, Buffer.movieFrames);
      m.setTitle("Shiny Sword");
      m.setSize((int) (Buffer.screenx * Buffer.ScaleRatio + 5),
          (int) (Buffer.screeny * Buffer.ScaleRatio + 25));
      m.setResizable(false);
      m.setVisible(true);

      JukeBox.PlayWalkTune();
    }

    /* If WalkFrame or BattleFrame */
    if (type < 2) {
      /*
       * Scriptfile is loaded now, so we can start filtering out zones and building the spot layer.
       */
      Buffer.filterZones();
      Buffer.createSpotLayer();
    }
  }

  /* Replace adjacent tiles of the same current type with the new type. */
  public static void TileFill(WalkMap map, int x, int y, int layer,
      int curValue, int newValue, int compare_layer) {
    if (map.getTiles()[x][y][layer] == newValue) {
      return;
    }

    map.setBlock(x, y, layer, newValue);
    if (x > 0) {
      if (map.getTiles()[x - 1][y][compare_layer] == curValue) {
        TileFill(map, x - 1, y, layer, curValue, newValue, compare_layer);
      }
    }
    if (x < map.getWidth() - 1) {
      if (map.getTiles()[x + 1][y][compare_layer] == curValue) {
        TileFill(map, x + 1, y, layer, curValue, newValue, compare_layer);
      }
    }
    if (y > 0) {
      if (map.getTiles()[x][y - 1][compare_layer] == curValue) {
        TileFill(map, x, y - 1, layer, curValue, newValue, compare_layer);
      }
    }
    if (y < map.getHeight() - 1) {
      if (map.getTiles()[x][y + 1][compare_layer] == curValue) {
        TileFill(map, x, y + 1, layer, curValue, newValue, compare_layer);
      }
    }
  }
  
  public static void TileFill(WalkMap map, int x, int y, int layer,
      int curValue, int newValue) {
    TileFill(map, x, y, layer, curValue, newValue, layer);
  }

  public static void DrawTileGroup(WalkMap map, int x, int y, int[][][] tiles) {
    int size_x = tiles.length;
    int size_y = tiles[0].length;
    int layers = tiles[0][0].length;
    for (int i = 0; i < size_x; i++) {
      for (int j = 0; j < size_y; j++) {
        for (int layer = 0; layer < layers; layer++) {
          if (tiles[i][j][layer] > 0) {
            if (layer != 4 && layer != 5) { // Not zone or entity layer
              map.setBlock(x + i, y + j, layer, tiles[i][j][layer]);
            }
          }
        }
      }
    }
  }
  
  public static void ClearAndDrawTileGroup(WalkMap map, int x, int y, int[][][] tiles) {
    int size_x = tiles.length;
    int size_y = tiles[0].length;
    int layers = tiles[0][0].length;
    for (int i = 0; i < size_x; i++) {
      for (int j = 0; j < size_y; j++) {
        map.setBlock(x + i, y + j, 1, 0);
        map.setBlock(x + i, y + j, 2, 0);
        map.setBlock(x + i, y + j, 3, 0);
        map.setBlock(x + i, y + j, 6, 0);
        for (int layer = 0; layer < layers; layer++) {
          if (tiles[i][j][layer] > 0) {
            if (layer != 4 && layer != 5) { // Not zone or entity layer
              map.setBlock(x + i, y + j, layer, tiles[i][j][layer]);
            }
          }
        }
      }
    }    
  }
}