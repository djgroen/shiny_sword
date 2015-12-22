import java.io.*;
import java.util.*;
import java.applet.*;
import java.awt.*;
import java.awt.event.*;

/*
 Shop1.java
 (c)1999-2005 SSC Development Team
 uses Items.java  Shop.java
 */

public class Shop {
  String shopformap;
  String shoptype;
  String[] product;

  public void addProducts(int thelength) {
    product = new String[thelength];
  }

  public int totalitems() {
    return product.length;
  }
  
  public Shop(String townName, Vector<String> type_and_products) {
    this.product = new String[type_and_products.size() - 1];
    this.shoptype = type_and_products.get(0);
    
    for(int i=1; i<type_and_products.size(); i++) {
      product[i-1] = type_and_products.get(i);
    }
  }
  
  public Shop() {
    //empty default constructor.
  }
} // end of class Shops
