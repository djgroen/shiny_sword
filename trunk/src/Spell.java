import graphics.ConvertImage;
import graphics.LoadImage;

import java.awt.image.*;

import state.EntityStatsBlock;

import java.util.*;

import damage.DamageTypes;

/*
 Spell.java
 (c)1999-2005 SSC Development Team
 Function: Spell Data Structure
 - This file only contains basic functions. Advanced statistics operations are
 performed in Stats.java.
 */

public class Spell {

  public String name, shortname;
  public int mp_cost;
  public int power;
  public int level;
  public int area_size;
  public int range;
  /* Tag for general effect of spell */
  public String effect;
  public boolean offensive;

  /* Graphical / Cinematic specification */
  public Vector<BufferedImage> spellImage = new Vector<BufferedImage>();
  public String animation_type;

  Properties pfile = Lib_Util.ReadProperties(System.getProperty("user.dir")
      + "/gamefiles/powers.txt");

  public BufferedImage lbi(String source) {
    return LoadImage.loadBufferedImage(source);
  }

  public Spell(String name, int level) {
    this.shortname = name;
    this.level = level;

    this.offensive = Boolean.parseBoolean(pfile.getProperty(
        name + ".offensive", "true"));
    this.effect = pfile.getProperty(name + ".effect");
    this.name = name + " level " + level;
    this.power = Integer.parseInt(pfile.getProperty(name + "." + level
        + ".power"));
    this.mp_cost = Integer.parseInt(pfile.getProperty(name + "." + level
        + ".mp_cost"));
    this.range = Integer.parseInt(pfile.getProperty(name + "." + level
        + ".range"));
    this.area_size = Integer.parseInt(pfile.getProperty(name + "." + level
        + ".area_size"));
    String[] spell_images = pfile.getProperty(name + "." + level + ".images", pfile.getProperty(name + ".images","None"))
        .split(",");
    String[] scalings_str = pfile.getProperty(name + "." + level + ".scaling", pfile.getProperty(name + ".scaling","")).split(",");
    int[] sc_int = new int[4];
    if (scalings_str.length == 4) {

      for (int i = 0; i < 4; i++) {
        sc_int[i] = Integer.parseInt(scalings_str[i]);
        this.spellImage.addElement(ConvertImage.scaleImage(
            lbi(spell_images[i]), sc_int[0], sc_int[1], sc_int[2], sc_int[3]));
      }
    } else {
      for (int i = 0; i < spell_images.length; i++) {
        this.spellImage.addElement(lbi(spell_images[i]));
      }
    }
    this.animation_type = pfile.getProperty(name + "." + level
        + ".animation_type", pfile.getProperty(name + ".animation_type","None"));

  }

  public int dealSpellDamage(int power, int base_damage_fraction, int spellres) {
    float range = (100.0f - (float) base_damage_fraction) * 2.0f;
    return (int) (power * ((100.0 - spellres) / 100.0)
        * (base_damage_fraction + Math.random() * range) / 100);
  }

  public Entity doEffect(Entity a, Entity d) {
    EntityStatsBlock ds = d.s;

    int boost = Integer
        .parseInt(a.s.abilities.getOrDefault("Spell Boost", "0"));
    for (int i = 0; i < boost; i++) {
      if (Math.random() < 0.33) {
        power++;
      }
    }

    String land_type = "Plain";

    if (effect.equals("Heal")) {
      ds.curhp += power; // add variables?
      if (ds.curhp > ds.maxhp) {
        ds.curhp = ds.maxhp;
      }
    }
    if (effect.equals("Force Damage")) {
      ds.curhp -= DamageTypes.applyDamage(power, "blast", ds, land_type);
    }
    if (effect.equals("Fire Damage")) {
      ds.curhp -= DamageTypes.applyDamage(
          dealSpellDamage(power, 75, ds.spellres), "fire", ds, land_type);
    }
    if (effect.equals("Lightning Damage")) {
      ds.curhp -= DamageTypes
          .applyDamage(dealSpellDamage(power, 70, ds.spellres), "electricity",
              ds, land_type);
    }
    if (effect.equals("Blast Damage")) {
      ds.curhp -= DamageTypes.applyDamage(
          dealSpellDamage(power, 80, ds.spellres), "blast", ds, land_type);
    }
    if (effect.equals("Drain Damage")) {
      int damage = DamageTypes.applyDamage(
          dealSpellDamage(power, 75, ds.spellres), "drain", ds, land_type);
      ds.curhp -= damage;
      a.s.curhp += damage;
      if (a.s.curhp > a.s.maxhp) {
        a.s.curhp = a.s.maxhp;
      }
    }
    if (ds.curhp < 0) {
      ds.curhp = 0;
    }
    return (d);
  }

}
