import graphics.ConvertImage;

import java.util.*;

import state.EntityStatsBlock;
import state.Item;

/*
 Stats.java
 (c)1999-2005 SSC Development Team
 Function: Library of General Statistics Generation Functions.
 Allowed Dependencies: Entity.java
 */

public class Stats {
  public static Entity genSpells(Properties classfile, String charclass,
      Entity es) {
    boolean spells_exist = true;
    int i = 0;
    // System.out.println("name = "+es.s.name+" class = "+es.s.classname+" level = "+es.s.level);

    es.s.numspells = 0;
    while (spells_exist) {
      // spell name
      String sp_name = classfile.getProperty(charclass + ".s" + i + ".name",
          "none");
      if (sp_name.equals("none")) {
        spells_exist = false;
      } else {
        int level = 0;
        for (int j = 1; j < 5; j++) {
          int spell_threshold = Integer.parseInt(classfile.getProperty(
              charclass + ".s" + i + ".lv" + j + ".at", "10000"));
          if (spell_threshold <= es.s.level) {
            level = j;
          }
          // System.out.println("CHECKL "+spell_threshold+" "+es.s.level);
        }
        if (level > 0) {
          es.spell[es.s.numspells] = new Spell(sp_name, level);
          es.s.numspells++;
          System.out.println(es.s.name+" "+sp_name + " " + level);
        }  
      }

      i++;
    }
    return es;
  }

  /* Generates spells for monsters named in the monsterfile */
  public static Entity genMonsterSpells(Properties monsterfile,
      String monstername, Entity e) {
    boolean spells_exist = true;
    int i = 0;
    // System.out.println("name = "+es.s.name+" class = "+es.s.classname+" level = "+es.s.level);

    e.s.numspells = 0;
    while (spells_exist) {
      // spell name
      String sp_name = monsterfile.getProperty(
          monstername + ".s" + i + ".name", "none");
      int level = Integer.parseInt(monsterfile.getProperty(monstername + ".s"
          + i + ".level", "1"));
      if (sp_name.equals("none")) {
        spells_exist = false;
      }
      else if (level > 0) {
        e.spell[e.s.numspells] = new Spell(sp_name, level);
        e.s.numspells++;
        System.out.println("Monster spell: "+e.s.name+" "+sp_name + " " + level);
      }

      i++;
    }
    return e;
  }

  public static Entity genCharStats(Entity es, String name, String charclass,
      int level) {
    EntityStatsBlock e = es.s;
    Properties classfile = Lib_Util.ReadProperties(System
        .getProperty("user.dir") + "/gamefiles/classfile");

    /* One attack animation for all at the moment */
    // String[] temp = {"images/codybattle1.gif","images/codybattle2.gif"};
    // e.addAtkImages(temp);

    e.name = name;
    e.classname = charclass;
    e.level = 1;

    e.faction = 1; // for now, all the characters are on the good side

    int hp_base = Integer.parseInt(classfile
        .getProperty(charclass + ".hp_base"));
    e.maxhp = hp_base + (e.endurance - 5) / 2;
    e.curhp = e.maxhp;

    int backstab_base = Integer.parseInt(classfile.getProperty(charclass
        + ".backstab", "115"));
    e.backstab = backstab_base;

    int mindam_base = Integer.parseInt(classfile.getProperty(charclass
        + ".mindam_base"));
    e.mindam = mindam_base + (int) Math.round((e.strength - 5) * 0.2);

    int dodge_base = Integer.parseInt(classfile.getProperty(charclass
        + ".dodge_base"));
    e.dod = dodge_base + (int) Math.round((e.reflexes - 5) * 0.5);

    int spellres_base = Integer.parseInt(classfile.getProperty(charclass
        + ".spellres_base"));
    e.spellres = Math.max(
        spellres_base + (int) Math.round((e.willpower - 5) * 0.5), 0);

    int mp_base = Integer.parseInt(classfile.getProperty(
        charclass + ".mp_base", "0"));
    if (mp_base > 0) {
      e.maxmp = mp_base + (e.willpower - 5) / 2;
      e.curmp = e.maxmp;
    }

    /* Add spells! */
    genSpells(classfile, charclass, es);

    int range = Integer.parseInt(classfile.getProperty(charclass + ".range"));
    e.range = range;

    int att_base = Integer.parseInt(classfile.getProperty(charclass
        + ".att_base"));
    if (range > 2) {
      e.att = att_base + e.precision - 5;
    } else {
      e.att = att_base + e.strength - 5;
    }

    int move = Integer.parseInt(classfile.getProperty(charclass + ".move"));
    e.move = move + (e.speed - 5) / 4;

    int spot = Integer
        .parseInt(classfile.getProperty(charclass + ".spot", "0"));
    e.spot = spot + e.precision + e.willpower;

    /* Levelling up to appopriate level */
    for (int i = 1; i < level; i++) {
      es = levelupEntity(es);
    }

    return (es);
  }

