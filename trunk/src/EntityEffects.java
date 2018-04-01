import state.EntityStatsBlock;

public class EntityEffects {

  public static void incrementEntityStatus(String status, EntityStatsBlock es) {
    if (es.status.containsKey(status)) {
      es.status.put(status, new Integer(es.status.get(status) + 1));
    } else {
      es.status.put(status, new Integer(1));
    }
    interface_elements.Notification.Add(es.name + " is " + status
        + ". Severity: " + es.status.get(status).intValue());
  }

  // Resolves a status effect
  public static void resolveStatusEffect(int id, String effect,
      EntityStatsBlock es) {
    if (effect.equals("poison")) {
      incrementEntityStatus("Poisoned", es);
    }
  }
}
