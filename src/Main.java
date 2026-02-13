
import java.io.BufferedReader;
import java.io.StringReader;

public class Main {
    public static void main(String[] args) {
        try {
            // Opción 2: Analizar una cadena directamente
            String texto = """
                PRINT
                $variable
                42
                "una cadena"
                (14 * 8 + 12) / 2
                /* comentario
                de varias líneas */
                """; 

            // Crear un BufferedReader a partir de la cadena
            BufferedReader reader = new BufferedReader(new StringReader(texto));

            // Crear el analizador léxico
            AnalizadorLexico lexer = new AnalizadorLexico(reader);

            // Ejecutar el análisis léxico
            int token;
            while ((token = lexer.yylex()) != AnalizadorLexico.YYEOF) {
                // Imprimir el token que se ha procesado
                System.out.println("Token: " + token);
            }

            // Crear e iniciar la interfaz gráfica
            javax.swing.SwingUtilities.invokeLater(new Runnable() {
                @Override
                public void run() {
                    // Crear y mostrar la interfaz gráfica
                    InterfazAnalizador interfaz = new InterfazAnalizador();
                    interfaz.setVisible(true);
                }
            });

        } catch (Exception e) {
            System.out.println("Error en ejecución: " + e.getMessage());
        }
    }
}


