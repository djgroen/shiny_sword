package speech;

import java.util.Vector;

public class SpeechFactory {

  public static String Choose(Vector<String> s) {
    int choice = (int) (Math.random()*s.size());
    //System.out.println(s.elementAt(choice));
    return s.elementAt(choice);
  }
  
  public static String speechEncourage(int[] p) {
    Vector<String> s = new Vector<String>();
    
    s.addElement("Go for it!");
    s.addElement("Of course! Do it!");
    
    return Choose(s);
  }
  
  public static String speechDiscourage(int[] p) {
    Vector<String> s = new Vector<String>();
    
    s.addElement("Don't do it!");
    s.addElement("I don't think that's a good idea.");
    
    return Choose(s);
  }
  
  public static String speechNo(int[] p) {
    Vector<String> s = new Vector<String>();
    
    if(p[1]>200) { s.addElement("No, thank you."); }
    if(p[1]<800) { s.addElement("No."); }
    if(p[1]>200 && p[1]<800) { s.addElement("No please."); }
    if(p[1]>700) { s.addElement("No, but thanks for asking!"); }
    if(p[1]<300) { s.addElement("Phark no!"); }
    if(p[1]<200) { s.addElement("No you cock!"); }
    if(p[5]>650) { s.addElement("Oh my dear Gods, no!"); }
    
    return Choose(s);
  }
  
  public static String speechYes(int[] p) {
    Vector<String> s = new Vector<String>();
    
    if(p[1]>200) { s.addElement("Yes, thank you."); }
    if(p[1]<800) { s.addElement("Yes."); }
    if(p[1]>200 && p[1]<800) { s.addElement("Yes please."); }
    if(p[1]>700) { s.addElement("I'd be delighted!"); }
    if(p[1]<300) { s.addElement("Phark yes!"); }
    if(p[1]<200) { s.addElement("Sure whatever.."); }
    if(p[5]>650) { s.addElement("If the Gods will it."); }
    
    return Choose(s);    
  }
  
  public static String speechILikeHim(int[] p) {
    Vector<String> s = new Vector<String>();
    
    s.addElement("He's a good guy.");
    s.addElement("I do like him.");
    if(p[3]<450) { s.addElement("He's allright."); }
    if(p[1]>650) { s.addElement("He's awesome."); }
    if(p[1]<400) { s.addElement("He's not as dreadful as the others."); }
    
    return Choose(s);
  }
  
  public static String speechILoveHim(int[] p) {
    Vector<String> s = new Vector<String>();
    
    s.addElement("He's a great guy!");
    s.addElement("I really like him, actually.");
    if(p[3]<450) { s.addElement("Very chill guy."); }
    if(p[1]>650) { s.addElement("A brilliant man!"); }
    if(p[1]<400) { s.addElement("He's the cream of the crap!"); }
    
    return Choose(s);
  }
  
  public static String speechIDontLikeHim(int[] p) {
    Vector<String> s = new Vector<String>();
    
    s.addElement("I'm not too fond of that guy.");
    s.addElement("I don't really like him.");
    if(p[3]<450) { s.addElement("I guess I've seen nicer people."); }
    if(p[1]>650) { s.addElement("I guess some people may like him?"); }
    if(p[1]<400) { s.addElement("I don't care about him."); }
    
    return Choose(s);
  }
  
  public static String speechIHateHim(int[] p) {
    Vector<String> s = new Vector<String>();
    
    s.addElement("I'm not too fond at all of that guy.");
    s.addElement("I hate him.");
    if(p[3]<450) { s.addElement("I guess I've seen nicer people."); }
    if(p[1]>650) { s.addElement("I guess some people may like him?"); }
    if(p[1]<400) { s.addElement("I don't care about him."); }
    
    return Choose(s);
  }
  
  public static String speechDislikeHi(int[] p) {
    Vector<String> s = new Vector<String>();
    s.add("Get lost.");
    s.add("I'm not talking to you.");
    s.add("Go bother someone else.");
    
    return Choose(s);
  }
  