  public static Entity giveSpells(Entity e) {

    System.out.println("entity level = " + e.s.level);
    Properties classfile = Lib_Util.ReadProperties(System
        .getProperty("user.dir") + "/gamefiles/classfile");
    genSpells(classfile, e.s.classname, e);

    return e;
  }

  /* Quick Statistics function for fixed monsters */
  public static Entity genMonster(Entity e, String name) {
    // lizardman & cyclops!
    EntityStatsBlock es = e.s;

    Properties mf = Lib_Util.ReadProperties(System.getProperty("user.dir")
        + "/gamefiles/monsterfile");

    es.name = name;
    es.faction = 2; // for now all monsters are on the evil side

    es.level = Integer.parseInt(mf.getProperty(name + ".level"));

    es.exp = es.level * 49;

    es.maxhp = Integer.parseInt(mf.getProperty(name + ".hp"));
    es.curhp = es.maxhp;
    es.att = Integer.parseInt(mf.getProperty(name + ".att"));
    es.mindam = Integer.parseInt(mf.getProperty(name + ".mindam"));
    es.damran = Integer.parseInt(mf.getProperty(name + ".damran"));
    es.dod = Integer.parseInt(mf.getProperty(name + ".dodge"));
    es.spellres = Integer.parseInt(mf.getProperty(name + ".spellres"));
    es.maxmp = Integer.parseInt(mf.getProperty(name + ".mp"));
    es.curmp = es.maxmp;
    es.armor = Integer.parseInt(mf.getProperty(name + ".armor"));
    es.range = Integer.parseInt(mf.getProperty(name + ".range"));
    es.move = Integer.parseInt(mf.getProperty(name + ".move"));
    es.ai_style = mf.getProperty(name + ".ai_style", "");

    int j = 0;

    float hue = (float) Double
        .parseDouble(mf.getProperty(name + ".hue", "0.0"));
    float darken = (float) Double
        .parseDouble(mf.getProperty(name + ".darken", "0.0"));
    while (j >= 0) {
      String temp = mf.getProperty(name + ".atkimage[" + j + "]");
      if (temp != null) {
        e.addAtkImage(temp);
        e.img_attack[j] = ConvertImage.Lighten(-darken, ConvertImage.ChangeHue(hue,
            ConvertImage.toBufferedImage(e.img_attack[j])));
        
        /* This routine is relatively slow... */
        for(int i=0; i<8; i++) {
          e.getSprite().setFrame(i, ConvertImage.Lighten(-darken/2.0f, ConvertImage.ChangeHue(hue,e.getSprite().getFrame(i))));
        }
      } else {
        break;
      }
      j++;
    }

    e = genMonsterSpells(mf, name, e);

    return (e);
  }

