import static damage.DamageTypes.applyDamage;
import static interface_elements.Notification.Add;
import static java.lang.Integer.parseInt;
import static java.lang.Math.random;
import static java.lang.Math.round;
import static java.lang.System.getProperty;
import static java.lang.System.out;
import java.util.Properties;
import java.util.Vector;
import state.EntityStatsBlock;

public class Traps {
  private static Properties trap_list;

  public static void initTraps() {
        out.println(getProperty("user.dir")
        + "/gamefiles/trapfile.txt");
    trap_list = ReadProperties(getProperty("user.dir")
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
      
      Vector<String> entries = new Vector<>();
            for (String common : commons) {
                for (int j = 0; j<7; j++) {
                    entries.add(common);
                }
            }
            for (String uncommon : uncommons) {
                for (int j = 0; j<3; j++) {
                    entries.add(uncommon);
                }
            }
            for (String rare : rares) {
                entries.add(rare);
            }
      int k = (int) (random() * entries.size());
            out.println("Trap generated is: "+entries.get(k)+", k="+k);
      return entries.get(k);
    }
    return trapname;
  }
  
  public static int getTrapId(String name) {
    // TODO: write "name" and length traplist here.
        out.println(name);
    return parseInt(trap_list.getProperty(name + ".id"));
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
    return parseInt(trap_list.getProperty(id + ".attack","100"));
  }

  public static int MinDam(int id) {
    return parseInt(trap_list.getProperty(id + ".mindam","0"));
  }

  public static int DamRan(int id) {
    return parseInt(trap_list.getProperty(id + ".damran","0"));
  }

  public static int Spot(int id) {
    return parseInt(trap_list.getProperty(id + ".spot","0"));
  }
  
  public static boolean applyTrap(String trapname, EntityStatsBlock es) {
    int id = getTrapId(trapname);
    int trap_attack = Attack(id);

    double hit_chance = trap_attack - es.dod;
    if (hit_chance < 0.01) {
      hit_chance = 0.01;
    }

        out.println("Hit chance = " + hit_chance);

    if (hit_chance >= random() * 100.0) {
      int dam = MinDam(id) + (int) round(random() * DamRan(id));
      if (dam > es.curhp - 1) {
        dam = es.curhp - 1;
      }
      dam = applyDamage(dam, DamType(id), es, "Plain");
      
      es.curhp -= dam;

      if (dam > 0) {
                Add(es.name + " received " + dam
            + " damage from a " + trapname + "!");
      }
      
      if(!Effect(id).equals("none")) {
                resolveStatusEffect(id, Effect(id), es);
      }

      return true;
    }
    return false;
  }
  
  
}
