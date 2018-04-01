package state;

import java.io.*;
import static java.lang.System.getProperty;
import java.util.*;
import static properties.LibProperties.ReadProperties;

public class Region implements Serializable {
  String map_name = ""; // map name
  Vector<String> adjacent_regions; //neighbouring regions
  
  Hashtable<String, Integer> resources; //locally available food and resources.
  
  private Properties getScript() {
    return ReadProperties(getProperty("user.dir") + "/maps/" + map_name + ".scriptfile");
  }
  
  public void findAdjacentRegions() {
    //load scriptfile and detect adjacent region entry points.
    Properties s = getScript();
    
    int i = 1;
    while(true) {
       String zone_type = (String) s.getOrDefault("zone."+i+".type","stop");
       i++;
       if(zone_type.equals("mapswitch")) {
         adjacent_regions.add(s.getProperty("zone"+i+".target"));
         continue;
       }
       if(zone_type.equals("stop")) {
         break;
       }
    }   
  }
  
  public void generateResourcesFromLand() {
    //generate a resources hashtable from the map tiles.
  }
}
