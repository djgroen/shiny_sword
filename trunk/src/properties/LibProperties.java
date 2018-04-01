package properties;

import java.io.FileInputStream;
import java.io.IOException;
import static java.lang.System.out;
import java.util.Enumeration;
import java.util.Properties;
import java.util.Vector;

public class LibProperties {
  /* Read a properties file. */
  public static Properties ReadProperties(String name) {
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

  public static Vector<String> GenerateFilteredList(Properties p, String filter, String property) {
    Vector<String> names = new Vector<>();
    
    Enumeration<Object> e = p.keys();
    while(e.hasMoreElements()) {
      Object n = e.nextElement();
      String nameline = (String) n;

      if(nameline.contains("."+property)) {
       
        String item_name = nameline.substring(0,nameline.indexOf("."+property));
                out.println(nameline+" "+item_name+" "+filter+" "+property);
        if(filter != null) {
          if((item_name.toLowerCase()).contains(filter.toLowerCase())) {
            names.add(item_name);
          }
          else if((p.getProperty(nameline,"")).contains(filter)) {
            names.add(item_name);
          }
        }
      }
    }
        out.println("Property: "+property+". List size: "+names.size());
    return names;
  }
  
  public static Vector<String> GenerateNameList(Properties p, String filter) {
    return GenerateFilteredList(p, filter, "name");
  }
}
