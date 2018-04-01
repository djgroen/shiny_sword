
import static java.lang.Math.abs;
import static java.lang.Math.random;
import static java.lang.System.out;

public class AIengine {

  /*TODO: monitor player movements, classify them using SAdoubles, 
   * match them to AI algorithm behaviors in the same context and
   * create adaptive AIs.
   * 
   * TODO: create a tool that classifies character movements according 
   * to an AI style, and determine the AI style of that character on
   * these classification weights.
   */
  
  /*
   * AI pathfinding algorithm. This only assesses which tiles are reachable, but
   * doesn't rank them.
   */
  private static String[][] calcAIMove(Entity e, int tilesize) {

    int reachability_matrix[][] = new int[(e.s.move * 2) + 3][(e.s.move * 2) + 3];
    // movescripts = ms
    String movescript_matrix[][] = new String[(e.s.move * 2) + 3][(e.s.move * 2) + 3];
    int movecost_matrix[][] = new int[(e.s.move * 2) + 3][(e.s.move * 2) + 3];
    int width = (e.s.move * 2) + 2;
    int movepoints = e.s.move * 10;

    reachability_matrix[e.s.move + 1][e.s.move + 1] = 1;

    for (int x = 0; x < (e.s.move * 2) + 3; x++) {
      for (int y = 0; y < (e.s.move * 2) + 3; y++) {
        movescript_matrix[x][y] = "X ";
      }
    }

    for (int i = 1; i < width; i++) {
      for (int x = 1; x < width; x++) {
        for (int y = 1; y < width; y++) {
          if (reachability_matrix[x][y] == i) {

            if (i == 1) {
              movescript_matrix[x][y] = " ";
            }

            int rx = (e.s.x / tilesize) - e.s.move - 1 + x;
            int ry = (e.s.y / tilesize) - e.s.move - 1 + y;

            // System.out.println("x/y:"+rx+" "+ry+" mp:"+mp[x][y]);

            int ent_val = getCurMap().getValue(rx - 1, ry, 5);
            int west = x - 1;
            if (reachability_matrix[west][y] == 0 && rx > 0) {
              movecost_matrix[west][y] = movecost_matrix[x][y]
                  +         getTileMoveCost(rx - 1, ry);
              if (movecost_matrix[west][y] > movepoints
                  || (ent_val > 0 && getEnt(ent_val - 1).s.faction != e.s.faction)) {
                reachability_matrix[west][y] = -1;
                movescript_matrix[west][y] = "X ";
              } else {
                reachability_matrix[west][y] = i + 1;
                movescript_matrix[west][y] = movescript_matrix[x][y] + "l";
              }
            }

            ent_val =   getCurMap().getValue(rx + 1, ry, 5);
            int east = x + 1;
            if (reachability_matrix[east][y] == 0
                && rx < getCurMap().getHeight() - 1) {
              movecost_matrix[east][y] = movecost_matrix[x][y]
                  +         getTileMoveCost(rx + 1, ry);
              if (movecost_matrix[east][y] > movepoints
                  || (ent_val > 0 && getEnt(ent_val - 1).s.faction != e.s.faction)) {
                reachability_matrix[east][y] = -1;
                movescript_matrix[east][y] = "X ";
              } else {
                reachability_matrix[east][y] = i + 1;
                movescript_matrix[east][y] = movescript_matrix[x][y] + "r";
              }
            }

            ent_val =   getCurMap().getValue(rx, ry - 1, 5);
            int north = y - 1;
            if (reachability_matrix[x][north] == 0 && ry > 0) {
              movecost_matrix[x][north] = movecost_matrix[x][y]
                  +         getTileMoveCost(rx, ry - 1);
              if (movecost_matrix[x][north] > movepoints
                  || (ent_val > 0 && getEnt(ent_val - 1).s.faction != e.s.faction)) {
                reachability_matrix[x][north] = -1;
                movescript_matrix[x][north] = "X ";
              } else {
                reachability_matrix[x][north] = i + 1;
                movescript_matrix[x][north] = movescript_matrix[x][y] + "u";
              }
            }

            ent_val =   getCurMap().getValue(rx, ry + 1, 5);
            int south = y + 1;
            if (reachability_matrix[x][south] == 0
                && ry < getCurMap().getWidth() - 1) {
              movecost_matrix[x][south] = movecost_matrix[x][y]
                  +         getTileMoveCost(rx, ry + 1);
              if (movecost_matrix[x][south] > movepoints
                  || (ent_val > 0 && getEnt(ent_val - 1).s.faction != e.s.faction)) {
                reachability_matrix[x][south] = -1;
                movescript_matrix[x][south] = "X ";
              } else {
                reachability_matrix[x][south] = i + 1;
                movescript_matrix[x][south] = movescript_matrix[x][y] + "d";
              }
            }
          }
        }
      }
    }

    /*
     * Post processing: make sure the entity doesn't end on a square occupied by
     * other entities.
     */
    for (int x = 0; x < (e.s.move * 2) + 3; x++) {
      for (int y = 0; y < (e.s.move * 2) + 3; y++) {
        int rx = (e.s.x / tilesize) - e.s.move - 1 + x;
        int ry = (e.s.y / tilesize) - e.s.move - 1 + y;

        if (    getCurMap().getValue(rx, ry, 5) > 0) {
          movescript_matrix[x][y] = "X ";
                    out.println(rx + " " + ry + ": blocked");
        }
      }
    }

    return (movescript_matrix);

  }

