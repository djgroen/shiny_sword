

import java.util.*; import java.awt.*; import java.io.*; import java.awt.image.*;
import javax.swing.*;
/*
	SMF_Tileset1.java
  	(c)1999-2003 SSC Development Team
	Functions: 
	-Interpreting SMF_Tileset1 resource files.
	-Managing the Tileset data structure and associated tiles for use in maps.
	Allowed Dependencies: SMF_Tile1.java, Lib_Image.java
*/
public class SMF_Tileset1 implements Serializable
{
	public Vector tiles; //Contains all the tiles of the tileset.
	public int length; //Amount of different tiles in the tileset.
	public int tilesize;
	
	public SMF_Tileset1(int tilesize) {
	  this.tilesize = tilesize;
	}
}