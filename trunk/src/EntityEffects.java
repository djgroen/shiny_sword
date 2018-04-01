import static interface_elements.Notification.Add;
import state.EntityStatsBlock;

public class EntityEffects {

  public static void incrementEntityStatus(String status, EntityStatsBlock es) {
    if (es.status.containsKey(status)) {
      es.status.put(status, es.status.get(status) + 1);
    } else {
      es.status.put(status, 1);
    }
        Add(es.name + " is " + status
        + ". Severity: " + es.status.get(status));
  }

  // Resolves a status effect
  public static void resolveStatusEffect(int id, String effect,
      EntityStatsBlock es) {
    if (effect.equals("poison")) {
      incrementEntityStatus("Poisoned", es);
    }
  }
}
