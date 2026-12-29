import java.io.*;
import java.util.zip.*;

/** Unpacks the game data into the working directory once, then starts the game or SMEE. */
public class WebLauncher {
  public static void main(String[] args) throws Exception {
    File marker = new File(".unpacked");
    if (!marker.exists()) {
      System.out.println("Unpacking game data (first visit only)...");
      byte[] buf = new byte[65536];
      try (ZipInputStream zip = new ZipInputStream(new BufferedInputStream(new FileInputStream(args[0])))) {
        for (ZipEntry e; (e = zip.getNextEntry()) != null; ) {
          File out = new File(e.getName());
          if (e.isDirectory()) { out.mkdirs(); continue; }
          if (out.getParentFile() != null) out.getParentFile().mkdirs();
          try (OutputStream os = new FileOutputStream(out)) {
            for (int n; (n = zip.read(buf)) > 0; ) os.write(buf, 0, n);
          }
        }
      }
      marker.createNewFile();
    }
    java.lang.reflect.Method m = Class.forName(args.length > 1 ? args[1] : "Shiny_Sword").getDeclaredMethod("main", String[].class);
    m.setAccessible(true);
    m.invoke(null, (Object) new String[0]);
  }
}
