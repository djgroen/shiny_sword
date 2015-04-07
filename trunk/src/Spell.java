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

public BufferedImage lbi(String source) {
  return LoadImage.loadBufferedImage(source);
}

public Spell(String name, int level) {
  this.shortname = name;
  this.level = level;
  
  if(name.equals("Heal")) {
    this.offensive = false;
    this.effect = "Heal";
    
    this.name = "Heal level "+level;
    
    if(level == 1) { 
      this.power = 12;
      this.range = 1;
      this.area_size = 1;
      this.mp_cost = 3;
      this.spellImage.addElement(lbi("images/spells/heal1.gif"));
      this.animation_type = "Flashing Above";
    }
    if(level == 2) {
      this.power = 15;
      this.range = 2;
      this.area_size = 1;
      this.mp_cost = 5;
      this.spellImage.addElement(lbi("images/spells/heal1.gif"));
      this.animation_type = "Flashing Above";
    }
    if(level == 3) {
      this.power = 30;
      this.range = 2;
      this.area_size = 1;
      this.mp_cost = 9;
      this.spellImage.addElement(lbi("images/spells/heal1.gif"));
      this.animation_type = "Flashing Above";
    }
    if(level == 4) {
      this.power = 60;
      this.range = 3;
      this.area_size = 1;
      this.mp_cost = 16;
      this.spellImage.addElement(lbi("images/spells/heal1.gif"));
      this.animation_type = "Flashing Above";
    }
  }
  
  if(name.equals("Drain")) {
    this.offensive = true;
    this.effect = "Drain Damage";
    
    this.name = "Drain level "+level;
    
    if(level == 1) { 
      this.power = 6;
      this.range = 1;
      this.area_size = 1;
      this.mp_cost = 4;
      this.spellImage.addElement(lbi("images/spells/drain1.png"));
      this.animation_type = "Flashing Above";
    }
  }
  
  if(name.equals("Fireball")) {
    this.offensive = true;
    this.effect = "Fire Damage";
        
    if(level == 1) {
      this.name = "Fireball level 1";
      this.power = 5;
      this.range = 2;
      this.area_size = 1;
      this.mp_cost = 2;
      this.spellImage.addElement(ConvertImage.scaleImage(lbi("images/spells/fireball1.png"),400,400,100,100));
      this.spellImage.addElement(ConvertImage.scaleImage(lbi("images/spells/fireball2.png"),400,400,100,100));
      this.spellImage.addElement(ConvertImage.scaleImage(lbi("images/spells/fireball3.png"),400,400,100,100));
      this.animation_type = "Three-Frame Launch";
    }    
    if(level == 2) {
      this.name = "Fireball level 2";
      this.power = 11;
      this.range = 3;
      this.area_size = 1;
      this.mp_cost = 7;
      this.spellImage.addElement(ConvertImage.scaleImage(lbi("images/spells/fireball1.png"),400,400,150,150));
      this.spellImage.addElement(ConvertImage.scaleImage(lbi("images/spells/fireball2.png"),400,400,150,150));
      this.spellImage.addElement(ConvertImage.scaleImage(lbi("images/spells/fireball3.png"),400,400,150,150));
      this.animation_type = "Three-Frame Launch";
    }    
    if(level == 3) {
      this.name = "Fireball level 3";
      this.power = 16;
      this.range = 3;
      this.area_size = 2;
      this.mp_cost = 12;
      this.spellImage.addElement(ConvertImage.scaleImage(lbi("images/spells/fireball1.png"),400,400,200,200));
      this.spellImage.addElement(ConvertImage.scaleImage(lbi("images/spells/fireball2.png"),400,400,200,200));
      this.spellImage.addElement(ConvertImage.scaleImage(lbi("images/spells/fireball3.png"),400,400,200,200));
      this.animation_type = "Three-Frame Launch";
    }  
    if(level == 4) {
      this.name = "Fireball level 4";
      this.power = 36;
      this.range = 3;
      this.area_size = 2;
      this.mp_cost = 21;
      this.spellImage.addElement(ConvertImage.scaleImage(lbi("images/spells/fireball1.png"),400,400,300,300));
      this.spellImage.addElement(ConvertImage.scaleImage(lbi("images/spells/fireball2.png"),400,400,300,300));
      this.spellImage.addElement(ConvertImage.scaleImage(lbi("images/spells/fireball3.png"),400,400,300,300));
      this.animation_type = "Three-Frame Launch";
    }  
  }

  if(name.equals("Tornado")) {
    this.offensive = true;
    this.effect = "Blast Damage";
        
    this.name = "Tornado level "+level;
    this.power = 2 + level*5;
    this.range = 1 + (level+1)/3;
    this.area_size = 1 + level/2;
    this.mp_cost = 1 + level*level;
    int size = 100 + 30*level;
    this.spellImage.addElement(ConvertImage.scaleImage(lbi("images/spells/silverstorm1.gif"),55,100,size,size));
    this.spellImage.addElement(ConvertImage.scaleImage(lbi("images/spells/silverstorm2.gif"),55,100,size,size));
    this.spellImage.addElement(ConvertImage.scaleImage(lbi("images/spells/silverstorm3.gif"),55,100,size,size));
    this.animation_type = "Three-Frame Launch";
    
  }

  
  if(name.equals("Blaze")) {
    this.offensive = true;
    this.effect = "Fire Damage";
        
    if(level == 1) {
      this.name = "Blaze level 1";
      this.power = 8;
      this.range = 1;
      this.area_size = 1;
      this.mp_cost = 3;
      this.spellImage.addElement(lbi("images/spells/blaze1.gif"));
      this.spellImage.addElement(lbi("images/spells/blaze2.gif"));
      this.animation_type = "Two-Frame Base";
    }
    if(level == 2) {
      this.name = "Blaze level 2";
      this.power = 9;
      this.range = 2;
      this.area_size = 2;
      this.mp_cost = 5;
      this.spellImage.addElement(lbi("images/spells/blaze_lv2_1.gif"));
      this.spellImage.addElement(lbi("images/spells/blaze_lv2_2.gif"));
      this.spellImage.addElement(lbi("images/spells/blaze_lv2_3.gif"));
      this.animation_type = "Three-Frame Base";
    }
    if(level == 3) {
      this.name = "Blaze level 3";
      this.power = 15;
      this.range = 2;
      this.area_size = 3;
      this.mp_cost = 8;
      this.spellImage.addElement(lbi("images/spells/blaze_lv2_1.gif"));
      this.spellImage.addElement(lbi("images/spells/blaze_lv2_2.gif"));
      this.spellImage.addElement(lbi("images/spells/blaze_lv2_3.gif"));
      this.animation_type = "Three-Frame Base";
    }
  }
  
  if(name.equals("Bolt")) {
    this.offensive = true;
    this.effect = "Lightning Damage";
        
    if(level == 1) {
      this.name = "Bolt level 1";
      this.power = 10;
      this.range = 2;
      this.area_size = 2;
      this.mp_cost = 6;
      this.spellImage.addElement(lbi("images/spells/bolt_lv1_1.gif"));
      this.spellImage.addElement(lbi("images/spells/bolt_lv1_2.gif"));
      this.spellImage.addElement(lbi("images/spells/bolt_lv1_3.gif"));
      this.animation_type = "Three-Frame Above";
    }
  }  
}

