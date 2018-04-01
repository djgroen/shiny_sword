package damage;

import state.EntityStatsBlock;
import static terrain.LandTypes.Damage;

public class DamageTypes {

  public static int applyDamage(int damage, String damagetype, EntityStatsBlock recipient, String landtype) {
    double multiplier = Damage(landtype, damagetype);
    return (int) (damage*multiplier);
  }
}

/*
Entity properties that should affect the damagetypes.

*/