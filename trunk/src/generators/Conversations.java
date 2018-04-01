package generators;

import event.GameEvent;
import static item.Construction.RandomItem;
import static java.lang.Character.toUpperCase;
import static java.lang.System.getProperty;
import static java.lang.System.out;
import java.util.Properties;
import java.util.Vector;
import static properties.LibProperties.ReadProperties;
import roles.Personality;

public class Conversations {
  public static GameEvent buildOneTimeTextEvent(String text, Personality p) {
    Vector<String> ending_event = new Vector<>();
    ending_event.add("-1");

    GameEvent e = new GameEvent();
    e.name = "personality";
    e.type = "text";
    e.event_text.add(text);
    p.next_event = "-1";
    e.next_event = ending_event;
    return e;
  }

  public static GameEvent ProcessIntroduction(Personality p, boolean output) {
    GameEvent e = new GameEvent();
    if (output) {
            out.println("STAGE2: " + p.active_stage());
      if (p.active_stage().equals("start")) {
        e = buildOneTimeTextEvent("[hi] I am " + p.name + ".", p);
      } else if (p.active_stage().equals("second")) {
        e = buildOneTimeTextEvent("[hiagain]", p);
      }
    } else {
      if (p.active_stage().equals("start")) {
        p.set_active_stage("second");
        return null;
      }
      if (p.active_stage().equals("second")) {
        p.stage_restart();
        return null;
      }
    }
    return e;
  }

  public static GameEvent ProcessJobTalk(Personality p, boolean output) {
    Properties jobfile = ReadProperties(getProperty("user.dir") + "/gamefiles/jobfile.txt");

    String jobname = p.occupation;
    String job_intro_text = jobfile.getProperty(jobname + ".intro");

    String service_type = jobfile.getProperty(jobname + ".service_type");
    /*
     * service_type could be: - shop (sells stuff) - crafting (makes stuff) -
     * modifying (repairs or augments existing items) - psychology (adjusts
     * personality) - consulting (provides information at a cost) - teaching
     * (provides a one-time benefit at a cost) - information (doesn't provide
     * any concrete info, just a blurb) - none (provides no relevant service.
     */

    if (output) {
      switch (p.active_stage()) {
      case "start":
        return buildOneTimeTextEvent(job_intro_text, p);
      case "shop":
        String product_type = jobfile.getProperty(jobname + ".product_type");
        String prefix_type = jobfile.getProperty(jobname + ".prefix_type",
            "material");
        return BuildShopEvent(product_type, prefix_type, p);
      case "blurb":
        return buildOneTimeTextEvent(jobfile.getProperty(jobname + ".blurb"), p);
      }
    } else {
      switch (p.active_stage()) {
      case "start":
        if (service_type.equals("shop")) {
          p.set_active_stage("shop");
          return null;
        }
        if (service_type.equals("information")) {
          p.set_active_stage("blurb");
          return null;
        }
        break;
      case "shop":
            out.println("Stage Restart");
        p.stage_restart();
        break;
      case "blurb":
            out.println("Stage Restart");
        p.stage_restart();
        break;
      }
    }
    return null;
  }

  public static GameEvent BuildShopEvent(String product_type,
      String prefix_type, Personality p) {
    GameEvent e = new GameEvent();
    e.type = "shop";
    e.event_text = new Vector<>();
    e.next_event = new Vector<>();

    if (p.shop != null) {
            out.println("p.shop exists.");
      e.event_text = p.shop;
            for (String event_text : e.event_text) {
                e.next_event.add("-1");
            }
    } else {
      e.event_text.add(product_type);

      for (int i = 0; i < 6; i++) {
        e.event_text.add(RandomItem(product_type, prefix_type));
        e.next_event.add("-1");
      }
      p.shop = e.event_text;
    }
    return e;
  }

  // TODO: Finish this!
  public static GameEvent ProcessRegionTalk(Personality p, boolean output) {
    Properties scriptfile = ReadProperties(getProperty("user.dir") + "/maps/" + p.location + ".scriptfile");

    String location_name = toUpperCase(p.location.charAt(0))
        + p.location.substring(1);

    GameEvent e = new GameEvent();
    if (output) {
      if (p.active_stage().equals("start")) {
        e = buildOneTimeTextEvent("Welcome to " + location_name + "!", p);
        return e;
      }
    } else {
      if (p.active_stage().equals("start")) {
        p.stage_restart();
        return null;
      }
    }
    return null;
  }
}
