package state;

import java.io.*;

public class Organisation implements Serializable {
  public int rank = 0; //ranking of player in organisation.
  public String name;
  
  public Organisation(String name) {
    this.name = name;
  }
}
