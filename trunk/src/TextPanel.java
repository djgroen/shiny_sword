import java.awt.*;
import static java.lang.System.out;
import java.util.Vector;
import static parsing.StringExtraction.splitLines;

public class TextPanel {
  
  public static void textBox(Graphics g, String a, String b, String c) {
    g.setFont(italictxt);
    
    int xw = ScrW();
    int yw = ScrH();
    
        drawWindow(g, 4, yw-104, xw-8, 100);
    g.setColor(new Color(255, 255, 192));
    g.drawString(a, 10, yw-76);
    g.drawString(b, 10, yw-46);
    g.drawString(c, 10, yw-16);
  }
  
  public static void bigTextBox(Graphics g, String a) {
    g.setFont(tinytxt);
	    
    int xw = ScrW();
    int yw = ScrH();
       
        drawWindow(g, 10, 10, xw-20, yw-20);
    g.setColor(new Color(255, 255, 192));
    int textx = 20;
    int texty = 20;
    for (String line : a.split("\n")) {
      g.drawString(line, textx, texty += g.getFontMetrics().getHeight());
    }
  }
  
  public static void choiceBox(Graphics g, int len, int choice, String a) {
    g.setFont(smalltxt);
    
    int xw = ScrW();
    int yw = ScrH();
    int offset = (choice-1)*40;
    
        drawWindow(g, 4, 4+offset, xw-8, 36); 
    g.setColor(new Color(255, 255, 64));
    g.drawString(choice +"). "+a, 10, 28+offset);
  }
  
  /* Self splitting string TextBox */
  public static void textBox(Graphics g, String source) {
    g.setFont(italictxt);
    int xwidth = screenx - 20; 
    //No Buffer.ScrW() here because the fonts get scaled by the Scale Ratio as well!
    //Buffer.screenx is the base size, before scaling is done.

    String[] texts = source.split("::", 2);
    source = texts[texts.length - 1];
    //System.out.println(texts[0]+" "+texts.length);
    if (texts.length > 1) {
            drawPortrait(g, texts[0]);
    }
    
    FontMetrics gfm = g.getFontMetrics();
    
    if (source == null) {
            out.println("Error: empty String in textBox!");
    } else {
      Vector<String> a = splitLines(gfm, source, xwidth);
      if(a.size() > 2) {
                textBox(g, a.get(0), a.get(1), a.get(2));
      } else if (a.size() == 2) {
                textBox(g, a.get(0), a.get(1), "");
      } else if (a.size() == 1) {
                textBox(g, a.get(0), "", "");
      }
    }

  }

  public static void showPromptChoices(Graphics g) {
    int len = dtext.size();
    for(int i=1; i<len; i++) { //element 0 is entity response text!
      choiceBox(g,len,i,dtext.elementAt(i));
    }
  }

}
