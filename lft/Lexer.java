import java.io.*; 
import java.util.*;

public class Lexer {

    public static int line = 1;
    private char peek = ' ';
    
    private void readch(BufferedReader br) {
        try {
            peek = (char) br.read();
        } catch (IOException exc) {
            peek = (char) -1; // ERROR
        }
    }

    public Token lexical_scan(BufferedReader br) {
        while (peek == ' ' || peek == '\t' || peek == '\n'  || peek == '\r') {
            if (peek == '\n') line++;
            readch(br);
        }
        
        switch (peek) {
            case '!':
                peek = ' ';
                return Token.not;
            // ... gestire i casi di ( ) [ ] { } + - * / ; , ... //
            case '(':
                peek = ' ';
                return Token.lpt;
            case ')':
                peek = ' ';
                return Token.rpt;
            case '[':
                peek = ' ';
                return Token.lpq;
            case ']':
                peek = ' ';
                return Token.rpq;
            case '{':
                peek = ' ';
                return Token.lpg;
            case '}':
                peek = ' ';
                return Token.rpg;
            case '+':
                peek = ' ';
                return Token.plus;
            case '-':
                peek = ' ';
                return Token.minus;
            case '*':
                peek = ' ';
                return Token.mult;
            case '/':
                readch(br);
                if (peek == '*') { // /*
                    char prev = 0;
                    readch(br);
                    while (peek != (char)-1) {
                        if (prev == '*' && peek == '/') {
                            peek = ' ';
                            return lexical_scan(br); // continua a scansionare dal prossimo token
                        }
                        prev = peek;
                        readch(br);
                    }
                    System.err.println("Unfinished comment at line: " + line);
                    return null;
                }
                if (peek == '/') {
                while (peek != '\n' && peek != (char)-1) { // \n oppure EOF
                    readch(br);
                }
                return lexical_scan(br);
            }
            return Token.div;
            case ';':
                peek = ' ';
                return Token.semicolon;
            case ',':
                peek = ' ';
                return Token.comma;

                
		// ... gestire i casi di || < > <= >= == <> ... //
            case '&':
                readch(br);
                if (peek == '&') {
                    peek = ' ';
                    return Word.and;
                } else {
                    System.err.println("Erroneous character"
                            + " after & : "  + peek );
                    return null;
                }

            case '|':
                readch(br);
                if (peek == '|') {
                    peek = ' ';
                    return Word.or;
                } else {
                    System.err.println("Erroneous character"
                            + " after | : "  + peek );
                    return null;
                }

            case ':':
                readch(br);
                if (peek == '=') {
                    peek = ' ';
                    return Word.init;
                } else {
                    System.err.println("Erroneous character"
                            + " after ':' : "  + peek );
                    return null;
                }

            // RELOP: <, <=, <>, >, >=, ==
            case '<':
                readch(br);
                if (peek == '=') { //<=
                    peek = ' ';
                    return Word.le;
                } else if (peek == '>') { //<>
                    peek = ' ';
                    return Word.ne;
                } else{ //<
                    return Word.lt;
                }

            case '>':
                readch(br);
                if (peek == '=') { //>=
                    peek = ' ';
                    return Word.ge;
                } else { //>
                    return Word.gt;
                }

            case '=':
                readch(br);
                if (peek == '=') {
                    peek = ' ';
                    return Word.eq;
                } else {
                    System.err.println("Erroneous character"
                            + " after = : "  + peek );
                    return null;
                }
          
            case (char)-1:
                return new Token(Tag.EOF);

            default:
                if (Character.isLetter(peek) || peek == '_') {
                    String s = "";
                    boolean check = false;  //controlla se lettera o numero è presente
                    do if (Character.isLetter(peek) || Character.isDigit(peek)) {
                        check = true;
                        s = s + peek;
                        readch(br);
                    } while (Character.isLetterOrDigit(peek) || peek == '_');
                    if (!check) {
                        System.err.println("Underscores only " + line + ": " + s);
                        return null;
                    }
                    if (s.equals("assign")) return Word.assign;
                    if (s.equals("to"))     return Word.to;
                    if (s.equals("if"))     return Word.iftok;
                    if (s.equals("else"))   return Word.elsetok;
                    if (s.equals("do"))     return Word.dotok;
                    if (s.equals("for"))    return Word.fortok;
                    if (s.equals("begin"))  return Word.begin;
                    if (s.equals("end"))    return Word.end;
                    if (s.equals("print"))  return Word.print;
                    if (s.equals("read"))   return Word.read;

                return new Word(Tag.ID, s);

                } else if (Character.isDigit(peek)) {
                    int val = 0;
                    do {
                        val = val * 10 + (peek - '0');
                        readch(br);
                    } while (Character.isDigit(peek));
                    return new NumberTok(val);

                } else {
                        System.err.println("Erroneous character: " 
                                + peek );
                        return null;
                }
         }
    }
		
    public static void main(String[] args) {
        Lexer lex = new Lexer();
        String path = "...path..."; // il percorso del file da leggere
        try {
            BufferedReader br = new BufferedReader(new FileReader(path));
            Token tok;
            do {
                tok = lex.lexical_scan(br);
                System.out.println("Scan: " + tok);
            } while (tok.tag != Tag.EOF);
            br.close();
        } catch (IOException e) {e.printStackTrace();}    
    }

}