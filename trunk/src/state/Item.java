package state;
import java.io.*; import java.util.*;

public class Item implements Serializable
{
 public String wname;
 public String wcallname;
 public String wtype;
 public int wprice;
 public String wimage;
 public int damage;
 public int range;
 Hashtable<String, Integer> abilities;
 
 
}  // end of class Items



/* Abilities list 
 * 
 * === WEAPONS ===
 * 
 * Swords:
 * + Accuracy
 * 
 * Daggers
 * + Accuracy
 * + Speed
 * + Easy to enchant
 * -- Damage
 * 
 * Lances
 * + Accuracy
 * + Defense
 * - Speed
 * 
 * Spears
 * + Damage
 * 
 * Axes
 * ++ Damage
 * - Speed
 * 
 * Ranged weapons:
 * 
 * Crossbows
 * + Range
 * + Damage
 * - Speed
 * 
 * Bows
 * + Speed
 * 
 * Throwing Axes
 * + Damage
 * + Speed
 * - Range
 * 
 * Darts
 * + Easy to enchant
 * ++ Speed
 * - Range
 * - Damage
 * 
 * ===MATERIALS===
 * 
 * Wooden, soft yet flexible
 * Stone, hard but brittle
 * Copper, Good versus Nagae
 * Bronze, good versus Medusae
 * Teak, hard and sharp
 * Iron, average
 * Steel, slightly better than iron
 * Kwoere, soft but acidic
 * Silver, good versus Vampires
 * Gold, nice but expensive
 * Diamond, strong but flammable
 * Bone, splintery
 * 
 * 
 * */
