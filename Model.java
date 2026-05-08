package game2048;

import java.util.Formatter;


/** The state of a game of 2048.
 *  @author P. N. Hilfinger + Josh Hug
 */
public class Model {
    /** Current contents of the board. */
    private final Board board;
    /** Current score. */
    private int score;
    /** Maximum score so far.  Updated when game ends. */
    private int maxScore;

    /* Coordinate System: column C, row R of the board (where row 0,
     * column 0 is the lower-left corner of the board) will correspond
     * to board.tile(c, r).  Be careful! It works like (x, y) coordinates.
     */

    /** Largest piece value. */
    public static final int MAX_PIECE = 2048;

    /** A new 2048 game on a board of size SIZE with no pieces
     *  and score 0. */
    public Model(int size) {
        board = new Board(size);
        score = maxScore = 0;
    }

    /** A new 2048 game where RAWVALUES contain the values of the tiles
     * (0 if null). VALUES is indexed by (row, col) with (0, 0) corresponding
     * to the bottom-left corner. Used for testing purposes. */
    public Model(int[][] rawValues, int score, int maxScore) {
        board = new Board(rawValues);
        this.score = score;
        this.maxScore = maxScore;
    }

    /** Return the current Tile at (COL, ROW), where 0 <= ROW < size(),
     *  0 <= COL < size(). Returns null if there is no tile there.
     *  Used for testing. */
    public Tile tile(int col, int row) {
        return board.tile(col, row);
    }

    /** Return the number of squares on one side of the board. */
    public int size() {
        return board.size();
    }

    /** Return the current score. */
    public int score() {
        return score;
    }

    /** Return the current maximum game score (updated at end of game). */
    public int maxScore() {
        return maxScore;
    }

    /** Clear the board to empty and reset the score. */
    public void clear() {
        score = 0;
        board.clear();
    }

    /** Add TILE to the board. There must be no Tile currently at the
     *  same position. */
    public void addTile(Tile tile) {
        board.addTile(tile);
        checkGameOver();
    }

    /** Return true iff the game is over (there are no moves, or
     *  there is a tile with value 2048 on the board). */
    public boolean gameOver() {
        return maxTileExists(board) || !atLeastOneMoveExists(board);
    }

    /** Checks if the game is over and sets the maxScore variable
     *  appropriately.
     */
    private void checkGameOver() {
        if (gameOver()) {
            maxScore = Math.max(score, maxScore);
        }
    }

    /** Returns true if at least one space on the Board is empty.
     *  Empty spaces are stored as null.
     * */
    public static boolean emptySpaceExists(Board b) {
        // TODO: Fill in this function.

        int size = b.size(); //size gives total number of rows
        for (int row = 0; row < size; row++) { //going through every single row same as for i in range n python, size is range(in contrast to python)
            for (int col = 0; col < size; col++) {//going through every single column, ++ incremenets 0, int row = 0 means starts at 0
                if (b.tile(col, row) == null) { //checkng if there is any empty space on the board
                    return true;

                }
            }
        }

        return false;
    }

    /**
     * Returns true if any tile is equal to the maximum valid value.
     * Maximum valid value is given by this.MAX_PIECE. Note that
     * given a Tile object t, we get its value with t.value().
     */
    public static boolean maxTileExists(Board b) {
        // TODO: Fill in this function.

        int size = b.size();
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                if (b.tile(col, row)== null) {
                    continue; // if tile is null it skips
                }
                    if (b.tile(col, row).value() == MAX_PIECE) {
                    return true; //returns true if the tile is equal to max tiles

                }
            }
        }

        return false; //you went through every tile but you didn't find the max
    }

    /**
     * Returns true if there are any valid moves on the board.
     * There are two ways that there can be valid moves:
     * 1. There is at least one empty space on the board.
     * 2. There are two adjacent tiles with the same value.
     */
    public static boolean atLeastOneMoveExists(Board b) {
        // TODO: Fill in this function.
        if (Model.emptySpaceExists(b)) { //checks f empty space exsts in board
            return true; //use static when u dont want to create an instanve of a class

        }
        int size = b.size(); //size gives total number of rows
        for (int row = 0; row < size; row++) { //going through every single row same as for i in range n python, size is range
            for (int col = 0; col < size; col++) {//going through every single column, ++ incremenets 0, int row = 0 means starts at 0
                Tile current = b.tile(col,row); //means whatever current tile we are on
                if (row + 1 < size && b.tile(col,row+1).value()==current.value()){ //.value checks if 2 tiles have the same value
                    return true; //checking if there is a tile above the current tile
                }
                if (col-1 >= 0 && b.tile(col -1,row).value()==current.value()){
                    return true; //checking if there is a tile above the current tile
                }if (row - 1 >= 0  && b.tile(col,row-1).value()==current.value()){ //checking if there s a tile below
                    return true; //checking if there is a tile above the current tile
                }if (col + 1 < size && b.tile(col+1,row).value()==current.value()){
                    return true; //checking if there is a tile above the current tile
                }
                //{} = body of the statement
            }
        }
        return false;
    }

    /**
     * Tilt the board toward SIDE.
     * <p>
     * 1. If two Tile objects are adjacent in the direction of motion and have
     * the same value, they are merged into one Tile of twice the original
     * value and that new value is added to the score instance variable
     * 2. A tile that is the result of a merge will not merge again on that
     * tilt. So each move, every tile will only ever be part of at most one
     * merge (perhaps zero).
     * 3. When three adjacent tiles in the direction of motion have the same
     * value, then the leading two tiles in the direction of motion merge,
     * and the trailing tile does not.
     */
    public void tilt(Side side) {
        board.setViewingPerspective(side);
        int dimension = board.size();
        int score_gain = 0;

        for (int col = 0; col < dimension; col++) {
            boolean[] alreadyMerged = new boolean[dimension];
            for (int row = dimension - 1; row >= 0; row--) {
                Tile tile = board.tile(col, row);
                if (tile != null) {
                    int first_row = row + 1;
                    while (first_row < dimension && board.tile(col, first_row) == null) {
                        first_row++;
                    }
                    if (first_row >= dimension) {
                        board.move(col, dimension - 1, tile);
                    } else if (board.tile(col, first_row).value() == tile.value() &&  !alreadyMerged[first_row]) {
                        score_gain += tile.value() * 2;
                        board.move(col, first_row, tile);
                        alreadyMerged[first_row] = true;
                    } else {
                        board.move(col, first_row - 1, tile);
                    }
                }
            }
        }
        this.score += score_gain;
        board.setViewingPerspective(Side.NORTH);
        checkGameOver();
    }







    @Override
    public String toString() {
        Formatter out = new Formatter();
        out.format("%n[%n");
        for (int row = size() - 1; row >= 0; row -= 1) {
            for (int col = 0; col < size(); col += 1) {
                if (tile(col, row) == null) {
                    out.format("|    ");
                } else {
                    out.format("|%4d", tile(col, row).value());
                }
            }
            out.format("|%n");
        }
        String over = gameOver() ? "over" : "not over";
        out.format("] %d (max: %d) (game is %s) %n", score(), maxScore(), over);
        return out.toString();
    }

    @Override
    public boolean equals(Object o) {
        if (o == null) {
            return false;
        } else if (getClass() != o.getClass()) {
            return false;
        } else {
            return toString().equals(o.toString());
        }
    }

    @Override
    public int hashCode() {
        return toString().hashCode();
    }
}