  public static int genIncrease(double s) {
    double r = (Math.random() * 12.0);
    double i = 0;
    if (r < 1.0) {
      i = s / 20.0;
    } else if (r >= 11.0) {
      i = s / 5.0 + 2.0;
    } else {
      i = (s + r) / 10.0;
    }

    if (i < 0) {
      i = 0;
    }

    return (int) i;
  }

  public static Entity levelupEntity(Entity es) {
    EntityStatsBlock e = es.s;
    /* Adjust the experience */
    e.exp -= e.level * 100;
    if (e.exp < 0) {
      e.exp = 0;
    } /* For forced level ups */
    e.level++;

    if (e.classname == null) { // monsters get a basic bonus.
      e.curhp += 3;
      e.maxhp += 3;
      if (e.maxmp > 0) {
        e.curmp += 2;
        e.maxmp += 2;
      }
      e.mindam += 2;
    } else {

      Properties cf = Lib_Util.ReadProperties(System.getProperty("user.dir")
          + "/gamefiles/classfile");

      int hp_score = Integer
          .parseInt(cf.getProperty(e.classname + ".hp_score"));
      int inc = genIncrease(hp_score + e.endurance - 5);
      e.maxhp += inc;
      e.curhp += inc;

      int att_score = Integer.parseInt(cf.getProperty(e.classname
          + ".att_score"));
      if (e.range > 2) {
        inc = genIncrease(att_score + e.precision - 5);
      } else {
        inc = genIncrease(att_score + e.strength - 5);
      }
      e.att += inc;

      int mindam_score = Integer.parseInt(cf.getProperty(e.classname
          + ".mindam_score"));
      inc = genIncrease(mindam_score + (e.strength - 5) / 5);
      e.mindam += inc;

      int dodge_score = Integer.parseInt(cf.getProperty(e.classname
          + ".dodge_score"));
      inc = genIncrease(dodge_score + e.reflexes - 5);
      e.dod += inc;

      int spellres_score = Integer.parseInt(cf.getProperty(e.classname
          + ".spellres_score"));
      inc = genIncrease(spellres_score + e.willpower - 5);
      e.spellres += inc;

      inc = genIncrease(e.precision + e.willpower);
      e.spot += inc;

      int mp_score = Integer
          .parseInt(cf.getProperty(e.classname + ".mp_score"));
      if (mp_score > 0) {
        inc = genIncrease(mp_score + e.willpower - 5);
        e.maxmp += inc;
        e.curmp += inc;
      }

      giveSpells(es);

    }

    return (es);
  }

  /*
   * Combat calculation code It's nice to have this stuff centrally. Makes it
   * all the easier to edit ;).
   */

  /* TODO: implement fumbles and criticals! */
  public static String checkHit(Entity as, Entity ds, char attack_mode) {
    EntityStatsBlock a = as.s;
    EntityStatsBlock d = ds.s;
    int hitback = isBackStab(a, d);

    int tile_miss = 0;
    if (attack_mode == 'M') {
      tile_miss = getTileMeleeMiss(d.x / Buffer.tilesize, d.y / Buffer.tilesize);
    }
    if (attack_mode == 'R') {
      tile_miss = getTileMissileMiss(d.x / Buffer.tilesize, d.y
          / Buffer.tilesize);
    }

    // Backstab increases the effective attack chance by 5% and halves the dodge
    // chance.
    int hit_score = (int) (a.att + (5 * hitback) - tile_miss - (Math.random() * 100));
    int dodge = (int) (d.dod - ((hitback * d.dod) / 2.0));

    System.out.println("Hit score: " + hit_score + ", tile miss: " + tile_miss);

    String hit_type = "";
    
    /* Prefix construction! */
    if (hitback == 1) {
      hit_type = "backstab";
    }
    
    /* Suffix construction! */
    if (hit_score < 0) {
      hit_type = hit_type+"miss";
    } // Miss
    else if (hit_score < dodge) {
      hit_type = hit_type+"dodge";
    }
    else if (hit_score > 100 + dodge) {
      hit_type = hit_type+"criticalhit";
    }
    else {
      hit_type = hit_type+"hit";
    }
    
    
    return hit_type;
  }

