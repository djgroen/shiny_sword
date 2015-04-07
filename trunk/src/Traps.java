import java.util.Properties;
import java.util.Vector;

import damage.DamageTypes;
import state.EntityStatsBlock;

public class Traps {
  private static Properties trap_list;

  public static void initTraps() {
    System.out.println(System.getProperty("user.dir")
        + "/gamefiles/trapfile.txt");
    trap_list = Lib_Util.ReadProperties(System.getProperty("user.dir")
        + "/gamefiles/trapfile.txt");
  }

  /*
   * Fully resolves the trapname, converging to a specific trap if it is a trap randomizer...
   */
  public static String resolveTrapName(String trapname) {
    String random = trap_list.getProperty(getTrapId(trapname) + ".random","false");
    if(random.equalsIgnoreCase("true")) {
      String[] commons = trap_list.getProperty(getTrapId(trapname) + ".common","").split(",");
      String[] uncommons = trap_list.getProperty(getTrapId(trapname) + ".uncommon","").split(",");
      String[] rares = trap_list.getProperty(getTrapId(trapname) + ".rare","").split(",");
      
      Vector<String> entries = new Vector<String>();
      for(int i=0; i<commons.length; i++) {
        for(int j=0; j<7; j++) {
          entries.add(commons[i]);
        }
      }
      for(int i=0; i<uncommons.length; i++) {
        for(int j=0; j<3; j++) {
          entries.add(uncommons[i]);
        }
      }
      for(int i=0; i<rares.length; i++) {
        entries.add(rares[i]);
      }
      int k = (int) (Math.random() * entries.size());
      System.out.println("Trap generated is: "+entries.get(k)+", k="+k);
      return entries.get(k);
    }
    return trapname;
  }
  
  public static int getTrapId(String name) {
    // TODO: write "name" and length traplist here.
    System.out.println(name);
    return Integer.parseInt(trap_list.getProperty(name + ".id"));
  }

  public static String Direction(int id) {
    return trap_list.getProperty(id + ".direction", "all");
  }

  public static String Targets(int id) {
    return trap_list.getProperty(id + ".targets", "1");
  }

  public static String Effect(int id) {
    return trap_list.getProperty(id + ".effect", "none");
  }

  public static String DamType(int id) {
    return trap_list.getProperty(id + ".damtype", "piercing");
  }

  public static int Attack(int id) {
    return Integer.parseInt(trap_list.getProperty(id + ".attack","100"));
  }

  public static int MinDam(int id) {
    return Integer.parseInt(trap_list.getProperty(id + ".mindam","0"));
  }

  public static int DamRan(int id) {
    return Integer.parseInt(trap_list.getProperty(id + ".damran","0"));
  }

  public static int Spot(int id) {
    return Integer.parseInt(trap_list.getProperty(id + ".spot","0"));
  }
  
  public static boolean applyTrap(String trapname, EntityStatsBlock es) {
    int id = getTrapId(trapname);
    int trap_attack = Attack(id);

    double hit_chance = trap_attack - es.dod;
    if (hit_chance < 0.01) {
      hit_chance = 0.01;
    }

    System.out.println("Hit chance = " + hit_chance);

    if (hit_chance >= Math.random() * 100.0) {
      int dam = MinDam(id) + (int) Math.round(Math.random() * DamRan(id));
      if (dam > es.curhp - 1) {
        dam = es.curhp - 1;
      }
      dam = DamageTypes.applyDamage(dam, DamType(id), es, "Plain");
      
      es.curhp -= dam;

      if (dam > 0) {
        interface_elements.Notification.Add(es.name + " received " + dam
            + " damage from a " + trapname + "!");
      }
      
      if(!Effect(id).equals("none")) {
        EntityEffects.resolveStatusEffect(id, Effect(id), es);
      }

      return true;
    }
    return false;
  }
  
  
}
