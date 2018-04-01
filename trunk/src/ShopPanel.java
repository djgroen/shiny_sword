import graphics.LoadImage;
import item.Equip;

import java.awt.*;

import javax.swing.*;

import state.Item;

import java.awt.event.KeyEvent;
import java.util.Vector;

/*
 Shop.java
 (c)1999-2005 SSC Development Team
 uses Items.java  Party.java
 */

public class ShopPanel extends JPanel {

  static int squarePlace = 0;
  static int menuplace = 2;

  static int nextplace = 3;
  static int altnextplace = 3;
  static int lastplace = 3;

  public static int doonce1 = 0;
  public static int doonce2 = 0;

  static int memberPlace = 0;
  static int itemPlace = 1;

  static String buysell = "BUY";
  static String yesno = "Yes";
  static String theTown; // this needs to be brought in as the map name

  static Color squareColor;
  static Font boldFont;
  static Font normalFont;
  static Font smallFont;

  public static Shop the_shop;

  public static Item[] wep;
  public static int itemcount;
  public static String message1;
  public static boolean pleaseEquip = false;

  public static int chosenPrice;

  public static void createShop(String theTown, String type) {
    //original method of constructing shops.
    the_shop = Buffer.getShop(Buffer.findShop(theTown, type));
    menuplace = 2;
  }
  
  public static void createShop(String theTown, Vector<String> type_and_products) {
    //original method of constructing shops.
    the_shop = new Shop(theTown, type_and_products);
    menuplace = 2;
  }
  
  public static void showshop(Graphics g, String theTown, String shoptype) {

    while (doonce2 == 0) {
      squareColor = Color.red;

      boldFont = new Font("Arial", Font.BOLD, 16);
      smallFont = new Font("Arial", Font.BOLD, 16);
      doonce2 = 1;
    }

    if (menuplace == 2) {
      TextPanel.textBox(g, "Merchant::Hi there, what can I do for you?");
      nextplace = 3;
    } else if (menuplace == 3) {
      buyMenu(g, buysell);
      nextplace = 5;// check
      altnextplace = 50;
    } else if (menuplace == 4) {
      TextPanel.textBox(g, "Merchant::Nice doing business with you!");
    } else if (menuplace == 5) {
      TextPanel.textBox(g, "Merchant::What exactly are you interested in?");

      Lib_Image.drawWindow(g, Buffer.screenx-130, Buffer.screeny-80, 120, 70);
      g.setColor(Color.white);
      g.setFont(boldFont);
      String thegold;
      thegold = "" + Buffer.gold + "";
      g.drawString("GOLD", Buffer.screenx-120, Buffer.screeny-50);
      g.drawString(thegold, Buffer.screenx-90, Buffer.screeny-30);

      wepMenu(g, squarePlace, theTown); // theTown needs to have been brought in
                                        // as the mapname

      nextplace = 6;
      lastplace = 3;
    } else if (menuplace == 6) {
      TextPanel.textBox(g, "Merchant::The " + wep[squarePlace].wname + " costs "
          + wep[squarePlace].wprice + " gold, do you want it?");
      yesnoMenu(g, yesno);

      doonce1 = 0;

      nextplace = 10;
      altnextplace = 7;
      lastplace = 7;
    } else if (menuplace == 7) {
      TextPanel.textBox(g, "Merchant::Oh well, you're missing out.");
    } else if (menuplace == 8) {
      // need to check to see if you have enough gold.
      while (doonce1 == 0) {
        if (Buffer.gold >= wep[squarePlace].wprice) {
          // we need to do this just once, it seems to be doing it over and over
          // again.
          // update their gold
          Buffer.gold = ((Buffer.gold) - (wep[squarePlace].wprice));
      
          // give them the weapon
          for(int k=0; k<Buffer.Party.elementAt(memberPlace).s.item.length; k++) {
            if (Buffer.Party.elementAt(memberPlace).s.item[k] == null) {
              Stats.GiveItem(Buffer.Party.elementAt(memberPlace), wep[squarePlace], k);
              if(pleaseEquip) {
                Equip.EquipItem(Buffer.Party.elementAt(memberPlace).s, wep[squarePlace], k);
              }
              break;
            }
          }
          message1 = "Merchant::Great, you'll love it!";
        } else {
          message1 = "Merchant::Uh oh, it seems you don't have enough gold.";
        }
        doonce1 = 1;
      }
      TextPanel.textBox(g, message1);
    } else if (menuplace == 9) { // item chosen - text before member list.
      TextPanel.textBox(g, "Merchant::Who's it for?");
    } else if (menuplace == 10) { // list members to choose who should hold item
      membersMenu(g, memberPlace);
    } else if (menuplace == 11) { // if hands are full
      TextPanel.textBox(g,
          "Merchant::They're carrying too much already!  Let somebody else hold it?");
      yesnoMenu(g, yesno);
    } else if (menuplace == 12) { // else hands not full if equippable
      TextPanel.textBox(g, "Merchant::Want to equip it?");
      yesnoMenu(g, yesno);
    } else if (menuplace == 13) { // else hands not full else - not equippable
      TextPanel.textBox(g, "Merchant::They can't equip it, should they still hold it?");
      yesnoMenu(g, yesno);
    } else if (menuplace == 50) { // sell menu start chit chat
      TextPanel.textBox(g, "Merchant::Whose and which item do you want to sell?");
    } else if (menuplace == 51) {
      membersMenu(g, memberPlace);
    } else if (menuplace == 52) {
      itemMenu(g, itemPlace);
    } else if (menuplace == 53) {
      // GET THE X DETAILS
      Item chosenItem;

      chosenItem = Buffer.Party.elementAt(memberPlace).s.item[itemPlace-1];
      String thechosenItem;
      String thechosenPrice;

      thechosenItem = chosenItem.wcallname;
      chosenPrice = chosenItem.wprice / 2;
      thechosenPrice = "" + chosenPrice + "";

      TextPanel.textBox(g, "Merchant::I'll buy that " + thechosenItem + " for "
          + thechosenPrice + " gold.");
      yesnoMenu(g, yesno);
      doonce1 = 0;
    } else if (menuplace == 54) {
      TextPanel.textBox(g, "Merchant::Oh well.");
    } else if (menuplace == 55) {
      while (doonce1 == 0) {
        // change gold amount
        Buffer.gold = Buffer.gold + chosenPrice;

        // empty item slot from sold item.
        Buffer.Party.elementAt(memberPlace).s.item[itemPlace-1] = null;
        doonce1 = 1;
      }

      TextPanel.textBox(g, "It's a deal.");
    }
  }

