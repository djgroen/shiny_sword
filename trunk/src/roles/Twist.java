package roles;

import java.io.FileInputStream;
import java.io.IOException;
import static java.lang.System.out;
import java.util.Properties;
import java.util.Vector;
import static java.util.concurrent.TimeUnit.MINUTES;

public class Twist {
  String target; // other entity or (group?) which is involved in the twist.
  String name; // identifier for the twist.

  String opening_text;
  
  String dilemma_question;
  Vector<String> dilemma_answers; //answers can rely on conditions!
  Vector<String> answer_effects; //code for describing the effects of certain options.
  Vector<String> final_responses; //final response given by the personality.

  /* Read a properties file: DUPLICATED FROM Lib_Util.java */
  private static Properties ReadProperties(String name) {
    Properties p = new Properties();
    try {
      p.load(new FileInputStream(name));
    } catch (IOException e) {
            out
          .println("Error reading properties file! Attempted to read property: "
              + name);
      try {
                MINUTES.sleep(1);
      } catch (InterruptedException e1) {
                out.println("Sleep interrupted");
      }
    }
    return (p);
  }
  
  public Twist(String source_file) {
    Properties p = ReadProperties(source_file);
    target = p.getProperty("target","self");
  }
}

/*
 * Twists are sequences of events that result in a change of personality, a
 * change in relationship. They can also result in historical events.
 * 
 * Over time twists should also be able to begin/end quests and change other
 * entity and environment variables in one way or another.
 */