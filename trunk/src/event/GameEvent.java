package event;
import java.util.Vector;


public class GameEvent {
  public String name;
  public String type;
  public Vector<String> event_text; // multiple for prompt.
  public Vector<String> next_event; // multiple for prompt.
  
  /* We'll support the following event types for now.
   * text   - noninteractive (can contain rewards?).
   * prompt - interactive text.
   * shop   - interactive shop.
   * end    - end of interaction.
   */
  
  public GameEvent() {
    event_text = new Vector<String>();
    next_event = new Vector<String>();
  }
}
