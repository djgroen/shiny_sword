import javax.swing.*;

import java.util.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;

/*
	Smee.java
  	(c)1999-2003 SSC Development Team
	Functions: 
	-Initializing the Map Editing Environment.
	Allowed Dependencies: Any
*/

class Smee {
	
	public static void main(String args[]) {
		WalkMap cur_map;
		Tileset cur_tileset;
		
		System.out.println("Starting Smee..");
		
    System.out.println("Loading settings.cfg...");
    Lib_Util.configInit();
    Buffer.tinytxt = new Font("Dialog", Font.PLAIN, 11);
    
    Buffer.cur_script = new Properties();
    
		System.out.println("Initializing tiles.");
    if((new File("tiles.gif")).exists()) {
      cur_tileset = ConvertObjects.SMF_Tileset12Tileset((SMF_Tileset1) FileIO
          .LoadTileset("maps/kalavia.tiles"));
		
		  System.out.println("Initializing map array.");
		  cur_map = new WalkMap(cur_tileset,40,30,Buffer.tilesize);
      Buffer.initializeTiles(cur_map);
		  Buffer.setObsImage(new ImageIcon("interface/tile_obstructed.gif").getImage());
      Buffer.setZoneImage(new ImageIcon("interface/tile_zoned.gif").getImage());
		
		  System.out.println("Launching interface. Happy playing!");
		  SmeeFrame main = new SmeeFrame(cur_map); 	
		}  
		else {
      System.out.println("Error: There's no tiles.gif in your class directory.\n This file is used as input for the default tileset, so make sure you readd this file!");
		}  
	}
}
