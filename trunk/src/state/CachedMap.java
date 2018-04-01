package state;

import java.io.*; 


public class CachedMap implements Serializable
{
//Tileset data structure containing the actual tile data 
public String tileset;  

//The grid which holds the tile values for every map square.
public int[][][] tiles;

//Map width/height.
public int width, height;

//References to the corresponding Script and EntityFile
public String Scriptfile, Entityfile;

  
public CachedMap() { //Constructor
  }
}