  public static String speechBye(int[] p) {
    Vector<String> s = new Vector<String>();
    
    s.add("Bye.");
    s.add("I have to go now. See you later");
    s.add("Goodbye.");
    if(p[1]>500) { s.addElement("See you soon!"); }
    if(p[1]>600) { s.addElement("Later."); }
    if(p[1]<400) { s.addElement("So long..."); }
    if(p[4]>550) { s.addElement("Buh-bye!"); }
    if(p[3]>600) { s.add("Bye..."); }
    if(p[4]<350 || p[1]<350) { s.add("Bye (loser)."); }
    
    return Choose(s);
  }
  
  public static String speechHi(int[] p) {
    Vector<String> s = new Vector<String>();
    
    s.add("Hi there.");
    s.add("It's good to see you.");
    s.add("Hello there.");
    s.add("Greetings.");
    s.add("Heya.");
    if(p[1]>500) { s.addElement("Greetings!"); }
    if(p[1]>600) { s.addElement("Oh hi, it's you!"); }
    if(p[1]<400) { s.addElement("Oh, it's you..."); }
    if(p[4]>550) { s.addElement("Howdidoo!"); }
    if(p[3]>600) { s.add("Hey..."); }
    if(p[4]<350 || p[1]<350) { s.add("(not him again...)...oh hey!"); }
    
    return Choose(s);
  }
  
  public static String speechHiAgain(int[] p) {
    Vector<String> s = new Vector<String>();
    
    s.add("Hi again.");
    s.add("It's good to see you again.");
    s.add("Welcome back.");
    s.add("Heya again.");
    if(p[1]>550) { s.addElement("Oh great, you returned!"); }
    if(p[1]>600) { s.addElement("Oh hi, it's you again!"); }
    if(p[1]<400) { s.addElement("Oh, it's you again..."); }
    if(p[3]>600) { s.add("Hey again..."); }
    if(p[4]<350 || p[1]<350) { s.add("(not him again...)...oh hey!"); }
    
    return Choose(s);
  }
  
  public static String speechTooBad(int[] p) {
    Vector<String> s = new Vector<String>();
    
    s.add("That's too bad.");
    s.add("Fair enough");
    if(p[1]>550) { s.add("No worries."); }
    if(p[1]<450) { s.add("That's a shame."); }
    if(p[2]<400) { s.add("As I expected..."); }
    
    return Choose(s);
    }
  
  public static String speechTripleDot(int[] p) {
    Vector<String> s = new Vector<String>();
    
    s.addElement("Oh, I see.");
    s.addElement("...");
    s.addElement("Oh, okay...");
    if(p[1]>550) { s.addElement("Interesting..."); }
    if(p[1]<400) { s.addElement("Hmpf..."); }
    if(p[3]>700) { s.addElement("(mutters some genitalia-related word under his breath)"); }
    
    return Choose(s);
  }
  
  public static String speechTellAbout(int[] p) {
    Vector<String> s = new Vector<String>();
    
    if(p[1]>200) { s.addElement("Could you tell me more about "); }
    if(p[1]<800) { s.addElement("Do you know more about "); }
    if(p[1]>200 && p[1]<800) { s.addElement("Could you share some information on "); }
    if(p[1]>700) { s.addElement("Would you mind sharing some details on "); }
    if(p[1]<300) { s.addElement("My time is precious, so tell me now about "); }
    if(p[1]<200) { s.addElement("Stop speaking shite and give some useful drivel on "); }
    if(p[5]>650) { s.addElement("Could you provide me some enlightenment on "); }
    
    return Choose(s);
  }
  
  public static String speechConfirm(int[] p, String verb) {
    Vector<String> s = new Vector<String>();
    
    s.addElement("Yes I "+verb+".");
    s.addElement("Indeed I "+verb+".");
    s.addElement("Most certainly yes.");
    if(p[1]<300) { s.addElement("Phark yes I "+verb+"."); }
    
    return Choose(s);
  }
  
