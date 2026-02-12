/* matricola/cognome
Accetto solo
Turno T2: cognomi la cui iniziale e compresa tra A e K, e il numero di matricola ` e pari; `
Turno T3: cognomi la cui iniziale e compresa tra L e Z, e il numero di matricola ` e dispari;
 q0(inizio) --- qP(matricola pari) --- qD(matricola dispari) --- qC(cognome) 
*/

public class Es1punto3 {

    public static boolean scan(String s) {
        int state = 0;
        int i = 0;
        boolean pari = true;

        while (state >= 0 && i < s.length()) {
            char ch = s.charAt(i++);

            switch (state) {

                case 0: // numero oppure errore
                    if (Character.isDigit(ch)) {
                        pari = (ch % 2 == 0);  //se il bit finale e' pari allora ch sara' pari
                        state = 1;
                    } else
                        state = -1;
                    break;

                case 1: // altri numeri della matricola
                    if (Character.isDigit(ch)) {
                        pari = (ch % 2 == 0);
                    } else if (Character.isLetter(ch)) { // prima lettera del cognome
                        if (pari && ch >= 'A' && ch <= 'K') //T2
                            state = 2;
                        else if (!pari && ch >= 'L' && ch <= 'Z') //T3
                            state = 2;
                        else
                            state = -1;
                    } else
                        state = -1;
                    break;

                case 2: // cognome 1 o + lettere
                    if (Character.isLetter(ch))
                        state = 2;
                    else
                        state = -1;
                    break;
            }
        }

        return state == 2;
    }

    public static void main(String[] args) {
        String[] tests = {"1064893Muresan","123456Bianchi","122B","654322","Rossi"};

        for (String s : tests) {
            System.out.println(s + " -> " + (scan(s) ? "OK" : "NOPE"));
        }
    }
}