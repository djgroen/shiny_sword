

import java.awt.*; import java.io.*; import java.awt.image.*;
/*
	SMF_Tile1.java
	Version 1.final
  	(c)1999-2003 SSC Development Team
	Function: Managing single Tile data structure for use in SMF 1 maps.
	Allowed Dependencies: None
*/

public class SMF_Tile1 implements Serializable
{
	public int nextTile = 0;
	public int[] rgbs;
		
	public SMF_Tile1(int tilesize) {
	  this.rgbs = new int[tilesize*tilesize]; 
	} 	
}