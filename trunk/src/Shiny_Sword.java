import static interface_elements.Notification.Add;
import static item.Construction.initItemFile;
import java.awt.*;
import static java.awt.Font.*;
import static java.lang.System.out;
import javax.swing.*;

/*
 Shiny_Sword.java
 (c)1999-2008 SSC Development Team
 Functions:
 -Initializing the game. Main program.
 Allowed Dependencies: Any
 */

class Shiny_Sword {

  public static void main(String args[]) {

        Add("Welcome to The Shiny Sword.");
    
        out.println("Starting Shiny_Sword: The Dark Dimension...");

    // Set in-game fonts
        tinyboldtxt = new Font("Monospaced", BOLD, 14);
        smalltxt = new Font("Dialog", PLAIN, 16);
        smallfixedtxt = new Font("Monospaced", BOLD, 16);
        normaltxt = new Font("Dialog", PLAIN, 20);
        italictxt = new Font("Dialog", ITALIC, 24);

    // add trivial images
        setObsImage(new ImageIcon("interface/tile_obstructed.gif")
        .getImage()); // temp
        setFlashImage(new ImageIcon("interface/flashtile_1.png").getImage(),
        new ImageIcon("interface/flashtile_2.png").getImage());
        setAtkRangeImage(
        new ImageIcon("interface/atkrangetile_1.png").getImage(),
        new ImageIcon("interface/atkrangetile_2.png").getImage());

        out.println("Loading settings.cfg...");

        configInit();

        out.println("Initializing tiles & map array.");

    // Lib_Util.loadMap("start");

        out.println("Initializing sound.");

        out.println("Launching interface. Happy playing!");

        firstPlayer();

    /* Initializing Jukebox */
    // int type = Lib_Util.initScriptFile("maps\\start.scriptfile");
    // Buffer.map_type = type;
        map_type = 0;
        currentMusic = "music/grotto1.mid";
        Init();
    
        out.println("Parsing your eventfile. . .");
        initGameEventFile();
        initOrganisationFile();
    
        out.println("Parsing your itemfile and trapfile. . .");
        initItemFile();
        initTraps();

        out.println("Parsing your shopfile. . .");
        initShopFile();

        out.println("Parsing your partyfile. . .");
        initPartyFile();

        initMap(3, new JFrame(), "intro");

    // BattleFrame main = new BattleFrame(Buffer.getCurMap());
    // main.setTitle("Shiny Sword");
    // main.setSize(365, 265);
    // main.setSize((int)(360*Buffer.ScaleRatio+5),
    // (int)(240*Buffer.ScaleRatio+25));
    // main.setResizable(false);
    // main.setVisible(true);

    // JukeBox.PlayWalkTune();
  }
}
