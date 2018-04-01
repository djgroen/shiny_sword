package generators;

import event.GameEvent;
import static generators.Conversations.ProcessIntroduction;
import static generators.Conversations.ProcessJobTalk;
import static generators.Conversations.ProcessRegionTalk;
import static java.lang.Math.random;
import static java.lang.System.out;
import roles.*;

public class DialogueBuilder {

  public static GameEvent next_event;
  public static boolean ending = false;

  public static void GenerateActiveTopic(Personality p) {
    int i = (int) (random() * ((double) p.topics.size()));
    p.active_topic_index = i;
  }

  public static GameEvent GenerateDialogueEvent(Personality p) {

    if (p == null) {
            out.println("ERROR: This entity has no personality defined.");
    }

    if (ending) {
      ending = false;
      return null;
    }

    GameEvent e = null;
    if (p.topics.size() == 0) {
            out
          .println("Critical Error: This entity has no topics defined, but it does have a personality.");
    }

    if (p.active_topic_index == -1 || p.active_stage() == "done") {
      GenerateActiveTopic(p);
    }
    if (p.active_stage() == "restart") {
      p.set_active_stage("start");
      GenerateActiveTopic(p);
    }

        switch (p.active_topic()) {
            case "introduction":
                e = ProcessIntroduction(p, true);
                break;
            case "occupation":
                e = ProcessJobTalk(p, true);
                break;
            case "region":
                e = ProcessRegionTalk(p, true);
                break;
            default:
                break;
        }
    
    if(e == null) { ending = true; }
    else { ending = false; }

        out.println("TOPIC: "+p.active_topic()+", STAGE: " + p.active_stage());
    
    return e;
  }

  public static void ProcessInput(Personality p) {
    GameEvent e = null;
        switch (p.active_topic()) {
            case "introduction":
                e = ProcessIntroduction(p, false);
                break;
            case "occupation":
                e = ProcessJobTalk(p, false);
                break;
            case "region":
                e = ProcessRegionTalk(p, false);
                break;
            default:
                break;
        }
    
    if(e == null) { ending = true; }
    else { ending = false; }
  }
}
