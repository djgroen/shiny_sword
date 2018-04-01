import interface_elements.Widgets;

import java.awt.Container;
import java.awt.Frame;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import java.util.Vector;

import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JSpinner;
import javax.swing.SpinnerListModel;

import palette.Palette;

/*
 TileDialog.java
 (c)1999-2003 SSC Development Team
 Functions: 
 -Managing the Tile Editor GUI.
 Allowed Dependencies: Buffer.java, Tileset.java
 */

public class TileDialog extends JDialog implements ActionListener,
		WindowListener, ChangeListener {
	JButton fill; // this button is explicitly declared because it changes names
					// as it is pressed.
	JLabel current, ntlabel, lelabel, tgwlabel, tghlabel;
	JSpinner nexttile, tgheight, tgwidth;
	//JSpinner landeffect;
	JComboBox<String> landeffect;
	// JTextField imptiles;
	TileViewPanel tile;
	Container c = this.getContentPane();
	Palette chooser;
	JDialog dialogparent = this;
	private Vector<JButton> buttons = new Vector<JButton>();

	public void CreateButton(String text, String command, int x, int y, int w,
			int h) {
		Widgets.CreateButton(this, c, buttons, text, command, x, y, w, h);
	}

	public TileDialog(Frame owner, String title, int curtile) {
		super(owner, title);
		this.setSize(1376, 768);

		int tps = 672; // tilepanelsize
		int gy = 420; // button grid y offset
        int[] col = {tps+20, tps+120, tps+220, tps+320, tps+420};
        int[] row = {gy+10, gy+40, gy+70, gy+100, gy+130, gy+160};
		
		CreateButton("Paint", "P", col[0], row[0], 80, 20);
		fill = buttons.get(0);
		CreateButton("Clear", "TTClear", col[1], row[0], 80, 20);

		CreateButton("blur", "TTBlur", col[0], row[1], 80, 20);
		CreateButton("hue", "TTHue", col[1], row[1], 80, 20);
		CreateButton("Ltop", "TTTDrop", col[2], row[1], 80, 20);
                CreateButton("L 25%", "TTL25%", col[3], row[1], 80, 20);
                CreateButton("L 75%", "TTL75%", col[4], row[1], 80, 20);
		
		CreateButton("Dither 5%", "TTDith5", col[0], row[2], 100, 20);
		CreateButton("Dither 20%", "TTDith20", col[1], row[2], 100, 20);
                CreateButton("Dbottom", "TTBDrop", col[2], row[2], 80, 20);
                CreateButton("D 25%", "TTD25%", col[3], row[2], 80, 20);
                CreateButton("D 75%", "TTD75%", col[4], row[2], 80, 20);
		
		CreateButton("Noise 5", "TTNoise5", col[0], row[3], 100, 20);
		CreateButton("Noise 20", "TTNoise20", col[1], row[3], 100, 20);
                CreateButton("Lighten", "TTLighten", col[2], row[3], 80, 20);
		
		CreateButton("Rotate", "TTRotate", col[0], row[4], 80, 20);
		CreateButton("mirror", "TTMirror", col[1], row[4], 80, 20);
                CreateButton("Darken", "TTDarken", col[2], row[4], 80, 20);
		
		CreateButton("Copy", "TTCopy", col[0], row[5], 80, 20);
		CreateButton("Paste", "TTPaste", col[1], row[5], 80, 20);
	
		CreateButton("<<", "prev10", tps + 20, 5, 50, 20);
		CreateButton("prev", "prev", tps + 70, 5, 60, 20);
		CreateButton("next", "next", tps + 130, 5, 60, 20);
		CreateButton(">>", "next10", tps + 190, 5, 50, 20);

		current = new JLabel("Current Tile = " + Buffer.getCurTile(0));
		nexttile = new JSpinner();
		nexttile.setValue(new Integer(Buffer.getCurMap().getTileset()
				.getTile(Buffer.getCurTile(0)).getNextTile()));

		System.out.println(TileViewPanel.gridlist[0]);
		tgwidth = new JSpinner(new SpinnerListModel(TileViewPanel.gridlist));
		tgheight = new JSpinner(new SpinnerListModel(TileViewPanel.gridlist));
		tgwidth.setValue(TileViewPanel.gwidth);
		tgheight.setValue(TileViewPanel.gheight);
		tgwidth.addChangeListener(this);
		tgheight.addChangeListener(this);

		tgwlabel = new JLabel("Width:");
		tghlabel = new JLabel("Height:");

		/* Land effect toggle */

		//landeffect = new JSpinner(new SpinnerListModel(Stats.getLEList()));
		landeffect = new JComboBox<String>(Stats.getLEList());
		landeffect.setSelectedIndex(Buffer.getCurMap().getTileset()
        .getTile(Buffer.getCurTile(0)).landEffect);
		//landeffect.setValue(Stats.getLE(Buffer.getCurMap().getTileset()
		//		.getTile(Buffer.getCurTile(0)).landEffect));

		ntlabel = new JLabel("Next Frame");
		lelabel = new JLabel("Land Type");
		chooser = new Palette();
		tile = new TileViewPanel(tps, this, chooser);
		// imptiles = new JTextField(35);

		// interface positioning
		c.setLayout(null);
		c.add(current);
		c.add(tile);
		c.add(nexttile);
		c.add(landeffect);
		c.add(ntlabel);
		c.add(lelabel);
		c.add(chooser);
		c.add(tgwidth);
		c.add(tgheight);
		c.add(tgwlabel);
		c.add(tghlabel);

		tile.setBounds(5, 5, tps, tps);
		ntlabel.setBounds(tps + 20, 30, 85, 20);
		nexttile.setBounds(tps + 110, 30, 45, 20);

		lelabel.setBounds(tps + 20, 54, 85, 20);
		landeffect.setBounds(tps + 110, 54, 80, 20);

		chooser.setBounds(tps + 20, 85, 400, 220);
		current.setBounds(tps + 110, 320, 100, 20);
		CreateButton("add tile", "addtile", tps + 20, 320, 85, 20);
		CreateButton("import from image", "imptile", tps + 20, 350, 170, 20);
		CreateButton("new set from image", "newtileset", tps + 20, 380, 170, 20);
		
		int patterns_x = tps;
		int patterns_y = gy+190;
		
		tgwlabel.setBounds(patterns_x + 20, patterns_y, 45, 20);
		tgwidth.setBounds(patterns_x + 65, patterns_y, 50, 20);
		tghlabel.setBounds(patterns_x + 120, patterns_y, 45, 20);
		tgheight.setBounds(patterns_x + 165, patterns_y, 50, 20);
		CreateButton("Grid", "TTGrid", patterns_x + 20, patterns_y + 30, 80, 20);
		CreateButton("Brick", "TTBricks", patterns_x + 120, patterns_y + 30, 80, 20);

		// Add Listeners
		this.addWindowListener(this);
		this.setVisible(true);
		this.requestFocus();
	}

	public void repaintPalette() {
		chooser.repaint();
	}

	private void updateTile(int relative_position) {
		/* Save current tile information. */
		Integer i = (Integer) nexttile.getValue();
		int j = i.intValue();
		Buffer.getCurMap().getTileset().getTile(Buffer.getCurTile(0))
				.setNextTile(j);

		//j = Stats.getLE((String) landeffect.getValue());
		j = landeffect.getSelectedIndex();
		Buffer.getCurMap().getTileset().getTile(Buffer.getCurTile(0)).landEffect = j;

		/* Change current tile */
		Buffer.setCurTile(Buffer.getCurTile(0) + relative_position, 0);

		/* Load new information */
		current.setText("Current Tile = " + Buffer.getCurTile(0));
		nexttile.setValue(new Integer(Buffer.getCurMap().getTileset()
				.getTile(Buffer.getCurTile(0)).getNextTile()));
		//landeffect.setValue(Stats.getLE(Buffer.getCurMap().getTileset()
		//		.getTile(Buffer.getCurTile(0)).landEffect));
		landeffect.setSelectedIndex(Buffer.getCurMap().getTileset()
        .getTile(Buffer.getCurTile(0)).landEffect);
		tile.repaint();
	}

	public void actionPerformed(ActionEvent e) {
		String se = e.getActionCommand();
		if (se.startsWith("TT")) {
			if (se.endsWith("Clear")) {
				tile.Clear();
			} else if (se.endsWith("Dith5")) {
				tile.Dither(0.05);
			} else if (se.endsWith("Dith20")) {
				tile.Dither(0.2);
			} else if (se.endsWith("Grid")) {
				tile.Grid();
			} else if (se.endsWith("Bricks")) {
				tile.Bricks();
			} else if (se.endsWith("Blur")) {
				tile.Blur(1);
			} else if (se.endsWith("Hue")) {
				tile.Hue(0.05f);
			} else if (se.endsWith("TDrop")) {
                          tile.Drop(0.005f,true);
                        } else if (se.endsWith("L25%")) {
                          tile.Quarter(0.005f,true);
                        } else if (se.endsWith("D25%")) {
                          tile.Quarter(0.005f,false);
                        } else if (se.endsWith("L75%")) {
                          tile.ThreeQuarter(0.005f,true);
                        } else if (se.endsWith("D75%")) {
                          tile.ThreeQuarter(0.005f,false);
                        } else if (se.endsWith("Lighten")) {
        tile.Lighten(0.05f);
      } else if (se.endsWith("Darken")) {
        tile.Lighten(-0.05f);
      } else if (se.endsWith("BDrop")) {
        tile.Drop(0.005f,false);
      } else if (se.endsWith("Noise5")) {
				tile.Noise(5);
			} else if (se.endsWith("Noise20")) {
				tile.Noise(20);
			} else if (se.endsWith("Copy")) {
				tile.Copy();
			} else if (se.endsWith("Paste")) {
				tile.Paste();
			} else if (se.endsWith("Rotate")) {
				tile.Rotate();
			} else if (se.endsWith("Mirror")) {
				tile.Mirror();
			}
			tile.repaint();
		}

		if ("imptile".equals(e.getActionCommand())) {
			FileIO.ImportTileSet(this.dialogparent);
			/*
			 * String filename = imptiles.getText();
			 * System.out.println("The file is: "+filename); if(filename != "")
			 * { Buffer
			 * .getCurMap().setTileset(Lib_Util.ImportIntoTileset(filename
			 * ,Buffer .getCurMap().getTileset()));
			 * Buffer.initializeTiles(Buffer.getCurMap()); }
			 */
		}

		if ("P".equals(e.getActionCommand())) {
			tile.pf = (tile.pf + 1) % 4;
			switch (tile.pf) {
			case 0:
				fill.setText("Paint");
				break;
			case 1:
				fill.setText("Fill");
				break;
			case 2:
				fill.setText("XFill");
				break;
			case 3:
				fill.setText("YFill");
				break;
			}
		}

		if ("newtileset".equals(e.getActionCommand())) {
			FileIO.LoadTileset(this.dialogparent);
			/*
			 * String filename = imptiles.getText();
			 * System.out.println("The file is: "+filename); if(filename != "")
			 * { Buffer.getCurMap().setTileset(new Tileset(filename));
			 * Buffer.initializeTiles(Buffer.getCurMap()); }
			 */
		}
		if ("addtile".equals(e.getActionCommand())) {
			Buffer.getCurMap().getTileset().addTile();
			Buffer.addTile();
			System.out.println(Buffer.getCurMap().getTileset().getLength());
		}
		if ("prev".equals(e.getActionCommand())) {
			if (Buffer.getCurTile(0) > 0) {
				updateTile(-1);
			}
		}
		if ("next".equals(e.getActionCommand())) {
			if (Buffer.getCurTile(0) < (Buffer.getCurMap().getTileset()
					.getLength() - 1)) {
				updateTile(1);
			}
		}
		if ("prev10".equals(e.getActionCommand())) {
			if (Buffer.getCurTile(0) > 9) {
				updateTile(-10);
			}
		}
		if ("next10".equals(e.getActionCommand())) {
			if (Buffer.getCurTile(0) < (Buffer.getCurMap().getTileset()
					.getLength() - 10)) {
				updateTile(10);
			}
		}
	}

	public void windowClosing(WindowEvent e) {
		Integer i = (Integer) nexttile.getValue();
		int j = i.intValue();
		Buffer.getCurMap().getTileset().getTile(Buffer.getCurTile(0))
				.setNextTile(j);

		//j = Stats.getLE((String) landeffect.getValue());
		j = landeffect.getSelectedIndex();
		Buffer.getCurMap().getTileset().getTile(Buffer.getCurTile(0)).landEffect = j;

		this.dispose();
	}

	public void stateChanged(ChangeEvent e) {
		TileViewPanel.gwidth = (String) tgwidth.getValue();
		TileViewPanel.gheight = (String) tgheight.getValue();
	}

	public void windowClosed(WindowEvent e) {
	}

	public void windowOpened(WindowEvent e) {
	}

	public void windowIconified(WindowEvent e) {
	}

	public void windowDeiconified(WindowEvent e) {
	}

	public void windowActivated(WindowEvent e) {
	}

	public void windowDeactivated(WindowEvent e) {
	}

	/* Start animation routine on focus */
	public void windowGainedFocus(WindowEvent e) {
	}

	/* Halt animation routine on unfocus */
	public void windowLostFocus(WindowEvent e) {
	}

}