  /*
   * AI scoring function. This algorithm decides which tiles are most
   * attractive.
   */
  private static int calcAIScore(int x, int y, int range, int movelength,
      int tilesize, String ai_style) {

    int score = 0;
    int maintargetx = getEnt(0).s.x / tilesize;
    int maintargety = getEnt(0).s.y / tilesize;
    // /TODO: change main target code so that not all ents target the party
    // leader?

    if (ai_style.equals("")) {

      score = 100 - (abs(maintargetx - x) + abs(maintargety - y));
      int[] adj_ents = getAdjacentEnts(x, y, true);

      if (adj_ents.length > 0) {
        score += 25;
      }

      if (movelength < 4) {
        score += (int) (random() * 10.0);
      }
    }
        switch (ai_style) {
            case "healer":
                {
                    score = 100 - (abs(maintargetx - x) + abs(maintargety - y));
                    int[] adj_ents = getAdjacentEnts(x, y, true);
                    int[] adj_ents2 = getAdjacentEnts(x, y, false);
                    if (adj_ents.length > 0) {
                        score += 25;
                    }             score += adj_ents2.length * 10; // encourage the healer to stay close to
                    // the allies.
                    // /TODO: ignore this if MP==0?
                    if (movelength < 4) {
                        score += (int) (random() * 10.0);
                    }
                    break;
                }
            case "random":
                score = (int) (random() * 1000000.0);
                break;
            case "aggressive":
                {
                    int[] adj_ents = getAdjacentEnts(x, y, range * 2, range * 3, true);
                    score += adj_ents.length * 10;
                    int[] adj_ents2 = getAdjacentEnts(x, y, range, range * 2, true);
                    score += adj_ents2.length * 20;
                    int[] adj_ents3 = getAdjacentEnts(x, y, 0, range, true);
                    score += adj_ents3.length * 40;
                    score += (int) (random() * 10.0);
                    break;
                }
            case "careful":
                {
                    int[] adj_ents = getAdjacentEnts(x, y, range * 2, range * 3, true);
                    score += adj_ents.length * 5;
                    int[] adj_ents2 = getAdjacentEnts(x, y, range, range * 2, true);
                    score -= adj_ents2.length * 20;
                    int[] adj_ents3 = getAdjacentEnts(x, y, 0, range, true);
                    if (adj_ents3.length == 1) {
                        score += 100;
                    }             score += random() * 10;
                    break;
                }
            default:
                break;
        }
    return score;
  }

  public static String makeMoveString(Entity e, int tilesize) {

    String ai_style = e.s.ai_style;

    String aimm[][] = calcAIMove(e, tilesize);

    int max_score = 0;
    String movestring = "X ";

        out.println("entity ai_style = " + ai_style);

    for (int i = 0; i < (e.s.move * 2) + 3; i++) {
      for (int j = 0; j < (e.s.move * 2) + 3; j++) {

        int x = e.s.x / tilesize - e.s.move - 1 + i;
        int y = e.s.y / tilesize - e.s.move - 1 + j;

        if (aimm[i][j].charAt(0) != 'X') {
          int cur_score = calcAIScore(x, y, e.s.range, aimm[i][j].length(), tilesize, ai_style);

          if (cur_score > max_score) {
            max_score = cur_score;
            movestring = aimm[i][j];
                        out.println("entity walks to:" + x + " " + y
                + ". New maxscore is:" + max_score + " ai_style = " + ai_style);
          }
        }
      }
    }

    // System.out.println("Entity "+player+" at "+(e.s.x/tilesize)+","+(e.s.y/tilesize)+" moves to "+debug_x+","+debug_y+".\n He uses movestring:"+movestring);

    return (movestring.substring(1) + " ");
  }
}
