
import java.util.Vector;

/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

/**
 *
 * @author USER
 */
public class ConvertObjects {

    /* Converts Map from SMF1 Format */
    public static WalkMap SMF_WalkMap12WalkMap(SMF_WalkMap1 smf) {
        WalkMap m = new WalkMap(Buffer.tilesize);
        m.setTileset(SMF_Tileset12Tileset(smf.tileset));
        m.resize(smf.width, smf.height);
        m.setTiles(smf.tiles, smf.width, smf.height);
        m.checkDims();
        return m;
    }

    /* Converts Map to SMF1 Format */
    public static SMF_WalkMap1 WalkMap2SMF_WalkMap1(WalkMap m, String linkedtileset) {
        SMF_WalkMap1 smf = new SMF_WalkMap1();
        if (linkedtileset.equals("none")) {
            smf.tileset = Tileset2SMF_Tileset1(m.getTileset());
        } else {
            smf.tileset = Tileset2SMF_Tileset1(new Tileset());
        }
        smf.tiles = m.getClearedTiles();
        smf.width = m.getWidth();
        smf.height = m.getHeight();
        return smf;
    }

    /* Converts Tileset to SMF1 format */
    public static SMF_Tileset1 Tileset2SMF_Tileset1(Tileset t) {
        SMF_Tileset1 smf = new SMF_Tileset1(Buffer.tilesize);
        smf.tiles = new Vector<SMF_Tile1>();
        /*
         * Generates a warning but so be it. There shall be no messing around with
         * old classes ;)
         */
        smf.length = t.getLength();
        for (int i = 0; i < t.getLength(); i++) {
            smf.tiles.addElement(Tile2SMF_Tile1(t.getTile(i)));
        }
        return smf;
    }

    /* Converts Tileset from SMF1 format */
    public static Tileset SMF_Tileset12Tileset(SMF_Tileset1 smf) {
        Tileset t = new Tileset();
        /* Adjust size of the Tile vector */
        if (smf.length > t.getLength()) {
            for (int i = t.getLength(); i < smf.length; i++) {
                t.addTile();
            }
        }
        /* Move tiles to the new Tile vector */
        for (int i = 0; i < smf.length; i++) {
            t.setTile(i, SMF_Tile12Tile((SMF_Tile1) smf.tiles.elementAt(i)));
        }
        return t;
    }

    /* Converts Tile from SMF1 format */
    public static Tile SMF_Tile12Tile(SMF_Tile1 smf) {
        Tile t = new Tile(Buffer.tilesize);
        t.setRgbs(smf.rgbs);
        t.setNextTile(smf.nextTile % 100000);
        t.landEffect = smf.nextTile / 100000;
        return t;
    }

    /* Converts Tile to SMF1 format (max 100000 tiles per tileset) */
    public static SMF_Tile1 Tile2SMF_Tile1(Tile t) {
        SMF_Tile1 smf = new SMF_Tile1(Buffer.tilesize);
        smf.nextTile = t.getNextTile() + (t.landEffect * 100000);
        /* HACK: next tile is smf1 format stored land effect too! */
        smf.rgbs = t.getRgbs();
        return smf;
    }
    
}
