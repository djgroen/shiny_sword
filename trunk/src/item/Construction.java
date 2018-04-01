package item;

import static graphics.ConvertImage.ChangeHSV;
import static graphics.ConvertImage.Paste;
import static graphics.ConvertImage.SetHue;
import static graphics.LoadImage.loadBufferedImage;
import java.awt.image.BufferedImage;
import static java.awt.image.BufferedImage.TYPE_INT_ARGB;
import java.io.FileInputStream;
import java.io.IOException;
import static java.lang.Double.parseDouble;
import static java.lang.Integer.parseInt;
import static java.lang.Math.random;
import static java.lang.System.getProperty;
import static java.lang.System.out;
import java.util.Properties;
import java.util.Vector;
import static properties.LibProperties.GenerateFilteredList;
import static properties.LibProperties.GenerateNameList;
import state.Item;

public class Construction {

  private static Properties prefixfile;
  private static Properties itemfile;

  /*
   * Item naming convention PrefixPrefixPrefixItem
   * 
   * Prefixes are modifiers that change the items base image. The background is
   * determined by the image type. The base object is retrieved from wimage. It
   * will be colored by the Prefixes.
   */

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

  public static Vector<String> GenerateItemList(String filter) {
    return GenerateNameList(itemfile, filter);
  }
  
  public static Vector<String> GeneratePrefixList(String filter) {
    return GenerateNameList(prefixfile, filter);
  }
  
  public static String RandomName(Properties p, String filter, String property) {
    Vector<String> names = GenerateFilteredList(p, filter, property);
    
    if(names.size() == 0) {
      return "";
    }
    else {
      int x = (int) (random() *  ((double) names.size()));
      return names.get(x);
    }
  }
  
  public static String RandomName(Properties p, String filter) {
    return RandomName(p, filter, "name");
  }
  
  public static String RandomItem(String filter, String prefixfilter) {
    String suffix = RandomName(itemfile, filter);
    String prefix = RandomName(prefixfile, prefixfilter,"type");
    return prefix + suffix;
  }
  
  
  /* initItemFile is called by Shiny_Sword.class at the beginning of the game. */
  public static void initItemFile() {
    itemfile = ReadProperties(getProperty("user.dir")
        + "/gamefiles/itemfile");
    prefixfile = ReadProperties(getProperty("user.dir")
        + "/gamefiles/materials");

    /*boolean stop = false;
    int i = 0;
    while (!stop) {
      String wcallname = itemfile.getProperty(i + ".wcallname", "none");

      if (wcallname.equals("none")) {
        stop = true;
      } else {

        Item h = new Item();
        h.wcallname = wcallname;

        String[] names = wcallname.split("(?=\\p{Upper})");

        h.wname = itemfile.getProperty(i + ".wname", "none");
        h.wtype = itemfile.getProperty(i + ".wtype", "Miscellaneous");
        h.wprice = Integer.parseInt(itemfile.getProperty(i + ".wprice", "0"));
        h.wimage = itemfile.getProperty(i + ".wimage", "none");
        h.damage = Integer.parseInt(itemfile.getProperty(i + ".damage", "0"));
        h.range = Integer.parseInt(itemfile.getProperty(i + ".range", "0"));

        items.addElement(h);

        i++;

      }
    }*/
  }

  public static int getItemIntProperty(String BaseName, String name) {
    return parseInt(itemfile.getProperty(BaseName + "." +name, "0"));
  }
  
  public static int getPrefixIntProperty(String BaseName, String name) {
    return parseInt(prefixfile.getProperty(BaseName + "." +name, "0"));
  }
  
  public static Item createItem(String ItemName) {
    Item h = new Item();
    h.wcallname = ItemName;

    String[] names = ItemName.split("(?=\\p{Upper})");
    String BaseName = names[names.length-1];

    h.wname = itemfile.getProperty(BaseName + ".name", "none");
    h.wtype = itemfile.getProperty(BaseName + ".type", "Miscellaneous");
    h.wprice = getItemIntProperty(BaseName, "price");
    h.wimage = itemfile.getProperty(BaseName + ".image", "none");
    h.damage = getItemIntProperty(BaseName, "damage");
    h.mass = getItemIntProperty(BaseName, "mass");
    
    h.range = getItemIntProperty(BaseName, "range");
    h.setAbility("Parry", getItemIntProperty(BaseName, "parry"));
    h.setAbility("Backstab", getItemIntProperty(BaseName, "backstab"));
    h.setAbility("Armor", getItemIntProperty(BaseName, "armor"));
    h.setAbility("Spell Resistance", getItemIntProperty(BaseName, "spellres"));
    h.setAbility("Spell Power", getItemIntProperty(BaseName, "power"));
    
    for (int i = 0; i < (names.length - 1); i++) {
      h.wname = names[i] + " " + h.wname;
      h.wprice = (int) (((double) h.wprice) * parseDouble(prefixfile.getProperty(names[i] + ".price", "1.0")));
      h.wprice += parseInt(prefixfile.getProperty(names[i] + ".priceadd", "0"));
      h.damage += parseInt(prefixfile.getProperty(names[i] + ".damage", "0"));
      h.range += parseInt(prefixfile.getProperty(names[i] + ".range", "0"));
      h.mass += getPrefixIntProperty(names[i], "mass");
      h.increaseAbility("Backstab", getPrefixIntProperty(names[i], "backstab"));
      h.increaseAbility("Parry", getPrefixIntProperty(names[i], "parry"));
      h.increaseAbility("Armor",  getPrefixIntProperty(names[i], "armor"));
      h.increaseAbility("Spell Resistance", getPrefixIntProperty(names[i], "spellres"));
      h.increaseAbility("Spell Power", getPrefixIntProperty(BaseName, "power"));
    }
    
    return h;
  }
  
  
  /* TODO: Create cache HashTable for this to improve the performance. */
  public static BufferedImage createItemImage(Item k) {

    //System.out.println("Creating item image for "+k.wcallname+" with base "+k.wimage);
    
    BufferedImage background = new BufferedImage(32, 48, TYPE_INT_ARGB);
    //System.out.println("NAME: "+k.wcallname+", IMAGE: "+k.wimage);
    BufferedImage base = loadBufferedImage(k.wimage);

    BufferedImage item_image = Paste(base, background);

    String[] names = k.wcallname.split("(?=\\p{Upper})");

    //return item_image;
    
    for (int i = 0; i < (names.length - 1); i++) {
      float hue = (float) parseDouble(prefixfile.getProperty(names[i]
          + ".hue", "0.0"));
      float darken = (float) parseDouble(prefixfile.getProperty(names[i]
          + ".darken", "0.0"));
      float saturate = (float) parseDouble(prefixfile.getProperty(names[i]
          + ".saturate", "0.0"));
      String prefix_image = prefixfile.getProperty(names[i] + ".image", "");

      item_image = ChangeHSV(hue, saturate, -darken, item_image);

      if (!prefixfile.getProperty(names[i] + ".sethue", "-0.1").equals("-0.1")) {
        //System.out.println("Setting hue.");
        item_image = SetHue(hue, item_image);
      }

      if (prefix_image.length() > 0) {
                out.println("Adding prefix image: "+prefix_image);
        item_image = Paste(loadBufferedImage(prefix_image), item_image);
      }
    }

    return item_image;
  }
}
