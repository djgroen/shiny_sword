package roles;

import static java.lang.Math.random;
import static java.lang.System.out;
import java.util.Hashtable;
import java.util.Properties;
import java.util.Vector;
import static properties.LibProperties.GenerateFilteredList;
import static properties.LibProperties.ReadProperties;
import static random.Gen.range;
import state.EntityStatsBlock;

public class Personality {

  public String next_event;
  public Vector<String> shop = null;

  /*
   * These two vectors are used to track what kind of conversations have been
   * ongoing
   */
  public Vector<String> topics;
  public Vector<String> stages;
  public int active_topic_index = 0; // this is the topic that's currently
                                     // active. Equals to -1 if no specific
                                     // topic is active.

  public String active_topic() {
    return topics.get(active_topic_index);
  }

  public String active_stage() {
    return stages.get(active_topic_index);
  }

  public String stage_done() {
    return stages.set(active_topic_index, "done");
  }

  public String stage_restart() {
    return stages.set(active_topic_index, "restart");
  }

  public String set_active_stage(String s) {
    return stages.set(active_topic_index, s);
  }

  public String name; // obtain this from entity object.
  public String gender;
  public String occupation; // comma-separated list of jobs the character has.
  public String location; // where character currently is.
  public String birthplace; // where character comes from.

  /*
   * "M" for male, "F" for female, "ME" for eunuch, "N" for neutral, "MT" for
   * trans male, "FT" for trans female.
   */

  public Vector<Personality> parents;
  public Vector<Personality> siblings;
  public Vector<Personality> children;
  public Vector<Personality> partners;

  public int prominence = 0;

  public String status;
  /* Missing, Dead, Imprisoned */

  public String health;
  /*
   * comma-separated list. empty = healthy fields include: Dead Lost<Limb name>
   * Ill<disease name> Depressed Manic Traumatized Raging Catatonic Stupor
   * Enslaved Speechless
   */

  public String traits;
  /*
   * Behavioral traits of this personality as a comma-separated list. empty=
   * neutral fields include: Aggressive Quiet Serious
   */

  public Hashtable<String, Personality> relations;

  /*
   * Relation types: Friend Foe Nemesis Employer
   */

  private void AddTopic(String label) {
    this.topics.add(label);
    this.stages.add("start");
  }

  public void GenerateTopics() {
        out.println("Topics generated.");
    this.topics = new Vector<>();
    this.stages = new Vector<>();
    AddTopic("occupation");
    AddTopic("introduction");
    AddTopic("region");

    this.active_topic_index = range(this.topics.size());
  }

  public Personality() {
        out
        .println("ERROR: Calling personality constructor without arguments.");
  }

  public Personality(EntityStatsBlock s, String current_location) {

    this.name = s.name;
    this.location = current_location;

    /* Gender */
    this.gender = "M";
    if (random() >= 0.5) {
      this.gender = "F";
    }

    /* Traits */
    Properties traits = ReadProperties("roles/traits.txt");
    String[] traits_list = (traits.getProperty("traits")).split(",");
    int num_traits = (int) (random() * 4.0);

    String personality_traits = "";
    int[] ts = new int[num_traits];
    // System.out.println(traits_list.length+" "+num_traits);
    for (int i = 0; i < num_traits; i++) {
      int t = (int) random() * traits_list.length;
      boolean duplicate = false;
      for (int j = 0; j < i; j++) {
        if (ts[j] == t) {
          duplicate = true;
        }
      }
      if (!duplicate) {
        ts[i] = t;
        personality_traits = personality_traits + traits_list[t] + ",";
      }
    }
    if (personality_traits.length() > 0) {
      personality_traits.substring(0, personality_traits.length() - 1);
    }
    this.traits = personality_traits;

    /* Health */
    double h = random();
    if (h > 0.9) {
      this.health = "Traumatized";
      if (h > 0.96) {
        this.health = "Depressed";
        if (h > 0.98) {
          this.health = "Speechless";
        }
      }
    }

    /* Occupation */
    Vector<String> occupation_list = GenerateFilteredList(ReadProperties("gamefiles/jobfile.txt"), "", "intro");
    this.occupation = s.occupation;
    if (this.occupation.equals("undefined")) {
      this.occupation = occupation_list.get(range(occupation_list
          .size()));
    }

    /* Location */
    if (current_location == null) {
            out.println("ERROR: Construction personality without a location!");
      current_location = "Personally unknown";
    }

    this.location = current_location;

    /* Regenerate topics after having added various details. */
    this.GenerateTopics();

  }

}
