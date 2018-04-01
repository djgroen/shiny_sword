import java.awt.*;
import static java.awt.Font.PLAIN;
import java.io.*;
import static java.lang.System.out;
import java.util.*;
import javax.swing.*;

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
		
		out.println("Starting Smee..");
		
        out.println("Loading settings.cfg...");
        configInit();
        tinytxt = new Font("Dialog", PLAIN, 11);
    
        cur_script = new Properties();
    
		out.println("Initializing tiles.");
    if((new File("tiles.gif")).exists()) {
      cur_tileset = SMF_Tileset12Tileset((SMF_Tileset1) LoadTileset("maps/kalavia.tiles"));
		
		  out.println("Initializing map array.");
		  cur_map = new WalkMap(cur_tileset,40,30, tilesize);
            initializeTiles(cur_map);
		  setObsImage(new ImageIcon("interface/tile_obstructed.gif").getImage());
            setZoneImage(new ImageIcon("interface/tile_zoned.gif").getImage());
		
		  out.println("Launching interface. Happy playing!");
		  SmeeFrame main = new SmeeFrame(cur_map); 	
		}  
		else {
            out.println("Error: There's no tiles.gif in your class directory.\n This file is used as input for the default tileset, so make sure you readd this file!");
		}  
	}
}
