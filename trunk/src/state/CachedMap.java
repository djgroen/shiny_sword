package state;

import java.awt.*; 

import javax.swing.*; 

import java.io.*;
/*
  SMF_WalkMap1.java 
  (c)1999-2003 SSC Development Team
  Function: Managing the WalkMap version 1.final
  Allowed Dependencies: Tileset.java, Tile.java 
*/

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
