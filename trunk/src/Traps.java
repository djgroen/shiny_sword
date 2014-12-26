import java.util.Properties;

import state.EntityStatsBlock;

public class Traps {
  private static Properties trap_list;

  public static void initTraps() {
    System.out.println(System.getProperty("user.dir")
        + "/gamefiles/trapfile.txt");
    trap_list = Lib_Util.ReadProperties(System.getProperty("user.dir")
        + "/gamefiles/trapfile.txt");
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
      int damage = MinDam(id) + (int) Math.round(Math.random() * DamRan(id));
      if (damage > es.curhp - 1) {
        damage = es.curhp - 1;
      }
      es.curhp -= damage;

      if (damage > 0) {
        interface_elements.Notification.Add(es.name + " received " + damage
            + " damage from a " + trapname + "!");
      }
      
      if(!Effect(id).equals("none")) {
        resolveEffect(id, Effect(id), es);
      }

      return true;
    }
    return false;
  }
  
  public static void resolveEffect(int id, String effect, EntityStatsBlock es) {
    if(effect.equals("poison")) {
      if(es.status.containsKey("Poisoned")) {
        es.status.put("Poisoned", new Integer(es.status.get("Poisoned")+1)); 
      }
      else {
        es.status.put("Poisoned", new Integer(1));
      }
      interface_elements.Notification.Add(es.name+" is Poisoned. Severity: "+es.status.get("Poisoned").intValue());
    }
  }
}
