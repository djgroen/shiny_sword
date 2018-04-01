package state;

import java.io.Serializable;
import java.util.Hashtable;
import java.util.Vector;

public class EntityStatsBlock implements Serializable{
  public String name, classname, style, element;
  
  /* Roleplay stats */
  public String occupation; //if the character has a job, it's mentioned here.
  
  public int numspells = 0;

  public int x; //x location in pixels
  public int y; //y location in pixels
  public int f; //frame

  public int curhp, maxhp;     /* Hit Points   (1+)  */
  public int curmp, maxmp;     /* Magic Points (0+)  */

  public int level, exp;       /* Level & Experience */

  public int att;    /* Base hit %   (0+) */
  public int dod;    /* Base dodge % (0+) */
  public int range;  /* Attack Range (1+)*/
  public int spellres; /* Spell resistance */

  public int mindam; /* Total min damage   (1+) */
  public int damran; /* Total damage range (0+) */
  public int armor;  /* Damage reduction   (0+) */
  
  public int impact; /* Total impact (reduces opponents armor), */
  /* base always 0, but items can increase it. */

  /* Talents: all rated from 1-10 */
  public int strength;
  public int precision;
  public int reflexes;
  public int endurance;
  public int speed;
  public int willpower;
  public int presence;

  /* Skills: */
  public int spot;  
  
  /*Items*/
  public Item[] item = new Item[4];
  public boolean[] equipped = new boolean[4];

  public String weptype;

  /* Determines if the Entity interacts with adjacent players */
  public boolean responsive;
  public String resptext; //text spoken as response
  public String battleevent; //response event in battle
  
  /* A.I. related variables */
  public boolean ai;
  public String ai_style;
  public String movetype = "";

  public int backstab; /* Backstab damage multiplier (in %) */
  /*
   * 110% should be normal
   * 120%+ is cool for special classes :)
   */

  public int move; /* Movement  (0-10) */
  public int faction; /* Allegiance */
  /* 0  = neutral
   * 1  = player
   * 2  = enemy
   * 3+ = other groups?
   */
  
  
  public Hashtable<String,Integer> status = new Hashtable<String,Integer>();
  
  public Hashtable<String,String> abilities = new Hashtable<String,String>();

  public Vector<String> features = new Vector<String>();
  public Vector<String> powers = new Vector<String>();
  
  public void addFeatureSlot() {
    // TODO Auto-generated method stub
    features.add("");
  }
  
  public void addPowerSlot() {
    // TODO Auto-generated method stub
    powers.add("");
  }

}
