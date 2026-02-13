
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.*;
import javax.swing.JTextArea;

public class AnalizadorSintactico {

    private List<Token> tokens;
    private int indiceActual = 0;
    private Map<String, Integer> tablaSimbolos = new HashMap<>();
    private BufferedWriter salida;
    private JTextArea areaErrores;

    public AnalizadorSintactico(List<Token> tokens, String rutaArchivoSalida, JTextArea areaErrores) {
        this.tokens = tokens;
        this.areaErrores = areaErrores;
        try {
            salida = new BufferedWriter(new FileWriter(rutaArchivoSalida));
        } catch (IOException e) {
            reportar("No se pudo crear el archivo de salida.");
        }
    }

    public void cerrarSalida() {
        try {
            if (salida != null) {
                salida.close();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void analizar() {
        while (!tokenActual().getTipo().equals("EOF")) {
            if (!esSentencia()) {
                error("Sentencia no reconocida", tokenActual());
                break;
            }
        }

        reportar("Análisis sintáctico exitoso.");
    }

    private void reportar(String mensaje) {
        // Mostrar mensaje de éxito y los valores analizados en el cuadro de errores
        if (areaErrores != null) {
            areaErrores.append(mensaje + "\n");
            for (Token token : tokens) {
                if (token.getTipo().equals("NUMERO") || token.getTipo().equals("LITERAL")) {
                    areaErrores.append(token.getLexema() + "\n"); // Imprimir solo el valor
                }
            }
        }
    }

    private boolean esSentencia() {
        Token t = tokenActual();
        return switch (t.getTipo()) {
            case "PRINT" ->
                esPrint();
            case "REPEAT" ->
                esRepeat();
            case "IF" ->
                esIf();
            case "IDENTIFICADOR" ->
                esAsignacion();
            case "EXPRESION" ->
                esExpresion();
            default ->
                false;
        };
    }

    private boolean esPrint() {
        if (tokenActual().getTipo().equals("PRINT")) {
            avanzar();
            Token val = tokenActual();

            if (val.getTipo().equals("LITERAL") || val.getTipo().equals("NUMERO") || val.getTipo().equals("IDENTIFICADOR")) {
                avanzar();

                if (tokenActual().getTipo().equals("END")) {
                    avanzar();
                    try {
                        if (val.getTipo().equals("LITERAL")) {
                            salida.write(val.getLexema().replaceAll("\"", "") + "\n");
                        } else if (val.getTipo().equals("NUMERO")) {
                            salida.write(val.getLexema() + "\n");
                        } else {
                            Integer valor = tablaSimbolos.get(val.getLexema());
                            if (valor != null) {
                                salida.write(valor + "\n");
                            } else {
                                error("Identificador sin valor asignado: " + val.getLexema(), val);
                                return false;
                            }
                        }
                    } catch (IOException e) {
                        error("No se pudo escribir en el archivo de salida.", val);
                        return false;
                    }
                    return true;
                } else {
                    error("Se esperaba 'END' después del valor.", tokenActual());
                    return false;
                }
            } else {
                error("Se esperaba LITERAL, NUMERO o IDENTIFICADOR después de PRINT.", val);
                return false;
            }
        }
        return false;
    }

    private boolean esRepeat() {
        if (tokenActual().getTipo().equals("REPEAT")) {
            avanzar();
            Token repeticiones = tokenActual();
            if (repeticiones.getTipo().equals("NUMERO") || repeticiones.getTipo().equals("IDENTIFICADOR")) {
                avanzar();
                if (tokenActual().getTipo().equals("INIT")) {
                    avanzar();
                    while (tokenActual().getTipo().equals("PRINT")) {
                        esPrint();
                    }
                    if (tokenActual().getTipo().equals("END")) {
                        avanzar();
                        return true;
                    } else {
                        error("Se esperaba 'END' después de las instrucciones PRINT.", tokenActual());
                        return false;
                    }
                } else {
                    error("Se esperaba 'INIT' después del número o identificador en REPEAT.", tokenActual());
                    return false;
                }
            } else {
                error("Se esperaba un número o identificador después de 'REPEAT'.", repeticiones);
                return false;
            }
        }
        return false;
    }

    private boolean esIf() {
        if (tokenActual().getTipo().equals("IF")) {
            avanzar();  // Avanzamos al siguiente token
            Token cond = tokenActual();  // Obtenemos la condición

            // Si la condición es TRUE, procesamos el PRINT
            if (cond.getTipo().equals("TRUE")) {
                avanzar();  // Avanzamos al siguiente token (THEN)
                if (tokenActual().getTipo().equals("THEN")) {
                    avanzar();  // Avanzamos al siguiente token
                    if (tokenActual().getTipo().equals("PRINTS")) { // Ahora verificamos el PRINT
                        Token printValue = tokenActual();  // Obtenemos el valor del PRINT
                        avanzar();
                        try {
                            if (printValue.getTipo().equals("LITERAL")) {
                                salida.write(printValue.getLexema().replaceAll("\"", "") + "\n");  // Escribimos el valor sin comillas
                            } else if (printValue.getTipo().equals("NUMERO")) {
                                salida.write(printValue.getLexema() + "\n");  // Escribimos el número
                            } else if (printValue.getTipo().equals("IDENTIFICADOR")) {
                                Integer valor = tablaSimbolos.get(printValue.getLexema());  // Obtenemos el valor del identificador
                                if (valor != null) {
                                    salida.write(valor + "\n");  // Escribimos el valor numérico almacenado
                                } else {
                                    error("Identificador sin valor asignado: " + printValue.getLexema(), printValue);
                                    return false;
                                }
                            }
                        } catch (IOException e) {
                            error("No se pudo escribir en el archivo de salida.", printValue);
                            return false;
                        }
                    }

                    // Esperamos el END al final
                    if (tokenActual().getTipo().equals("END")) {
                        avanzar();  // Avanzamos al siguiente token
                        return true;  // Estructura IF procesada correctamente
                    } else {
                        error("Se esperaba 'END' después de la estructura IF.", tokenActual());
                        return false;
                    }
                } else {
                    error("Se esperaba 'THEN' después de la condición en IF.", tokenActual());
                    return false;
                }
            }

            // Si la condición es FALSE, simplemente no ejecutamos el PRINT
            if (cond.getTipo().equals("FALSE")) {
                avanzar();  
                if (tokenActual().getTipo().equals("THEN")) {
                    avanzar();  
                   
                    if (tokenActual().getTipo().equals("END")) {
                        avanzar();  
                        return true; 
                    } else {
                        error("Se esperaba 'END' después de la estructura IF.", tokenActual());
                        return false;
                    }
                } else {
                    error("Se esperaba 'THEN' después de la condición en IF.", tokenActual());
                    return false;
                }
            }

            // Si la condición no es ni TRUE ni FALSE, lanzamos un error
            error("Se esperaba 'TRUE' o 'FALSE' después de IF.", cond);
            return false;
        }
        return false;
    }

    private boolean esAsignacion() {
        if (tokenActual().getTipo().equals("IDENTIFICADOR")) {
            Token id = tokenActual();
            avanzar();

            if (tokenActual().getTipo().equals("=")) {
                avanzar();
                if (esExpresion()) {
                    if (tokenActual().getTipo().equals("END")) {
                        avanzar();
                        return true;
                    } else {
                        error("Se esperaba 'END' después de la expresión de asignación.", tokenActual());
                        return false;
                    }
                } else {
                    error("Se esperaba una expresión después del signo '='.", tokenActual());
                    return false;
                }
            } else {
                error("Se esperaba '=' después del identificador.", tokenActual());
                return false;
            }
        }
        return false;
    }

    private boolean esExpresion() {
        // Comienza con un número o identificador
        if (tokenActual().getTipo().equals("NUMERO") || tokenActual().getTipo().equals("IDENTIFICADOR")) {
            // Guardamos el valor inicial
            Token valor = tokenActual();
            double resultado = obtenerValor(valor);  // Obtiene el valor del número o identificador
            avanzar();

            // Mientras haya operadores (SUMA, RESTA, MULTIPLICACION, DIVISION), continuamos procesando la expresión
            while (tokenActual().getTipo().equals("SUMA") || tokenActual().getTipo().equals("RESTA")
                    || tokenActual().getTipo().equals("MULTIPLICACION") || tokenActual().getTipo().equals("DIVISION")) {

                String operador = tokenActual().getLexema(); // Obtiene el operador (+, -, *, /)
                avanzar();  // Avanzamos al siguiente token (que debería ser un número o identificador)

                if (!(tokenActual().getTipo().equals("NUMERO") || tokenActual().getTipo().equals("IDENTIFICADOR"))) {
                    error("Se esperaba un número o identificador después del operador.", tokenActual());
                    return false;
                }

                Token siguienteValor = tokenActual();
                double valorSiguiente = obtenerValor(siguienteValor);  // Obtiene el valor de la siguiente parte de la expresión
                avanzar(); // Avanzamos al siguiente token

                // Realizamos la operación aritmética según el operador
                switch (operador) {
                    case "+":
                        resultado = resultado + valorSiguiente;
                        break;
                    case "-":
                        resultado = resultado - valorSiguiente;
                        break;
                    case "*":
                        resultado = resultado * valorSiguiente;
                        break;
                    case "/":
                        if (valorSiguiente == 0) {
                            error("División por cero", tokenActual());
                            return false;
                        }
                        resultado = resultado / valorSiguiente;
                        break;
                    default:
                        error("Operador no reconocido: " + operador, tokenActual());
                        return false;
                }
            }

            // Al final de la expresión, podemos almacenar el resultado
            System.out.println("Resultado de la expresión: " + resultado);
        }

        return false;
    }

// Función para obtener el valor de un token (número o identificador)
    private double obtenerValor(Token token) {
        if (token.getTipo().equals("NUMERO")) {
            return Double.parseDouble(token.getLexema());  // Convertimos el número a tipo double
        } else if (token.getTipo().equals("IDENTIFICADOR")) {
            // Aquí buscas el valor en la tabla de símbolos
            Integer valor = tablaSimbolos.get(token.getLexema());
            if (valor == null) {
                error("Identificador sin valor asignado: " + token.getLexema(), token);
                return 0; // Valor por defecto en caso de error
            }
            return valor;
        }
        return 0;
    }

    private Token tokenActual() {
        if (indiceActual < tokens.size()) {
            return tokens.get(indiceActual);
        }
        return new Token("EOF", "", -1, -1);
    }

    private void avanzar() {
        indiceActual++;
    }

    private void error(String mensaje, Token token) {
        String msj = "ERROR SINTÁCTICO: " + mensaje + " en línea " + token.getFila() + ", columna " + token.getColumna() + "\n";
        System.out.println(msj);
        if (areaErrores != null) {
            areaErrores.append(msj);
        }
    }
}
