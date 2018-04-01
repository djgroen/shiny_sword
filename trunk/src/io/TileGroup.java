package io;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import static java.lang.Integer.parseInt;
import static java.lang.System.out;
import java.util.Properties;
import java.util.Vector;

public class TileGroup {
	/* This class stores groupings of tiles, to speed up map construction. */
	Properties p;

	/*
	 * I keep the two variables below protected, because I don't want the
	 * contents of these variables to become inconsistent with the contents
	 * stored in the Properties object. I am okay with having some duplicated
	 * data here to make the class easier to use.
	 */
	int[][][] tiles;
	int layers;
	int w;
	int h;

	public TileGroup(int[][][] tiles, int width, int height, int layers) {
		this.tiles = tiles;
		p = new Properties();

		p.setProperty("width", "" + width);
		p.setProperty("height", "" + height);
		p.setProperty("layers", "" + layers);

		for (int x = 0; x < width; x++) {
			for (int y = 0; y < height; y++) {
				for (int l = 0; l < layers; l++) {
					if (tiles[x][y][l] > 0) {
						p.setProperty(x + "." + y + "." + l, ""
								+ tiles[x][y][l]);
					}
				}
			}
		}
	}

	public TileGroup(String name) {
		Read(name);
	}

	/* Write a properties file. */
	public void Write(String name) {
		try {
			p.store(new FileOutputStream(name),
					"This is a Shiny Sword Tile Group File");
		} catch (IOException e) {
			out.println("Error writing properties file! Name = " + name);
		}
	}

	public void Read(String name) {
		p = new Properties();
		try {
			p.load(new FileInputStream("maps\\tilegroups\\" + name));
		} catch (IOException e) {
			out.println("Error reading properties file! Attempted to read property: "+name);
		}
		w = parseInt(p.getProperty("width"));
		h = parseInt(p.getProperty("height"));
		layers = parseInt(p.getProperty("layers"));
		tiles = new int[w][h][layers];

		for (int x = 0; x < w; x++) {
			for (int y = 0; y < h; y++) {
				for (int l = 0; l < layers; l++) {
					tiles[x][y][l] = parseInt(p.getProperty(x + "." + y
							+ "." + l, "0"));
				}
			}
		}
	}

	public static Vector<String> GetFilesInDir(String dirname) {
		File folder = new File(dirname);
		File[] listOfFiles = folder.listFiles();
		Vector<String> filenames = new Vector<>();
        for (File listOfFile : listOfFiles) {
            if (listOfFile.isFile()) {
                filenames.add(listOfFile.getName());
            } // (listOfFiles[i].isDirectory()) {
        }
		return filenames;
	}

	public static Vector<TileGroup> ReadTileGroupsFromDirectory() {
		Vector<String> filenames = GetFilesInDir("maps\\tilegroups");
		Vector<TileGroup> groups = new Vector<>();
		for (int i = 0; i < filenames.size(); i++) {
			groups.add(new TileGroup(filenames.get(i)));
		}
		out.println(groups.size() + " tile groups have been read in.");
		return groups;
	}

	public int[][][] tiles() {
		return tiles;
	}

	public int layers() {
		return layers;
	}

	public int w() {
		return w;
	}

	public int h() {
		return h;
	}
}
