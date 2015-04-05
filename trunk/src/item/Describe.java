package item;

import state.Item;

public class Describe {
  public static String MakeOneLiner(Item i) {
    String description = "";
    int desc_count = 0;
    if(i.damage>0) {
      description += "Damage: "+i.damage;
      desc_count++;
    }
    if(i.mass>0) {
      if(desc_count>0) { description += ", "; }
      description += "Mass: "+i.mass;
      desc_count++;
    }
    if(i.getAbility("Parry")>0) {
      if(desc_count>0) { description += ", "; }
      description += "Parry: "+i.getAbility("Parry");
      desc_count++;
    }
    
    return description;
  }
}
