package item;

import state.EntityStatsBlock;
import state.Item;

public class Equip {

  public static void UnEquipItem(EntityStatsBlock e, int itemslot) {
    if (e.equipped[itemslot]) {
      e.equipped[itemslot] = false;
      Item i = e.item[itemslot];
      applyItemEquipEffects(e, i, -1);
      System.out.println("Unequipped the item in slot " + itemslot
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
  public static void applyItemEquipEffects(EntityStatsBlock e, Item i, int multiplier) {
    e.damran += i.damage*multiplier;
    e.impact += i.mass*multiplier;
    e.range += i.range*multiplier;
    e.dod += i.getAbility("Parry")*multiplier;
    e.backstab += i.getAbility("Backstab")*multiplier;
    e.armor += i.getAbility("Armor")*multiplier;
    e.spellres += i.getAbility("Spell Resistance")*multiplier;
    e.abilities.put("Spell Boost", ""+i.getAbility("Spell Power")*multiplier);
  }

  public static boolean isItemEquipable(EntityStatsBlock es, Item i) {
    /* Current system:
     * weptype on Entities is excluding (e.g. "Sword,2Handed" means only 2Handed Swords. 
     * wtype on Items is *including*, e.g. "Sword,2Handed" means it qualifies both for 
     * characters with weptype "Sword" and characters with weptype "2Handed". 
     * */
    String[] types = es.weptype.split(",");
    for(int j=0; j<types.length; j++) {
      if(!i.wtype.contains(types[j])) {
        return false;
      }
    }
    return true;
  }

  public static void EquipItem(EntityStatsBlock e, Item i, int itemslot) {

    for (int k = 0; k < e.item.length; k++) {
      if (e.equipped[k]) {
        String[] types = i.wtype.split(",");
        for(int j=0; j<types.length; j++) {
          if(e.item[k].wtype.contains(types[j])) {
            UnEquipItem(e, k);
          }
        }
      }
    }
  
    applyItemEquipEffects(e, i, itemslot);    
    e.equipped[itemslot] = true;
    System.out.println("Handed out a " + i.wname + " and equipped it in slot "
        + itemslot);
    System.out.println("Items are now: " + e.item[0] + ", " + e.item[1] + ", "
        + e.item[2] + ", " + e.item[3] + ", ");
  }

}
