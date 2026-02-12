/* q0(inizio) --- q1(/e*) --- q2(stringa) --- q3(*e/) esattamente come prima, l'unica cosa che cambia e' la sequenza di 'a' e '*' che puo' essere al di fuori del commento */

public class Es1punto6 {

    public static boolean scan(String s) {
        int state = 0;
        int i = 0;

        while (state >= 0 && i < s.length()) {
            char ch = s.charAt(i++);

            switch (state) {

                case 0: // prima di /*
                    if (ch == '/')
                        state = 1;
                    else if (ch == 'a' || ch == '*')
                        state = 0;
                    else
                        state = -1;
                    break;

                case 1: // letto /
                    if (ch == '*')
                        state = 2;
                    else
                        state = 0;
                    break;

                case 2: // inizio commento
                    if (ch == '*')
                        state = 3;
                    else
                        state = 2;
                    break;

                case 3: // possibile fine
                    if (ch == '/') // fine commento
                        state = 0; // dopo la chiusura posso avere altre sequenze di a e *
                    else if (ch == '*')
                        state = 3;
                    else
                        state = 2;
                    break;
            }
        }

        // accetto solo se NON sono dentro un commento
        return state == 0 || state == 1;
    }

    public static void main(String[] args) {
        String[] tests = {"aaa/****/aa","aa/*a*a*/","aaaa","/****/","/*aa*/","*/a","a/**/***a","a/**/***/a","a/**/aa/***/a","aaa/*/aa","a/**//***a","aa/*aa"};

        for (String s : tests) {
            System.out.println(s + " -> " + (scan(s) ? "OK" : "NOPE"));
        }
    }
}