  /* TODO: implement special damage modifiers */
  public static int genDmg(EntityStatsBlock a, EntityStatsBlock d) {
    int hitback = isBackStab(a, d);

    /* Normal damage */
    int damran = (int) (Math.round(Math.random() * ((float) a.damran)));
    int damage = a.mindam - d.armor + damran;

    if (hitback == 1) {
      damage = (int) Math.round((a.backstab * damage) / 100.0);
    }

    if (damage < 1) {
      damage = 1;
    }

    // System.out.println(hitback +" "+damage+" "+damran+" "+d.armor);

    return damage;
  }

  /* Check if attack is a backstab, return 1 if true */
  public static int isBackStab(EntityStatsBlock a, EntityStatsBlock d) {
    int face = d.f / 2; /* 0 = up, 1 = right, 2 = down, 3 = left */

    if ((a.y > d.y && face == 0) || (a.x < d.x && face == 1)
        || (a.y < d.y && face == 2) || (a.x > d.x && face == 3)) {
      return (1);
    }

    return (0);
  }

  /* Calculate exp gained for appopriate attack */
  public static int calcExp(EntityStatsBlock d, int damage, String type) {
    if (type.contains("kill")) {
      return d.level * 49;
    }
    if (type.contains("hit")) {
      return (int) Math.max(Math.round((d.level * 49.0 * damage) / (d.maxhp)),
          1);
    }
    if (type.contains("dodge")) {
      return 2;
    }
    return 1;
  }
  
  /* Calculate exp gained for appropriate kill */
  public static int calcGold(EntityStatsBlock d) {
    return d.level;
  }

  public static boolean checkLevelUp(EntityStatsBlock e) {
    if (e.exp >= e.level * 100) {
      return (true);
    }
    return (false);
  }

  /* Item handling code 
   * 
   * */
  
  public static void GiveItem(Entity e, Item i, int itemslot) {
    e.s.item[itemslot] = i;
  }

  /* Item handling code */
  public static boolean GiveItem(Entity e, Item i) {
    for (int j = 0; j < e.s.item.length; j++) {
      if (e.s.item[j] == null) {
        e.s.item[j] = i;
        return true;
      }
    }
    return false;
  }

  /* Equip Item Code */
  
  public static void applyItemEquipEffects(EntityStatsBlock e, Item i, int multiplier) {
    e.damran += i.damage*multiplier;
    e.range += i.range*multiplier;
    e.dod += i.getAbility("Parry")*multiplier;
    e.backstab += i.getAbility("Backstab")*multiplier;
    e.armor += i.getAbility("Armor")*multiplier;
    e.spellres += i.getAbility("Spell Resistance")*multiplier;
  }
  
  public static boolean isItemEquipable(EntityStatsBlock es, Item i) {
    /* Current system:
     * weptype on Entities is excluding (e.g. "Sword,2Handed" means only 2Handed Swords. 
     * wtype on Items is *including*, e.g. "Sword,2Handed" means it qualifies both for 
     * characters with weptype "Sword" and characters with weptype "2Handed". 
     * */
    String[] types = es.weptype.split(",");
    for(int j=0; j<types.length; j++) {
      if(!i.wtype.contains(types[j])) {
        return false;
      }
    }
    return true;
  }
  
  public static void EquipItem(EntityStatsBlock e, Item i, int itemslot) {
    applyItemEquipEffects(e, i, 1);

    for (int k = 0; k < e.item.length; k++) {
      if (e.equipped[k]) {
        if (e.item[k].wtype.equals(i.wtype)) {
          UnEquipItem(e, k);
          // System.out.println(e.item[k].wtype
        }
      }
    }

    e.equipped[itemslot] = true;
    System.out.println("Handed out a " + i.wname + " and equipped it in slot "
        + itemslot);
    System.out.println("Items are now: " + e.item[0] + ", " + e.item[1] + ", "
        + e.item[2] + ", " + e.item[3] + ", ");
  }

