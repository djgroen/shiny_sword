import java.io.*;
import static java.lang.System.out;
import javax.sound.midi.*;
import static javax.sound.midi.MidiSystem.getReceiver;
import static javax.sound.midi.MidiSystem.getSequence;
import static javax.sound.midi.MidiSystem.getSequencer;
import static javax.sound.midi.Sequencer.LOOP_CONTINUOUSLY;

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
            out.println("Error: invalid MIDI data.");
    }
    if (MusicOn) {
      sequencer.start();
    }
  }

  public static void PlayWalkTune() {

    if (sequencer.isRunning()) {
      sequencer.stop();
    }

    // Start playing
    try {
      w_seq = getSequence(new File(currentMusic));
      sequencer.setSequence(w_seq);
      sequencer.setLoopCount(LOOP_CONTINUOUSLY);
    } catch (IOException e) {
            out.println("Error: problem loading song.");
    } catch (InvalidMidiDataException e) {
            out.println("Error: invalid MIDI data.");
    }

    sequencer.setTickPosition(walkaboutpos);

    if (MusicOn && sequencer.isOpen()) {
      sequencer.start();
    }
  }

  public static void StopAll() {
    if (sequencer.isRunning()) {
      sequencer.stop();
      sequencer.setMicrosecondPosition(0);
    }
  }

  public static void Init() {
    if (initialized == false) {
      try {
        // From file
        b_seq = getSequence(new File("music/goodbattle.mid"));
        b_seq_evil = getSequence(new File("music/evilbattle.mid"));

        // Create a sequencer for the sequence
        sequencer = getSequencer();
        sequencer.setLoopCount(LOOP_CONTINUOUSLY);
        sequencer.open();

      } catch (IOException e) {
                out.println("Coult not open music file");
      } catch (MidiUnavailableException e) {
                out.println("Cannot play midi files");
      } catch (InvalidMidiDataException e) {
                out.println("Midi file not valid");
      }

      try {
        // From file
        w_seq = getSequence(new File(currentMusic));

        // Create a sequencer for the sequence
        sequencer = getSequencer();
        receiver = getReceiver();

        sequencer.open();
        sequencer.setSequence(w_seq);
      } catch (IOException | MidiUnavailableException | InvalidMidiDataException e) {
      }
      initialized = true;
    }

    walkaboutpos = 0;
  }

  public JukeBox() {

  }
}