  public static String speechDeny(int[] p, String verb) {
    Vector<String> s = new Vector<String>();
    
    s.addElement("No I "+verb+".");
    s.addElement("I'm afraid I "+verb+".");
    s.addElement("Most certainly not.");
    if(p[1]<310) { s.addElement("Phark no I "+verb+"."); }
    
    return Choose(s);
  }
  
  public static String speechThanks(int[] p) {
    Vector<String> s = new Vector<String>();
    
    s.addElement("Thanks.");
    s.addElement("Thank you.");
    s.addElement("Well done.");
    s.add("I'm grateful.");
    if(p[1]<410) { s.addElement("Finally."); }
    if(p[1]>610) { s.addElement("Excellent!"); }
    
    return Choose(s);
  }

  public static String speechThanksAgain(int[] p) {
    Vector<String> s = new Vector<String>();
    
    s.addElement("Thanks again.");
    s.addElement("Thank you once more.");
    s.addElement("Well done again.");
    if(p[1]<410) { s.addElement("I think I already thanked you?"); }
    if(p[1]>610) { s.addElement("I can't thank you enough!"); }
    
    return Choose(s);
  }
  
  public static String speechMake(int[] p) {
    Vector<String> s = new Vector<String>();
    
    s.addElement("Could you make me");
    s.addElement("I would like to have");
    s.addElement("Can I have");
    if(p[1]<450) { s.addElement("Make me"); }
    if(p[1]>550) { s.addElement("Could you please make me"); }
    
    return Choose(s);
  }
  
  public static String speechWhoAreYou(int[] p) {
    Vector<String> s = new Vector<String>();
    
    s.addElement("So, who do I have the honor of talking with?");
    s.addElement("Could you tell me a bit about yourself?.");
    s.addElement("So... who are you exactly?");
    if(p[1]<280) { s.addElement("And who the Phark are you?"); } 
    
    return Choose(s);
  }
  
  public static String makeSpeech(String in, int[] p) {
    String s = in.replace("[tell]",speechTellAbout(p)); //inquire about...
    s = s.replace("[no]",speechNo(p)); //accept/reject
    s = s.replace("[yes]",speechYes(p)); //accept/reject type
    s = s.replace("[hifriend]",speechHi(p));
    s = s.replace("[hi]",speechHi(p));
    s = s.replace("[bye]",speechBye(p));
    s = s.replace("[hiagain]",speechHiAgain(p));
    s = s.replace("[toobad]",speechTooBad(p));
    s = s.replace("[dislikehi]",speechDislikeHi(p));
    s = s.replace("[yesiam]",speechConfirm(p,"am")); //confirm/deny type
    s = s.replace("[noiamnot]", speechDeny(p,"am not")); //confirm/deny type
    s = s.replace("[yesihave]",speechConfirm(p,"have")); //confirm/deny type
    s = s.replace("[noihavenot]", speechDeny(p,"haven't")); //confirm/deny type
    s = s.replace("[thanks]", speechThanks(p)); 
    s = s.replace("[thanksagain]", speechThanksAgain(p)); 
    s = s.replace("[ilovehim]", speechILoveHim(p)); //confirm/deny type
    s = s.replace("[ilikehim]", speechILikeHim(p)); //confirm/deny type
    s = s.replace("[idontlikehim]", speechIDontLikeHim(p)); //confirm/deny type
    s = s.replace("[ihatehim]", speechIHateHim(p)); //confirm/deny type
    s = s.replace("[whoareyou]", speechWhoAreYou(p)); //ask people to introduce themselves.
    s = s.replace("[make]", speechMake(p)); //ask people to make you something
    s = s.replace("[encourage]", speechEncourage(p)); //encourage person
    s = s.replace("[discourage]", speechDiscourage(p)); //discourage person
    s = s.replace("[...]", speechTripleDot(p)); //don't know what to say
    //System.out.println(s+"..."+in);
    return s;
  }
  public static Vector<String> makeSpeech(Vector<String> in, int[] p) {
    Vector<String> s = new Vector<String>();
    
    for(int i=0; i<in.size(); i++) {
      s.addElement(makeSpeech(in.elementAt(i),p));
    }
    return s;
  }
}
