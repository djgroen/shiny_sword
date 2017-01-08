package mathequations;

import java.io.Serializable;

/* self averaging double.
 * Allows to create moving averages while collecting data on the fly.
 * Stability of the number can be preserved at the expense of accuracy
 * by limiting the rate_of_change (which is a value relative to the size
 * of the number.
 */

public class SAdouble implements Serializable{
  private double value;
  private double weight;
  private double rate_of_change;
  
  public SAdouble(double initial) {
    value = initial;
    rate_of_change = -1.0;
    weight = 0;
  }
  
  public SAdouble(double initial, double rof) {
    value = initial;
    rate_of_change = rof;
    weight = 0;
  }
 
  public double add(double num) {
    double new_value = (value*weight + num)/(weight+1);
    
    if(rate_of_change < 0.0) {
      //do nothing
    }
    else if((new_value / value) / ((new_value+value)/2) > 1.0 + rate_of_change) {
      new_value = value * (1.0 + rate_of_change);
    }
    else if(((value / new_value) / ((new_value+value)/2) > 1.0 + rate_of_change)) {
      new_value = value * (1.0/(1.0 + rate_of_change));
    }
    else {
      //do nothing
    }
    
    value = new_value;
    return value;
  }
  
  public void set_weight(double num) {
    weight = num;
  }
  
  public void set_rate_of_change(double num) {
    rate_of_change = num;
  }
  
  public double get() {
    return value;
  }
  
  public double get_weight() {
    return weight;
  }
  
  public double get_rate_of_change() {
    return rate_of_change;
  }
}
