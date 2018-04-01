

import java.io.*;

public class SMF_Tile1 implements Serializable
{
	public int nextTile = 0;
	public int[] rgbs;
		
	public SMF_Tile1(int tilesize) {
	  this.rgbs = new int[tilesize*tilesize]; 
	} 	
}