  public static void makeBox(Graphics g, int x, int y, int w, int h) {
    Color bg = new Color(0, 36, 128);
    Color brownish = new Color(144, 72, 16);
    Color yellowish = new Color(248, 216, 88);
    g.setColor(bg);
    g.fillRoundRect(x, y, w, h, 4, 4);
    g.setColor(Color.black);
    g.drawRoundRect(x, y, w, h, 4, 4);
    g.setColor(brownish);
    g.drawRoundRect((x + 1), (y + 1), (w - 2), (h - 2), 4, 5);
    g.setColor(yellowish);
    g.drawRoundRect((x + 2), (y + 2), (w - 4), (h - 4), 4, 5);
    g.setColor(Color.white);
    g.drawRoundRect((x + 3), (y + 3), (w - 6), (h - 6), 4, 5);
    g.setColor(brownish);
    g.drawRoundRect((x + 4), (y + 4), (w - 8), (h - 8), 4, 5);
  }

  public static void buyMenu(Graphics g, String selected) {

    Lib_Image.drawWindow(g, 292, 185, 52, 24);
    g.setColor(Color.white);
    g.setFont(boldFont);
    g.drawString(selected, 298, 203);

    Image buyImage;
    Image sellImage;
    Image repairImage;
    Image dealsImage;
    Image interImage;

    if (selected == "BUY") {
      buyImage = LoadImage.getImage("interface\\i_buy1.gif");
      sellImage = LoadImage.getImage("interface\\i_sell2.gif");
    } else {
      buyImage = LoadImage.getImage("interface\\i_buy2.gif");
      sellImage = LoadImage.getImage("interface\\i_sell1.gif");
    }

    repairImage = LoadImage.getImage("interface\\i_repair2.gif");
    dealsImage = LoadImage.getImage("interface\\i_deals2.gif");
    interImage = LoadImage.getImage("interface\\b_menuback.gif");

    g.drawImage(buyImage, 180, 176, null);
    g.drawImage(sellImage, 180, 200, null);
    g.drawImage(repairImage, 156, 188, null);
    g.drawImage(dealsImage, 204, 188, null);
    g.drawImage(interImage, 156, 175, null);

  }

