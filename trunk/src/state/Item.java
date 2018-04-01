package state;
import java.io.*; import java.util.*;

public class Item implements Serializable
{
 public String wname;
 public String wcallname;
 public String wtype;
 public int wprice;
 public String wimage;
 public int damage; //increases the damage range.
 public int mass; //mass reduces opponent armor, but does not beoost damage in any way.
 public int range;
 private Hashtable<String, Integer> abilities;
 
 public Item() {
   abilities = new Hashtable<String, Integer>();
 }
 
 public int getAbility(String name) {
   Integer a = abilities.get(name);
   if(a == null) {
     return 0;
   }
   else {
     return a.intValue();
   }
 }
 
 public void setAbility(String name, int value) {
   abilities.put(name, new Integer(value));
 }
 
 public void increaseAbility(String name, int value) {
   setAbility(name, getAbility(name) + value);
 }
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
