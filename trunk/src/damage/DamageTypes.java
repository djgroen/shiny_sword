package damage;

import state.EntityStatsBlock;
import terrain.LandTypes;

public class DamageTypes {

  public static int applyDamage(int damage, String damagetype, EntityStatsBlock recipient, String landtype) {
    double multiplier = LandTypes.Damage(landtype, damagetype);
    return (int) (damage*multiplier);
  }
}

/*
Entity properties that should affect the damagetypes.

*/