  public static void yesnoMenu(Graphics g, String selected) {

    Lib_Image.drawWindow(g, 230, 153, 50, 20);
    g.setColor(Color.white);
    g.setFont(boldFont);
    g.drawString(selected, 238, 166);

    Image yesImage;
    Image noImage;

    if (selected == "Yes") {
      yesImage = LoadImage.getImage("interface/i_yes1.gif");
      noImage = LoadImage.getImage("interface/i_no2.gif");
    } else {
      yesImage = LoadImage.getImage("interface/i_yes2.gif");
      noImage = LoadImage.getImage("interface/i_no1.gif");
    }

    g.drawImage(yesImage, 160, 150, null);
    g.drawImage(noImage, 190, 150, null);

  }

  public static void wepMenu(Graphics g, int selectedWep, String theTown) {

    Lib_Image.drawWindow(g, 10, 10, Buffer.screenx-20, 80);
    
    itemcount = the_shop.totalitems();

    wep = new Item[itemcount];

    for (int i = 0; i < itemcount; i++) {
      wep[i] = Buffer.findItem(the_shop.product[i]);
    }

    int counter;
    counter = 0;
    int xpos;

    int scroll_increment = Buffer.tilesize + 1;
    
    while (counter < itemcount) {
      xpos = (counter + 1) * scroll_increment;
      Image theimage = item.Construction.createItemImage(wep[counter]);
      g.drawImage(theimage, xpos, 28, null);
      counter++;
    }

    int sx, sy, sw, sh;
    sx = ((selectedWep * scroll_increment) + 46);
    sy = 24;
    sw = 38;
    sh = 54;

    g.setColor(squareColor);
    g.drawRoundRect((sx), (sy), (sw), (sh), 4, 4);
    // g.drawRoundRect((sx+1), (sy+1), (sw-2), (sh-2), 4, 4);

    Lib_Image.drawWindow(g, sx, (sy + 62), 140, 60);
    g.setColor(Color.white);
    g.setFont(boldFont);
    g.drawString(wep[selectedWep].wcallname, (sx + 10), (sy + 84));
    String theprice;
    theprice = "" + wep[selectedWep].wprice + "";
    g.drawString(theprice, (sx + 104), (sy + 114));

  }