  public static void UnEquipItem(EntityStatsBlock e, int itemslot) {
    if (e.equipped[itemslot]) {
      e.equipped[itemslot] = false;
      Item i = e.item[itemslot];
      applyItemEquipEffects(e, i, -1);
      System.out.println("Unequipped the item in slot " + itemslot
          + " with name " + i.wname);
    }
  }

  public static void RemoveItem(EntityStatsBlock e, int itemslot) {
    UnEquipItem(e, itemslot);
    e.item[itemslot] = null;
  }

  
  
  /*
   * LAND EFFECT CODE This section is all about land effect, and the definition
   * of the different land types
   */

  private static String[] LEList = { "Plain", "Forest", "Hills", "Road",
      "Desert", "Solid", "Ruins", "Mountain", "Roof", "Water", "Bridge",
      "Indoor", "IndoorRough", "IndoorObs", "IndoorWall", "Wall", "Block",
      "Sticky", "Mud" };
  /* TODO: make this part editable! */
  private static String[] LEBGs = { "images/BGplains.png",
      "images/BGforest.png", "images/BGhill.png", "images/BGroad.png",
      "images/BGhill.png", "images/BGwall.png", "images/BGruins.png",
      "images/BGmountain.png", "images/BGplains.png", "images/BGriver.png",
      "images/BGplains.png", "images/BGindoor.png", "images/BGindoor.png",
      "images/BGindoor.png", "images/BGindoor.png", "images/BGwall.png",
      "images/BGwall.png", "images/BGindoor.png", "images/BGhill.png" };
  private static int[] LEMeleeMiss = { 0, 5, 10, -5, 10, 0, 0, 20, 20, 5, 5, 0,
      5, 10, 30, 30, 20, -10, 25 };
  private static int[] LEMissileMiss = { 0, 15, 5, 0, 5, 0, 10, 20, 20, 50, 5,
      -10, 0, 20, 0, 0, 50, -10, 75 };
  private static int[] LandMoveCost = { 11, 13, 18, 10, 18, 1000, 13, 25, 20,
      30, 13, 10, 15, 25, 100, 100, 10, 20, 40 };

  /* Getters */
  public static int getTileMeleeMiss(int x, int y) {
    return (LEMeleeMiss[Buffer.getCurMap().getLE(x, y)]);
  }

  public static int getTileMissileMiss(int x, int y) {
    return (LEMissileMiss[Buffer.getCurMap().getLE(x, y)]);
  }

  public static int getTileMoveCost(int x, int y) {
    return (LandMoveCost[Buffer.getCurMap().getLE(x, y)]);
  }

  public static String getTileBattleBackground(int x, int y) {
    return (LEBGs[Buffer.getCurMap().getLE(x, y)]);
  }

  public static String[] getLEList() {
    return (LEList);
  }

  public static String getLE(int a) // get LE String from the list
  {
    return (LEList[a]);
  }

  public static String getTileLE(int x, int y) {
    if (x < Buffer.getCurMap().getWidth() && y < Buffer.getCurMap().getHeight()) {
      return (getLE(Buffer.getCurMap().getLE(x, y)));
    } else {
      System.out.println("Error: the coordinates (" + x + "," + y
          + ") given to Stats.getTileLE are outside the map boundaries ("
          + Buffer.getCurMap().getWidth() + "x"
          + Buffer.getCurMap().getHeight() + ").");
      return ("Plain");
    }
  }

  public static int getLE(String a) {
    int i = 0;
    while (i < LEList.length) {
      if (a.equals(LEList[i])) {
        return (i);
      }
      i++;
    }
    return (0);
  }
}
