import event.GameEvent;
import static generators.DialogueBuilder.GenerateDialogueEvent;
import static graphics.LoadImage.getImage;
import static graphics.LoadImage.loadBufferedImage;
import java.awt.Image;
import static java.lang.System.out;
import roles.Personality;
import state.EntityStatsBlock;

/*
 Entity.java
 (c)1999-2008 SSC Development Team
 Function: Storing Entity Statistics
 - This file only contains basic functions. Advanced statistics operations are
 performed in Stats.java.
 Allowed Dependencies: Sprite.java, Spell.java
 */

public class Entity {
  private Sprite sprite;
  public EntityStatsBlock s;
  public Personality p;
  public MoveInteractions movemanager; // object to manage automated movement on overland map.

  public Sprite getSprite() {
    return sprite;
  }

  public void setSprite(Sprite a) {
    sprite = a;
  }

  /* TODO: Arrange proper permissions here */
  public Image[] img_attack;
  public Image portrait;
  public Spell[] spell = new Spell[8];
  public GameEvent interactevent; // response event in walkmaps for non-simple
                                  // interactions.

  public void addAtkImages(String[] imgs) {
    img_attack = new Image[imgs.length];

    for (int i = 0; i < imgs.length; i++) {
      img_attack[i] = getImage(imgs[i]);
    }

  }

  public void loadStatsBlock(EntityStatsBlock es) {
    this.s = es;
  }

  /*
   * Creates a new array, copies the existing array of attack images and appends
   * a single image to it
   */
  public void addAtkImage(String img) {
    Image[] temp;

    if (img_attack != null) {
      temp = new Image[img_attack.length + 1];
      for (int i = 0; i < temp.length - 1; i++) {
        temp[i] = img_attack[i];
      }
    } else {
      temp = new Image[1];
    }

        out.println(img);
    temp[temp.length - 1] = loadBufferedImage(img);
    this.img_attack = temp;
    // System.out.println(this.name+": "+temp.length+" :"+img+":");
  }

  public void loadEvent(String eventname) {
    if (eventname.equals("personality")) { //(this.p != null) {
      this.interactevent = GenerateDialogueEvent(this.p);
            out.println("Load event based on personality.");
      /* Not guaranteed to load an event. It may generate a null event once to finish a conversation. */
    } else {
      try {
        this.interactevent = findEvent(eventname);
      } catch (ArrayIndexOutOfBoundsException e) {
                out
            .println("Critical error: Could not find event: " + eventname);
      }
    }
  }

  public Entity(Sprite a) {
    this.s = new EntityStatsBlock();
    this.sprite = a;
    this.s.backstab = 110;
    this.s.range = 1;
    this.s.responsive = false;
  }

  public Entity(Sprite a, int tilex, int tiley) {
    this.s = new EntityStatsBlock();
    this.sprite = a;
    this.s.x = tilex * tilesize;
    this.s.y = tiley * tilesize;
    this.s.f = 4;
    this.s.faction = 1;
    this.s.range = 1;
    this.s.backstab = 110;
    this.s.responsive = false;
  }
}
