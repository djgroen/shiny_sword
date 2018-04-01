package generators;

import static java.lang.Math.random;

public class WordBuilder {
  public static String Vowel() {
    double x = random();
    if(x<0.8) {
      return pick_random(vowels);
    }
    if(x<0.95) {
      return pick_random(vowels) + pick_random(vowels);
    }
    if(x<0.99) {
      return pick_random(vowels) + pick_random(vowels) + pick_random(vowels);
    }
    return pick_random(special_vowels);
  }
  
  public static String Consonant() {
    double x = random();
    if(x<0.65) {
    return pick_random(consonants);
    }
    if(x<0.95) {
    return pick_random(consonants) + pick_random(second_consonants);
    }
    return pick_random(consonant_combinations);
  }
  
  public static String Name() {
    int len=2;

    while(len < 10) {
      double i = random();
      if(i < (11.0 - ((double) len))/10.0) {
        len += 1;
      } else {
        break;
      }
    }
    
    String name = "";
    boolean last_was_vowel = false;
    
    for(int i=0; i<len; i++) {
      double j = random();
      
      if(i>0) {
        if(last_was_vowel) {
          name += Consonant();
          last_was_vowel = false;
        } else {
          name += Vowel();
          last_was_vowel = true;
        }
        continue;
      }
      
      if(j<0.6) {
        name += Consonant();
        last_was_vowel = false;
      } else {
        name += Vowel();
        last_was_vowel = true;
      }
    }
    
    // Make first letter uppercase
    name = name.substring(0, 1).toUpperCase() + name.substring(1);
    
    return name;
  }
  
  private static String pick_random(String[] a) {
    return a[(int) (random()*((double) a.length))];
  }
  
  /* Vowel list */
  
  static String[] vowels = {"a","e","i","o","u"};
  static String[] consonants = {"b", "c", "d", "f", "g", "h", "j", "k", "l", "m", "n", "p", "q", "r", "s", "t", "v", "w", "x", "y", "z"};
  // note: second consonants should not be used in a row, with the exception of "ll" and "rr"
  static String[] second_consonants = {"h","j","l","r"};
  
  
  // These are rare vowels that contain consonants.
  static String[] special_vowels = {"w", "ij", "y"};
  static String[] consonant_combinations = {"ll", "rr", "sc","sch","ng","ck","sk","bn","cn","km","sm","zm","gn","kn","pn","sn","zn","sp","sq","ks","ls","ts","st","str","sv","cz","dz","sz"};
}
