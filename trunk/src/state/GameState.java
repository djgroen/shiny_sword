package state;


import java.io.*;
import static java.lang.Math.ceil;
import static java.lang.Math.max;
import static java.lang.Math.min;
import static java.lang.System.out;
import java.util.Hashtable;
import java.util.Vector;

/* Transparent and flat class for game states. Should not have sub-objects. */
public class GameState implements Serializable {
  int size = 10000;
  
  /* Flat entity flags */
  public int f[] = new int[size];
  public Globals g = new Globals();
  
  /* Chests */
  public Hashtable<String,Boolean> c = new Hashtable<>();
  
  /* Keys */
  public Hashtable<String,Integer> keys = new Hashtable<>();
  
  /* Supplies, such as crafting resources. */
  public Hashtable<String,Integer> supplies = new Hashtable<>();
  
  /* Battle status flags */
  public Hashtable<String,Integer> battles = new Hashtable<>();
  
  /* Visited maps flags */
  public Hashtable<String,Integer> visits = new Hashtable<>();
  
  /* Cache of stored (and modified) maps. */
  public Hashtable<String,CachedMap> map_cache = new Hashtable<>();
  
  /* quests */
  public Vector<Quest> q = new Vector<>();
  public Vector<String> completed_quests;
  public Vector<Organisation> o = new Vector<>();
  public Vector<EntityStatsBlock> party_stats = new Vector<>();
   
  /* personality traits */
  private String[] traits = {"integrity","friendliness","altruism","dominance","humour","spiritual","conformity"};
  private int[] trait_values = {500,500,500,500,500,500,500};
  
  /* i 0 = backstabbing bastard, 1000 = epitom of integrity. */
  /* f 0 = uber rude, 1000 = uberfriendly. */
  /* a 0 = selfish, 1000 = totally altruistic. */
  /* d 0 = very laid back/peacekeeping, 1000 = very judgemental/aggressive. */
  /* h 0 = unfunny, 1000 = hilarious. */
  /* s 0 = down to earth, 1000 = high in the spiritual clouds. */
  /* c 0 = against the system, 1000 = fully compliant/loyal to the authorities. */
  
  public int getPersonalityValue(String name) {
    for(int i=0; i<traits.length; i++) {
      if(name.charAt(0) == traits[i].charAt(0)) {
        return trait_values[i];
      }
    }
    return -1;
  }
  public int[] getPValues() {
    return trait_values;
  }
  
  private int getPIndex(char n) {
    for(int i=0; i<traits.length; i++) {
      if(n == traits[i].charAt(0)) {
        return i;
      }
    }
    return -1;
  }
  
  /* Personality functions */
  public void incPStat(char n) {
    int value = trait_values[getPIndex(n)];
    trait_values[getPIndex(n)] = (int) min(1000.0, value + ceil((1000.0-value)*0.05));
        out.println("trait "+n+" is now "+trait_values[getPIndex(n)]+".\n");
  }
  public void decPStat(char n) {
    int value = trait_values[getPIndex(n)];
    trait_values[getPIndex(n)] = (int) max(0.0, value - ceil(value*0.05));
        out.println("trait "+n+" is now "+trait_values[getPIndex(n)]+".\n");
  }
  
  public int getNumQuests() {
    return q.size();
  }
  
  public void AddQuest(String name, int numflags) {
    q.addElement(new Quest(name,numflags));
  }
  
  
  public Quest Quest(String name) { //get the quest
    for(int i=0; i<getNumQuests(); i++) {
      if(q.elementAt(i).n.equals(name)) {
        return q.elementAt(i);
      }
    }
    q.add(new Quest(name,1));
    return q.lastElement();
  }
  
  public void SaveState() {
    String output = "quicksave.dat";

    // Serialize to a file
    ObjectOutput out;
    try {
      out = new ObjectOutputStream(new FileOutputStream(output));
        out.writeObject(this);
        out.close();
      } catch (FileNotFoundException e) {
        e.printStackTrace();
      } catch (IOException e) {
        e.printStackTrace();
      }
  }
  
  public synchronized Object LoadState() {
    try {
        Object o;
            // Deserialize the object
            try (ObjectInputStream in = new ObjectInputStream(new FileInputStream("quicksave.dat"))) {
                // Deserialize the object
                o = in.readObject();
            }

      return o;
    } catch (ClassNotFoundException e) {
            out.println(e);
            out.println("Unable to recognize stored class.");
    } catch (IOException e) {
            out.println(e);
            out.println("Load failed");
    }
    return null;
  }
}
