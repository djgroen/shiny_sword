package item;

import static java.lang.System.out;
import state.EntityStatsBlock;
import state.Item;

public class Equip {

  public static void UnEquipItem(EntityStatsBlock s, int itemslot) {
    if (s.equipped[itemslot]) {
      s.equipped[itemslot] = false;
      Item i = s.item[itemslot];
      applyItemEquipEffects(s, i, -1);
            out.println("Unequipped the item in slot " + itemslot
          + " with name " + i.wname);
    }
  }
  
  public static void ToggleEquip(EntityStatsBlock e, Item i, int itemslot) {
    if(e.equipped[itemslot]) {
      UnEquipItem(e, itemslot);
    } else {
      EquipItem(e, i, itemslot);
    }
  }
  

  /* Apply item effects. Multiplier is 1 when equipping, and -1 when unequipping. */
  public static void applyItemEquipEffects(EntityStatsBlock s, Item i, int multiplier) {
    s.damran += i.damage*multiplier;
    s.impact += i.mass*multiplier;
    s.range += i.range*multiplier;
    s.dod += i.getAbility("Parry")*multiplier;
    s.backstab += i.getAbility("Backstab")*multiplier;
    s.armor += i.getAbility("Armor")*multiplier;
    s.spellres += i.getAbility("Spell Resistance")*multiplier;
    s.abilities.put("Spell Boost", ""+i.getAbility("Spell Power")*multiplier);
  }

  public static boolean isItemEquipable(EntityStatsBlock es, Item i) {
    /* Current system:
     * weptype on Entities is excluding (e.g. "Sword,2Handed" means only 2Handed Swords. 
     * wtype on Items is *including*, e.g. "Sword,2Handed" means it qualifies both for 
     * characters with weptype "Sword" and characters with weptype "2Handed". 
     * */
    String[] types = es.weptype.split(",");
        for (String type : types) {
            if (!i.wtype.contains(type)) {
                return false;
            }
        }
    return true;
  }

  public static void EquipItem(EntityStatsBlock e, Item i, int itemslot) {

    for (int k = 0; k < e.item.length; k++) {
      if (e.equipped[k]) {
        String[] types = i.wtype.split(",");
                for (String type : types) {
                    if (e.item[k].wtype.contains(type)) {
                        UnEquipItem(e, k);
                    }
                }
      }
    }
  
    applyItemEquipEffects(e, i, 1);    
    e.equipped[itemslot] = true;
        out.println("Handed out a " + i.wname + " and equipped it in slot "
        + itemslot);
        out.println("Items are now: " + e.item[0] + ", " + e.item[1] + ", "
        + e.item[2] + ", " + e.item[3] + ", ");
  }

}
