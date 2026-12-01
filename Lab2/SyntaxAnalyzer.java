
import java.io.IOException;
import java.io.Reader;
import java.util.Stack;
import java.io.FileReader;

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

    private static final int[] LEFT_MEMBER  = {
        0,
        FD,  
        PS,  
        PS,  
        P,   
        P,   
        E,   
        E,   
        T,   
        T    
    };

    private static final int[] RULE_SIZE = {
        0,
        7,  // FD -> ID ( PS ) => E ;
        3,  // PS -> PS , P
        1,  // PS -> P
        1,  // P -> ID
        3,  // P -> ID = CONST
        3,  // E -> E * T
        1,  // E -> T
        1,  // T -> ID
        1   // T -> CONST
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
        TOKEN_COLUMN[sym.CONST] = 1;
        TOKEN_COLUMN[sym.LEFTPAR] = 2;
        TOKEN_COLUMN[sym.RIGHTPAR] = 3;
        TOKEN_COLUMN[sym.ASSIGN] = 4;
        TOKEN_COLUMN[sym.ARROW] = 5;
        TOKEN_COLUMN[sym.SEMICOLON] = 6;
        TOKEN_COLUMN[sym.COMMA] = 7;
        TOKEN_COLUMN[sym.MUL] = 8;
        TOKEN_COLUMN[sym.EOF] = 9;

        ACTION[0][0] = 1;       

        ACTION[1][2] = 3;       

        ACTION[2][9] = ACCEPT;  

        ACTION[3][0] = 4;       

        ACTION[4][3] = -4;      
        ACTION[4][4] = 7;       
        ACTION[4][7] = -4;      

        ACTION[5][3] = 8;       
        ACTION[5][7] = 9;       

        ACTION[6][3] = -3;      
        ACTION[6][7] = -3;      

        ACTION[7][1] = 10;      

        ACTION[8][5] = 11;      

        ACTION[9][0] = 4;       

        ACTION[10][3] = -5;     
        ACTION[10][7] = -5;    

        ACTION[11][0] = 13;     
        ACTION[11][1] = 14;     

        ACTION[12][3] = -2;    
        ACTION[12][7] = -2;    

        ACTION[13][6] = -8;     
        ACTION[13][8] = -8;     

        ACTION[14][6] = -9;     
        ACTION[14][8] = -9;     

        ACTION[15][6] = 17;     
        ACTION[15][8] = 18;     

        ACTION[16][6] = -7;   
        ACTION[16][8] = -7;   

        ACTION[17][9] = -1;    

        ACTION[18][0] = 13;     
        ACTION[18][1] = 14;     
        ACTION[19][6] = -6;     
        ACTION[19][8] = -6;     

        GOTO[0][0] = 2;

        GOTO[3][1] = 5;
        GOTO[3][2] = 6;

        GOTO[9][2] = 12;

        GOTO[11][3] = 15;
        GOTO[11][4] = 16;

        GOTO[18][4] = 19;
    }

    private int gotoColumn(int symbol) {

        if (symbol == FD) return 0;
        if (symbol == PS) return 1;
        if (symbol == P)  return 2;
        if (symbol == E)  return 3;
        if (symbol == T)  return 4;

        return -1;
    }

    private void nextToken() {
        try {
            next = lexer.next_token();
        } catch (IOException e) {
            
        }
    }
    public int SA_LR() {

        Stack<Integer> stack = new Stack<>();

        stack.push(0);

        prepoznat = false;
        greska = false;

        nextToken();

        while (!prepoznat && !greska) {

            int state = stack.peek();

            int token = next.m_index;

            if (token < 0 || token >= TOKEN_COLUMN.length
                    || TOKEN_COLUMN[token] == -1) {

                greska = true;
                break;
            }

            int column = TOKEN_COLUMN[token];

            int action = ACTION[state][column];

            if (action > 0 && action != ACCEPT) {

                stack.push(token);
                stack.push(action);

                nextToken();
            }

            else if (action < 0) {

                int rule = -action;

                for (int i = 0; i < RULE_SIZE[rule] * 2; i++) {
                    stack.pop();
                }

                int topState = stack.peek();

                int left = LEFT_MEMBER[rule];

                int gotoCol = gotoColumn(left);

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
            System.out.println("Sintaksna analiza uspesna!");
        } else {
            System.out.println("Sintaksna greska!");
        }

        return prepoznat ? 1 : 0;
    }

    public static void main(String[] args) {

        if (args.length == 0) {
            System.out.println("Nije prosledjena putanja do ulaznog fajla!");
            return;
        }

        try {
            FileReader reader = new FileReader(args[0]);

            SyntaxAnalyzer sa = new SyntaxAnalyzer(reader);

            sa.SA_LR();

            reader.close();

        } catch (IOException e) {
            System.out.println("Greska pri otvaranju fajla: " + e.getMessage());
        }
    }

}

