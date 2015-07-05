package roles;

import java.util.Hashtable;
import java.util.Vector;

public class Personality {

  public String gender;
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
  /* comma-separated list.
   * empty = healthy 
   * fields include:
   * Dead
   * Lost<Limb name>
   * Ill<disease name>
   * Depressed
   * Manic 
   * Traumatized
   * Raging
   * Catatonic
   * Stupor
   * Enslaved 
   * Speechless 
   * */
  
  public String traits;
  /* Behavioral traits of this personality as a comma-separated list.
   * empty= neutral
   * fields include:
   * Aggressive
   * Quiet
   * Serious
   */
  
  public Hashtable<String,Personality> relations;
  /* Relation types:
   * Friend
   * Foe
   * Nemesis
   */

}