public int dealSpellDamage(int power, int base_damage_fraction, int spellres) {
  float range = (100.0f - (float) base_damage_fraction) * 2.0f;
  return  (int) (power*((100.0-spellres)/100.0)*(base_damage_fraction+Math.random()*range)/100);
}

public Entity doEffect(Entity a, Entity d)  
{
  EntityStatsBlock ds = d.s;
  
  int boost = Integer.parseInt(a.s.abilities.getOrDefault("Spell Boost", "0"));
  for(int i=0; i<boost; i++) {
    if(Math.random()<0.33) {
      power++;
    }
  }
  
  String land_type = "Plain";
  
  if(effect.equals("Heal")) {
    ds.curhp += power; //add variables?
    if(ds.curhp > ds.maxhp) { ds.curhp = ds.maxhp; }
  }
  if(effect.equals("Force Damage")) {
    ds.curhp -= DamageTypes.applyDamage(power, "blast", ds, land_type);
  }
  if(effect.equals("Fire Damage")) {
    ds.curhp -= DamageTypes.applyDamage(dealSpellDamage(power, 75, ds.spellres), "fire", ds, land_type);
  }
  if(effect.equals("Lightning Damage")) {
    ds.curhp -= DamageTypes.applyDamage(dealSpellDamage(power, 70, ds.spellres), "electricity", ds, land_type);
  }
  if(effect.equals("Blast Damage")) {
    ds.curhp -= DamageTypes.applyDamage(dealSpellDamage(power, 80, ds.spellres), "blast", ds, land_type);
  }
  if(effect.equals("Drain Damage")) {
    int damage = DamageTypes.applyDamage(dealSpellDamage(power, 75, ds.spellres), "drain", ds, land_type);
    ds.curhp -= damage;
    a.s.curhp += damage;
    if(a.s.curhp>a.s.maxhp) { a.s.curhp = a.s.maxhp; }
  }
  if(ds.curhp<0) { ds.curhp = 0; }
  return(d);
  }
  
}
