import graphics.ConvertImage;
import item.Equip;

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
          System.out.println(es.s.name + " " + sp_name + " " + level);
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
      } else if (level > 0) {
        e.spell[e.s.numspells] = new Spell(sp_name, level);
        e.s.numspells++;
        System.out.println("Monster spell: " + e.s.name + " " + sp_name + " "
            + level);
      }

      i++;
    }
    return e;
  }

  public static Entity genCharStats(Entity es, String name, String style, String element,
      int level) {
    EntityStatsBlock e = es.s;
    Properties classfile = Lib_Util.ReadProperties(System
        .getProperty("user.dir") + "/gamefiles/classfile");

    /* One attack animation for all at the moment */
    // String[] temp = {"images/codybattle1.gif","images/codybattle2.gif"};
    // e.addAtkImages(temp);

    e.name = name;
    e.classname = classfile
        .getProperty(style + ".classname","");
    e.style = style;
    e.element = element;
    
    e.level = 1;

    e.faction = 1; // for now, all the characters are on the good side
    int style_id = Integer.parseInt(classfile
        .getProperty(style + ".index"));
    int hp_base = Integer.parseInt(classfile
        .getProperty(style_id + ".hp","24"));
    e.maxhp = hp_base + e.endurance;
    e.curhp = e.maxhp;

    int backstab_base = Integer.parseInt(classfile.getProperty(style_id
        + ".backstab", "115"));
    e.backstab = backstab_base;

    int mindam_base = Integer.parseInt(classfile.getProperty(style_id
        + ".damage", "0"));
    e.mindam = mindam_base + (int) Math.round(e.strength * 0.3);

    int dodge_base = Integer.parseInt(classfile.getProperty(style_id
        + ".dodge", "10"));
    e.dod = dodge_base + e.reflexes;

    int spellres_base = Integer.parseInt(classfile.getProperty(style_id
        + ".spellres", "0"));
    e.spellres = spellres_base + e.presence*2;

    int mp_base = Integer.parseInt(classfile.getProperty(
        style_id + ".mp", "12"));
    if (mp_base > 0) {
      e.maxmp = mp_base + e.willpower;
      e.curmp = e.maxmp;
    }

    /* Add spells! */
    //genSpells(classfile, charclass, es);

    int range = Integer.parseInt(classfile.getProperty(style_id + ".range", "0"));
    e.range = range + 1;

    int att_base = Integer.parseInt(classfile.getProperty(style_id
        + ".attack","85"));
    if (range > 2) {
      e.att = att_base + e.precision - 5;
    } else {
      e.att = att_base + e.strength - 5;
    }

    int move = Integer.parseInt(classfile.getProperty(style_id + ".move","0"));
    e.move = 4 + move + (e.speed) / 3;

    int spot = Integer
        .parseInt(classfile.getProperty(style_id + ".spot", "0"));
    e.spot = spot + e.precision + e.willpower;

    e = AddFeature(e);
    e = AddPower(e);
    
    /* Levelling up to appropriate level */
    for (int i = 1; i < level; i++) {
      es = levelupEntity(es);
    }

    return (es);
  }

  ///TODO: implement these two functions!
  public static EntityStatsBlock AddFeature(EntityStatsBlock e) {
    return e;
  }
  
  public static EntityStatsBlock AddPower(EntityStatsBlock e) {
    return e;
  }
  
  public static Entity giveSpells(Entity e) {

    System.out.println("entity level = " + e.s.level);
    Properties classfile = Lib_Util.ReadProperties(System
        .getProperty("user.dir") + "/gamefiles/classfile");
    genSpells(classfile, e.s.classname, e);

    return e;
  }

  /* Quick Statistics function for fixed monsters */
  public static Entity genMonster(Entity e, String classname, int map_type) {
    // lizardman & cyclops!
    EntityStatsBlock es = e.s;

    Properties mf = Lib_Util.ReadProperties(System.getProperty("user.dir")
        + "/gamefiles/monsterfile");

    if(es.name == null) {
      es.name = classname;
    }
    else if(es.name.equals("")) {
      es.name = classname;
    }
    String name = classname;
    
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
    es.movetype = mf.getProperty(name + ".movetype", "");

    if (es.movetype.length()>0) {
      e.movemanager = new MoveInteractions();  
    }
    int j = 0;

    float hue = (float) Double
        .parseDouble(mf.getProperty(name + ".hue", "0.0"));
    float darken = (float) Double.parseDouble(mf.getProperty(name + ".darken",
        "0.0"));
    if (map_type == 0) { // battle map
      while (j >= 0) {
        String temp = mf.getProperty(name + ".atkimage[" + j + "]");
        if (temp != null) {
          e.addAtkImage(temp);
          e.img_attack[j] = ConvertImage.Lighten(
              -darken,
              ConvertImage.ChangeHue(hue,
                  ConvertImage.toBufferedImage(e.img_attack[j])));

          /* This routine is relatively slow... */
          for (int i = 0; i < 8; i++) {
            e.getSprite().setFrame(
                i,
                ConvertImage.Lighten(-darken / 2.0f,
                    ConvertImage.ChangeHue(hue, e.getSprite().getFrame(i))));
          }
        } else {
          break;
        }
        j++;
      }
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

    return (int) Math.round(i);
  }

  public static Entity levelupEntity(Entity e) {
    EntityStatsBlock es = e.s;
    /* Adjust the experience */
    es.exp -= es.level * 100;
    if (es.exp < 0) {
      es.exp = 0;
    } /* For forced level ups */
    es.level++;

    if (es.classname == null) { // monsters get a basic bonus.
      es.curhp += 3;
      es.maxhp += 3;
      if (es.maxmp > 0) {
        es.curmp += 2;
        es.maxmp += 2;
      }
      es.mindam += 2;
    } else {
      es.addFeatureSlot();
      if(es.level%4 == 0) {
        es.addPowerSlot();
      }
    }

    return e;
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
    int hit_score = (int) (a.att + (10 * hitback) - tile_miss - (Math.random() * 100));
    int dodge = (int) (d.dod - ((hitback * d.dod) / 2.0));

    System.out.println("Hit score: " + hit_score + ", tile miss: " + tile_miss);

    String hit_type = "";

    /* Prefix construction! */
    if (hitback == 1) {
      hit_type = "backstab";
    }

    /* Suffix construction! */
    if (hit_score < 0) {
      hit_type = hit_type + "miss";
    } // Miss
    else if (hit_score < dodge) {
      hit_type = hit_type + "dodge";
    } else if (hit_score > 100 + dodge) {
      hit_type = hit_type + "criticalhit";
    } else {
      hit_type = hit_type + "hit";
    }

    return hit_type;
  }

  /* TODO: implement special damage modifiers */
  public static int genDmg(EntityStatsBlock a, EntityStatsBlock d) {
    int hitback = isBackStab(a, d);

    int armor = d.armor - a.impact;
    if (armor < 0) {
      armor = 0;
    }

    /* Normal damage */
    int damran = (int) (Math.round(Math.random() * ((float) a.damran)));
    int damage = a.mindam - armor + damran;

    int backstabfactor = a.backstab;
    if(backstabfactor < 100) {
      backstabfactor = 100;
    }
    
    
    if (hitback == 1) {
      damage = (int) Math.round((backstabfactor * damage) / 100.0);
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
    int expGained = 1;
    if (type.contains("kill")) {
      expGained = d.level * 49;
    }
    else if (type.contains("hit")) {
      expGained = (int) Math.max(Math.round((d.level * 49.0 * damage) / (d.maxhp)),
          1);
    }
    else if (type.contains("dodge")) {
      expGained = 2;
    }

    if (expGained < 1) {
      expGained = 1;
    }
    
    return expGained;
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

  /*
   * Item handling code
   */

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

  public static void RemoveItem(EntityStatsBlock e, int itemslot) {
    Equip.UnEquipItem(e, itemslot);
    e.item[itemslot] = null;
  }

  /*
   * LAND EFFECT CODE This section is all about land effect, and the definition
   * of the different land types
   */

  private static String TType(int id) {
    return terrain.LandTypes.Name(id);
  }
  
  /* Getters */
  public static int getTileMeleeMiss(int x, int y) {
    return terrain.LandTypes.Cover(TType(Buffer.getCurMap().getLE(x, y)));
  }

  public static int getTileMissileMiss(int x, int y) {
    return terrain.LandTypes.Obscure(TType(Buffer.getCurMap().getLE(x, y)));
  }

  public static int getTileMoveCost(int x, int y) {
    return terrain.LandTypes.MoveCost(TType(Buffer.getCurMap().getLE(x, y)));
  }

  public static String getTileBattleBackground(int x, int y) {
    return "images/"+terrain.LandTypes.Background(TType(Buffer.getCurMap().getLE(x, y)));
  }

  public static String[] getLEList() {
    return terrain.LandTypes.List();
  }

  public static String getLE(int id) // get LE String from the list
  {
    return TType(id);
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
    return terrain.LandTypes.Id(a);
  }
}
