package generators;

import java.util.Vector;

import event.GameEvent;
import roles.*;

public class DialogueBuilder {

  public static GameEvent next_event;
  public static boolean ending = false;

  public static void GenerateActiveTopic(Personality p) {
    int i = (int) (Math.random() * ((double) p.topics.size()));
    p.active_topic_index = i;
  }

  public static GameEvent GenerateDialogueEvent(Personality p) {

    if (p == null) {
      System.out.println("ERROR: This entity has no personality defined.");
    }

    if (ending) {
      ending = false;
      return null;
    }

    GameEvent e = null;
    if (p.topics.size() == 0) {
      System.out
          .println("Critical Error: This entity has no topics defined, but it does have a personality.");
    }

    if (p.active_topic_index == -1 || p.active_stage() == "done") {
      GenerateActiveTopic(p);
    }
    if (p.active_stage() == "restart") {
      p.set_active_stage("start");
      GenerateActiveTopic(p);
    }

    if (p.active_topic().equals("introduction")) {
      e = Conversations.ProcessIntroduction(p, true);
    }
    else if (p.active_topic().equals("occupation")) {
      e = Conversations.ProcessJobTalk(p, true);
    } else if (p.active_topic().equals("region")) {
      e = Conversations.ProcessRegionTalk(p, true);
    }
    
    if(e == null) { ending = true; }
    else { ending = false; }

    System.out.println("TOPIC: "+p.active_topic()+", STAGE: " + p.active_stage());
    
    return e;
  }

  public static void ProcessInput(Personality p) {
    GameEvent e = null;
    if (p.active_topic().equals("introduction")) {
      e = Conversations.ProcessIntroduction(p, false);
    }
    else if (p.active_topic().equals("occupation")) {
      e = Conversations.ProcessJobTalk(p, false);
    } else if (p.active_topic().equals("region")) {
      e = Conversations.ProcessRegionTalk(p, false);
    }
    
    if(e == null) { ending = true; }
    else { ending = false; }
  }
}
