import javax.sound.midi.*;
import java.io.*;
import java.util.*;

/*
 JukeBox.java
 (c)1999-2004 SSC Development Team
 Functions:
 -Managing background music
 Allowed Dependencies: None
 */

public class JukeBox {

  private static Sequence b_seq, w_seq, b_seq_evil;
  private static Sequencer sequencer;
  private static long walkaboutpos;
  private static Receiver receiver;

  private static boolean initialized = false;

  public static void PlayBattleTune(int type) {
    if (sequencer == null) return; // no MIDI device
    walkaboutpos = sequencer.getTickPosition();

    if (sequencer.isRunning()) {
      sequencer.stop();
    }

    // Start playing
    try {

      if (type == 0) {
        sequencer.setSequence(b_seq);
      } else {
        sequencer.setSequence(b_seq_evil);
      }

    } catch (InvalidMidiDataException e) {
      System.out.println("Error: invalid MIDI data.");
    }
    if (Buffer.MusicOn) {
      sequencer.start();
    }
  }

  public static void PlayWalkTune() {
    if (sequencer == null) return; // no MIDI device

    if (sequencer.isRunning()) {
      sequencer.stop();
    }

    // Start playing
    try {
      w_seq = MidiSystem.getSequence(new File(Buffer.currentMusic));
      sequencer.setSequence(w_seq);
      sequencer.setLoopCount(sequencer.LOOP_CONTINUOUSLY);
    } catch (IOException e) {
      System.out.println("Error: problem loading song.");
    } catch (InvalidMidiDataException e) {
      System.out.println("Error: invalid MIDI data.");
    }

    sequencer.setTickPosition(walkaboutpos);

    if (Buffer.MusicOn && sequencer.isOpen()) {
      sequencer.start();
    }
  }

  public static void StopAll() {
    if (sequencer == null) return; // no MIDI device
    if (sequencer.isRunning()) {
      sequencer.stop();
      sequencer.setMicrosecondPosition(0);
    }
  }

  public static void Init() {
    if (initialized == false) {
      try {
        // From file
        b_seq = MidiSystem.getSequence(new File("music/goodbattle.mid"));
        b_seq_evil = MidiSystem.getSequence(new File("music/evilbattle.mid"));

        // Create a sequencer for the sequence
        sequencer = MidiSystem.getSequencer();
        sequencer.setLoopCount(sequencer.LOOP_CONTINUOUSLY);
        sequencer.open();

      } catch (IOException e) {
        System.out.println("Coult not open music file");
      } catch (MidiUnavailableException e) {
        System.out.println("Cannot play midi files");
      } catch (InvalidMidiDataException e) {
        System.out.println("Midi file not valid");
      }

      try {
        // From file
        w_seq = MidiSystem.getSequence(new File(Buffer.currentMusic));

        // Create a sequencer for the sequence
        sequencer = MidiSystem.getSequencer();
        receiver = MidiSystem.getReceiver();

        sequencer.open();
        sequencer.setSequence(w_seq);
      } catch (IOException e) {
      } catch (MidiUnavailableException e) {
      } catch (InvalidMidiDataException e) {
      }
      initialized = true;
    }

    walkaboutpos = 0;
  }

  public JukeBox() {

  }
}
