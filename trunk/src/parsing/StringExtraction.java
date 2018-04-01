package parsing;

import java.awt.FontMetrics;
import static java.lang.Math.random;
import static java.lang.System.out;
import java.util.Vector;

public class StringExtraction {
  public static String getCharName(String text) {
    if(text.contains(":")) {
      return text.split(":")[0];
    }
    return "";
  }
  
  /* TODO: make usable for more than 3 lines. 
   * TODO: do once, not repeatedly at every render? */
  public static Vector<String> splitLines(FontMetrics f, String source, int width) {
    Vector<String> out_text = new Vector<>();
    String a, b, c;
    a = "";
    b = "";
    c = "";

    int mode = 0;
    int cur_text_len = 0;
    String chunks[] = source.split("\\s");
        for (String chunk : chunks) {
            cur_text_len = f.stringWidth(chunk);
            if (f.stringWidth(a+" ") + cur_text_len < width && mode == 0) {
                //System.out.println("A:"+chunks[i]+" "+cur_text_len+" "+width+" "+Buffer.screenx);
                a += chunk + " ";
            } else if (f.stringWidth(b+" ") + cur_text_len < width && mode < 2) {
                //System.out.println("B:"+chunks[i]+" "+cur_text_len+" "+width);
                b += chunk + " ";
                mode = 1;
            } else if (f.stringWidth(c+" ") + cur_text_len < width) {
                //System.out.println("C:"+chunks[i]+" "+cur_text_len+" "+width);
                c += chunk + " ";
                mode = 2;
            } else {
                out.println("ERROR: TextBox String is too long and got truncated!");
            }
        }
    out_text.add(a);
    out_text.add(b);
    out_text.add(c);
    return out_text;
  }

  public static String PickOne(String property) {
    String[] tokens = property.split(",");
    int selected = (int) (random() * ((double) tokens.length));
    return tokens[selected];
  }
}
