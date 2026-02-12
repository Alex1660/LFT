/* q0(inzio) --- q1(lettera/lettere) --- q2(_) --- q3(lettere/cifre) */
/* q1 e q3 stati finali, q0 q2 non finali */

public class Es1punto2 {
    public static boolean scan(String s) {
        int state = 0;
        int i = 0;

        while (state >= 0 && i < s.length()) {
            char ch = s.charAt(i++);

            switch (state) {

                case 0: // q0 accetta lettera o _
                    if (Character.isLetter(ch)) 
                        state = 1;
                    else if (ch == '_')
                        state = 2;
                    else
                        state = -1;
                    break;

                case 2: // primo ch _
                    if (ch == '_')
                        state = 2;
                    else if (Character.isLetter(ch))
                        state = 1;
                    else if (Character.isDigit(ch))
                        state = 3;
                    else
                        state = -1;
                    break;

                case 1:
                case 3: // q3 qualsiasi purche' appartenga all'alfabeto
                    if (Character.isLetter(ch) || Character.isDigit(ch) || ch == '_')
                        state = 3;
                    else
                        state = -1;
                    break;
            }
        }

        return state == 1 || state == 3;
    }

    public static void main(String[] args) {
    String[] tests = { "x", "lft_lab", "__", "_temp", "5x", "a_1"};
    for (String s : tests) {
        System.out.println(s + " -> " + (scan(s) ? "OK" : "NOPE"));
        }
    }
}