  public static int membersMenu(Graphics g, int selectedMemb) {

	int s = 2;  //temporary scaling factor.
	  
    Lib_Image.drawWindow(g, 10*s, 10*s, 64*s, 80*s); // portrait box
    Lib_Image.drawWindow(g, 10*s, 90*s, 64*s, 35*s); // gold? box
    Lib_Image.drawWindow(g, 74*s, 10*s, 276*s, 115*s); // items box
    Lib_Image.drawWindow(g, 10*s, 125*s, 340*s, 105*s); // member list box

    // need a function that changes the portrait as you move
    Image myPortrait = LoadImage.getImage("portraits/a_seolean.gif");
    g.drawImage(myPortrait, 15*s, 15*s, null);

    int ypos;
    g.setColor(Color.white);
    g.setFont(boldFont);

    g.drawString("NAME", 20*s, 138*s);
    if (buysell == "BUY") {
      g.drawString("ATTACK", 95*s, 138*s);
    }

    for (int i = 0; i < Buffer.Party.size(); i++) {
      ypos = (150 + (i * 12))*s;

      if (buysell == "BUY") {
        String thestatchange;
        if (Buffer.Party.elementAt(i).s.weptype.equals(wep[squarePlace].wtype)) {
          thestatchange = "equippable";
        } else {
          thestatchange = "unequippable";
        }
        g.drawString(thestatchange, 95*s, ypos);
      }

      g.drawString(Buffer.Party.elementAt(i).s.name, 20*s, ypos);

    }

    int sx, sy, sw, sh;
    sx = 17*s;
    sy = (142 + (selectedMemb * 12))*s;
    sw = 65*s;
    sh = 12*s;

    g.setColor(squareColor);
    g.drawRoundRect((sx), (sy), (sw), (sh), 4, 4);
    // g.drawRoundRect((sx+1), (sy+1), (sw-2), (sh-2), 6, 6);

    // draw character stats

    g.setColor(Color.white);
    g.drawString(Buffer.Party.elementAt(selectedMemb).s.classname, 80*s, 25*s);
    g.drawString(Buffer.Party.elementAt(selectedMemb).s.name, 140*s, 25*s);

    Item items[] = new Item[Buffer.Party.elementAt(selectedMemb).s.item.length];
    Image itemImage[] = new Image[Buffer.Party.elementAt(selectedMemb).s.item.length];
    
    for(int k=0; k<Buffer.Party.elementAt(selectedMemb).s.item.length; k++) {
      if (Buffer.Party.elementAt(selectedMemb).s.item[k] != null) {
        items[k] = Buffer.findItem(Buffer.Party.elementAt(selectedMemb).s.item[k].wcallname);
        itemImage[k] = LoadImage.getImage(items[k].wimage);
      } else {
        items[k] = null;
      }

    }

    g.setColor(Color.white);
    g.setFont(smallFont);

    if(items[0] != null) {
    g.drawImage(itemImage[0], 140*s, 35*s, null);
    g.drawString(items[0].wname, 205*s, 40*s);
    }
    if(items[1] != null) {
    g.drawImage(itemImage[1], 115*s, 46*s, null);
    g.drawString(items[1].wname, 205*s, 55*s);
    }
    if(items[2] != null) {
    g.drawImage(itemImage[2], 165*s, 46*s, null);
    g.drawString(items[2].wname, 205*s, 70*s);
    }
    if(items[3] != null) {
    g.drawImage(itemImage[3], 140*s, 63*s, null);
    g.drawString(items[3].wname, 205*s, 85*s);
    }
    
    return s; //returns the scaling factor; useful for other drawing functions
  }

  public static void itemMenu(Graphics g, int selectedItem) {

    int scaling_factor = membersMenu(g, memberPlace);

    int sx, sy, sw, sh;
    if (selectedItem == 1) {
      sx = 138*scaling_factor;
      sy = 33*scaling_factor;
    } else if (selectedItem == 2) {
      sx = 113*scaling_factor;
      sy = 44*scaling_factor;
    } else if (selectedItem == 3) {
      sx = 163*scaling_factor;
      sy = 44*scaling_factor;
    } else {
      sx = 138*scaling_factor;
      sy = 61*scaling_factor;
    }

    sw = 19*scaling_factor;
    sh = 27*scaling_factor;

    g.setColor(squareColor);
    g.drawRoundRect((sx), (sy), (sw), (sh), 4, 4);
    g.drawRoundRect((sx+1), (sy+1), (sw-2), (sh-2), 6, 6);

  }

  
  /* Below are the handlers of keyboard input during shopping. */
  
  
  public static void ResolveShoppingAction() {

    // intro -> buy/sell menu
    if (menuplace == 2) {
      menuplace = 3;
    }

    // buy/sell menu -> buy screen or sell screen
    else if (menuplace == 3) {
      if (buysell == "BUY") {
        menuplace = 5;
      } else {
        menuplace = 50;
      }
    }

    // weapon menu
    else if (menuplace == 5) {
      yesno = "Yes";
      menuplace = 6;
    }
    // yes or no for purchase
    else if (menuplace == 6) {
      if (yesno == "Yes") {
        menuplace = 9;
      } else {
        menuplace = 7;
      }
    }
    // oh well you're missing out talk -> weapon menu
    else if (menuplace == 7) {
      menuplace = 5;
    }
    // you'll be happy with it talk ->weapon menu
    else if (menuplace == 8) {
      menuplace = 5;
    }
    // item chosen - text before member list.
    else if (menuplace == 9) {
      menuplace = 10;
    }

    // list members to choose who should hold item
    else if (menuplace == 10) {
      // check if hands are full
      boolean handsFull = true;
      for(int k=0; k<Buffer.Party.elementAt(memberPlace).s.item.length; k++) {
        if(Buffer.Party.elementAt(memberPlace).s.item[k] == null) {
          handsFull = false;
          break;
        }
      }
      if (!handsFull) {
        // if so, then check if it's equippable
        if (Equip.isItemEquipable(Buffer.Party.elementAt(memberPlace).s, wep[squarePlace]))
        {
          yesno = "Yes";
          menuplace = 12;
        } else {
          yesno = "Yes";
          menuplace = 13;
        }
      } else {// no space in this guys inventory, wanna equip it to someone
              // else?
        yesno = "Yes";
        menuplace = 11;
      }
    }

    // Oops your hands are full, anyone else?
    else if (menuplace == 11) {
      if (yesno == "Yes") {
        menuplace = 10;
      } else {
        menuplace = 7;
      }
    }

    // Equip this item?
    else if (menuplace == 12) {
      if (yesno == "Yes") {
        menuplace = 8;
        pleaseEquip = true;
      } else {
        menuplace = 8;
      }
    }

    // else - not equippable -> don't equip but give or reject
    else if (menuplace == 13) {
      if (yesno == "Yes") {
        menuplace = 8;
      } else {
        menuplace = 7;
      }
    }

    // begin sell speech
    else if (menuplace == 50) {
      menuplace = 51;
    }

    // choosing between members
    else if (menuplace == 51) {
      boolean handsEmpty = true;
      for(int k=0; k<Buffer.Party.elementAt(memberPlace).s.item.length; k++) {
        if(Buffer.Party.elementAt(memberPlace).s.item[k] != null) {
          itemPlace = k+1;
          handsEmpty = false;
          break;
        }
      }
      if (!handsEmpty) { // do nothing if the member has no items
        menuplace = 52;
      }
    }

    // choosing between items
    else if (menuplace == 52) {
      yesno = "Yes";
      menuplace = 53;
    }

    // choosing if you want to sell it for that price
    else if (menuplace == 53) {
      if (yesno == "Yes") {
        menuplace = 55;
      } else {
        menuplace = 54;
      }
    }

    // item sold no -> begin sell speech
    else if (menuplace == 54) {
      menuplace = 50;
    }

    // item sold yes -> begin sell speech
    else if (menuplace == 55) {
      menuplace = 50;
    }
  }

