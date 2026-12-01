
import java.io.IOException;
import java.io.Reader;
import java.io.FileReader;
import java.util.Stack;

public class SyntaxAnalyzer {

    private MPLexer lexer;
    private Yytoken next;

    private boolean prepoznat;
    private boolean greska;

    private static final int FD = 100;
    private static final int PS = 101;
    private static final int P  = 102;
    private static final int E  = 103;
    private static final int T  = 104;

    private static final int ERROR = 0;
    private static final int ACCEPT = 100;

    private static final int[][] ACTION = new int[20][10];

    private static final int[][] GOTO = new int[20][5];

    private static final int[] LEFT_MEMBER = {
        0,
        FD,     // R1: FD -> ID ( PS ) => E ;
        PS,     // R2: PS -> PS , P
        PS,     // R3: PS -> P
        P,      // R4: P  -> ID
        P,      // R5: P  -> ID = CONST
        E,      // R6: E  -> E * T
        E,      // R7: E  -> T
        T,      // R8: T  -> ID
        T       // R9: T  -> CONST
    };

    private static final int[] RULE_SIZE = {
        0,
        7,  // R1
        3,  // R2
        1,  // R3
        1,  // R4
        3,  // R5
        3,  // R6
        1,  // R7
        1,  // R8
        1   // R9
    };

    private static final int[] TOKEN_COLUMN = new int[18];

    static {
        initTables();
    }

    public SyntaxAnalyzer(Reader reader) {
        lexer = new MPLexer(reader);
    }

    private static void initTables() {

        for (int i = 0; i < TOKEN_COLUMN.length; i++) {
            TOKEN_COLUMN[i] = -1;
        }

        TOKEN_COLUMN[sym.ID] = 0;
        TOKEN_COLUMN[sym.LEFTPAR] = 1;
        TOKEN_COLUMN[sym.RIGHTPAR] = 2;
        TOKEN_COLUMN[sym.ARROW] = 3;
        TOKEN_COLUMN[sym.SEMICOLON] = 4;
        TOKEN_COLUMN[sym.COMMA] = 5;
        TOKEN_COLUMN[sym.ASSIGN] = 6;
        TOKEN_COLUMN[sym.CONST] = 7;
        TOKEN_COLUMN[sym.MUL] = 8;
        TOKEN_COLUMN[sym.EOF] = 9;


        ACTION[0][0] = 2;

        ACTION[1][9] = ACCEPT;

        ACTION[2][1] = 3;

        ACTION[3][0] = 16;

        ACTION[4][2] = 5;
        ACTION[4][5] = 14;

        ACTION[5][3] = 6;

        ACTION[6][0] = 11;
        ACTION[6][7] = 12;

        ACTION[7][4] = 8;
        ACTION[7][8] = 9;

        ACTION[8][9] = -1;

        ACTION[9][0] = 11;
        ACTION[9][7] = 12;

        ACTION[10][4] = -6;
        ACTION[10][8] = -6;

        ACTION[11][4] = -8;
        ACTION[11][8] = -8;

        ACTION[12][4] = -9;
        ACTION[12][8] = -9;

        ACTION[13][4] = -7;
        ACTION[13][8] = -7;

        ACTION[14][0] = 16;

        ACTION[15][2] = -2;
        ACTION[15][5] = -2;

        ACTION[16][2] = -4;
        ACTION[16][5] = -4;
        ACTION[16][6] = 17;

        ACTION[17][7] = 18;

        ACTION[18][2] = -5;
        ACTION[18][5] = -5;

        ACTION[19][2] = -3;
        ACTION[19][5] = -3;

        GOTO[0][0] = 1;

        GOTO[3][1] = 4;
        GOTO[3][2] = 19;

        GOTO[6][3] = 7;
        GOTO[6][4] = 13;

        GOTO[9][4] = 10;

        GOTO[14][2] = 15;
    }

     private int gotoColumn(int symbol) {

        if (symbol == FD) return 0;
        if (symbol == PS) return 1;
        if (symbol == P)  return 2;
        if (symbol == E)  return 3;
        if (symbol == T)  return 4;

        return -1;
    }

     private void nextToken() throws IOException {
        next = lexer.next_token();
    }

    public int SA_LR() throws IOException {

        Stack<Integer> stack = new Stack<>();

        stack.push(0);

        prepoznat = false;
        greska = false;

        nextToken();

        while (!prepoznat && !greska) {

            int state = stack.peek();
            int token = next.m_index;

            if (token < 0 ||
                token >= TOKEN_COLUMN.length ||
                TOKEN_COLUMN[token] == -1) {

                greska = true;
                break;
            }

            int column = TOKEN_COLUMN[token];

            int action = ACTION[state][column];

            // Shift
            if (action > 0 && action != ACCEPT) {

                stack.push(token);
                stack.push(action);

                nextToken();
            }

            // Reduce
            else if (action < 0) {

                int rule = -action;

                for (int i = 0; i < RULE_SIZE[rule] * 2; i++) {
                    stack.pop();
                }

                int topState = stack.peek();

                int left = LEFT_MEMBER[rule];

                int gotoCol = gotoColumn(left);

                if (gotoCol == -1) {
                    greska = true;
                    break;
                }

                int newState = GOTO[topState][gotoCol];

                if (newState == 0) {
                    greska = true;
                    break;
                }

                stack.push(left);
                stack.push(newState);
            }

            else if (action == ACCEPT) {

                prepoznat = true;
            }

            else {

                greska = true;
            }
        }

        if (prepoznat) {
            System.out.println("Uspesna sintaksna analiza!");
        } else {
            System.out.println("Sintaksna greska!");
        }

        return prepoznat ? 1 : 0;
    }

    public static void main(String[] args) {

        if (args.length == 0) {
            System.out.println(
                "Nije pronadjen fajl"
            );
            return;
        }

        try (FileReader reader = new FileReader(args[0])) {

            SyntaxAnalyzer sa = new SyntaxAnalyzer(reader);

            sa.SA_LR();

        } catch (IOException e) {

            System.out.println(
                "Greska pri otvaranju fajla: " + e.getMessage()
            );
        }
    }
}
