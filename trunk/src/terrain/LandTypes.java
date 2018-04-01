package terrain;

import java.io.FileInputStream;
import java.io.IOException;
import static java.lang.Double.parseDouble;
import static java.lang.Integer.parseInt;
import static java.lang.System.getProperty;
import static java.lang.System.out;
import java.util.Properties;

public class LandTypes {

  private static Properties landtypes;
  private static String[] landtypeslist;
  private static boolean initialized = false;

  /* Read a properties file. */
  private static Properties ReadProperties(String name) {
    Properties p = new Properties();
    try {
      p.load(new FileInputStream(name));
    } catch (IOException e) {
            out
          .println("Error reading properties file! Attempted to read property: "
              + name);
    }
    return (p);
  }

  public static void init() {
    landtypes = ReadProperties(getProperty("user.dir")
        + "/gamefiles/landtypes");
    
    int i=0;
    while(!landtypes.getProperty(i+".name", "null").equals("null")) {
      i++;
    }
    int length = i;
    
    landtypeslist = new String[length];
    
    for(int j=0; j<length; j++) {
      landtypeslist[j] = landtypes.getProperty(j+".name");
    }
    initialized = true;
  }

  public static String Name(int id) {
    if (!initialized) { init(); }
    return landtypes.getProperty(id+".name", "null");
  }
  
  public static int Id(String name) {
    if (!initialized) { init(); }
    return parseInt(landtypes.getProperty(name+".id", "0"));
  }
  
  public static String Background(String name) {
    if (!initialized) { init(); }
    return landtypes.getProperty(name+".bg", "BGplains.png");
  }
  
  public static int Cover(String name) {
    if (!initialized) { init(); }
    return parseInt(landtypes.getProperty(name+".cover", "0"));
  }
  
  public static int Obscure(String name) {
    if (!initialized) { init(); }
    return parseInt(landtypes.getProperty(name+".obscure", "0"));
  }
  
  public static int MoveCost(String name) {
    if (!initialized) { init(); }
    return parseInt(landtypes.getProperty(name+".movecost", "0"));
  }

  /* This function is used as part of DamageTypes.java in the damage package. */
  public static double Damage(String name, String damagetype) {
    if (!initialized) { init(); }
    return parseDouble(landtypes.getProperty(name+".damage."+damagetype, "1.0"));
  }
  
  public static boolean TypeActiveOnSecondLayer(int id) {
    String name = Name(id);
    if (landtypes.getProperty(name+".layer2", "false").equals("true")) {
      return true;
    }
    else if (landtypes.getProperty(name+".layer2", "false").equals("false")) {
      return false;
    }
        out.println("Error: property "+name+".layer2 has an uninterpretable value.");
    return false;
  }
  
  public static String[] List() {
    if (!initialized) { init(); }
    return landtypeslist;
  }
  
}
