package state;

import java.io.*;

public class Quest implements Serializable {
  public int f;
  public String n;
  
  /* Quest ownership: required for randomly acquired quests. */
  public String ownermap = ""; //the map name where the quest owner resides.
  public int owner = 0; //this is an entity number on the corresponding map!
  
  public Quest(String name, int numflags) {
    f = 0;
    n = name;
  }
}