  public static void ResolveShopNavigation(KeyEvent e) {
    int key = e.getKeyCode();
    
    // START ELVENS INSERTION MUAHAHAHAAAAA
    if (key == KeyEvent.VK_UP) {

      if (menuplace == 3) {
        buysell = "BUY";
      } else if (menuplace == 10 || menuplace == 51) {
        if (memberPlace <= 0) {
          memberPlace = 0;
        } else {
          memberPlace = memberPlace - 1;
        }
      } else if (menuplace == 52) {
        if (Buffer.Party.elementAt(memberPlace).s.item[0] != null) {
          itemPlace = 1;
        }
      }

    } else if (key == KeyEvent.VK_DOWN) {

      if (menuplace == 3) {
        buysell = "SELL";
      } else if (menuplace == 10 || menuplace == 51) {
        if (memberPlace >= Buffer.Party.size()) {
          memberPlace = Buffer.Party.size() - 1;
        } else {
          memberPlace++;
        }
      } else if (menuplace == 52) {
        if (Buffer.Party.elementAt(memberPlace).s.item[3] != null) {
          itemPlace = 4;
        }
      }

    } else if (key == KeyEvent.VK_LEFT) {

      if (menuplace == 5) {
        if (squarePlace <= 0) {
          squarePlace = 0;
        } else {
          squarePlace = (squarePlace - 1);
        }
      } else if (menuplace == 6 || menuplace == 11 || menuplace == 12
          || menuplace == 13 || menuplace == 53) {
        yesno = "Yes";
      } else if (menuplace == 52) {
        if (Buffer.Party.elementAt(memberPlace).s.item[1] != null) {
          itemPlace = 2;
        }
      }

    } else if (key == KeyEvent.VK_RIGHT) {

      if (menuplace == 5) {
        if (squarePlace >= (itemcount - 1)) {
          squarePlace = (itemcount - 1);
        } else {
          squarePlace = (squarePlace + 1);
        }
      } else if (menuplace == 6 || menuplace == 11 || menuplace == 12
          || menuplace == 13 || menuplace == 53) {
        yesno = "No";
      } else if (menuplace == 52) {
        if (Buffer.Party.elementAt(memberPlace).s.item[2] != null) {
          itemPlace = 3;
        }
      }

    }
    // END ELVENS INSERTION MUAHAHAAAA
  }
}
