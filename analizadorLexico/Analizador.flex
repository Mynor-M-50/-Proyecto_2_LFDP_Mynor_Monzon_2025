%%
%class AnalizadorLexico
%public
%unicode
%line
%column
%type int

%{
  public String lexema;
  public int fila;
  public int columna;
%}

%%

/* COMENTARIOS */

// Comentarios en bloque
"/*"([^*]|\*+[^*/])*\*+"/" {
    System.out.println("COMENTARIO EN BLOQUE: " + yytext());
    lexema = yytext();
    fila = yyline + 1;
    columna = yycolumn + 1;
    return 100; // Puedes usar este número para comentarios en bloque si deseas ignorarlos en la tabla
}

// Comentarios de una línea
\#[^\n\r]* {
    System.out.println("COMENTARIO DE UNA LINEA: " + yytext());
    lexema = yytext();
    fila = yyline + 1;
    columna = yycolumn + 1;
    return 101; // Otro número especial para comentarios de una línea
}

/* ESPACIOS */

[ \t\r\n\f]+ {
    // Ignorar espacios y saltos de línea
}

/* LITERALES */

\"([^\"\n])*\" {
    System.out.println("LITERAL: " + yytext());
    lexema = yytext();
    fila = yyline + 1;
    columna = yycolumn + 1;
    return 11;
}

/* NÚMEROS */

[+-]?([1-9][0-9]*|0) {
    System.out.println("NUMERO: " + yytext());
    lexema = yytext();
    fila = yyline + 1;
    columna = yycolumn + 1;
    return 9;
}

/* IDENTIFICADORES */

\$[a-zA-Z][a-zA-Z0-9_\-]* {
    System.out.println("IDENTIFICADOR: " + yytext());
    lexema = yytext();
    fila = yyline + 1;
    columna = yycolumn + 1;
    return 10;
}

/* PALABRAS RESERVADAS */

"PRINT"|"END"|"REPEAT"|"INIT"|"IF"|"TRUE"|"FALSE"|"THEN" {
    System.out.println("PALABRA RESERVADA: " + yytext());
    lexema = yytext();
    fila = yyline + 1;
    columna = yycolumn + 1;
    return 1;
}

/* OPERADORES */

"\^" {
    System.out.println("POTENCIA: " + yytext());
    lexema = yytext();
    fila = yyline + 1;
    columna = yycolumn + 1;
    return 12;
}

"*" {
    System.out.println("MULTIPLICACION: " + yytext());
    lexema = yytext();
    fila = yyline + 1;
    columna = yycolumn + 1;
    return 5;
}

"/" {
    System.out.println("DIVISION: " + yytext());
    lexema = yytext();
    fila = yyline + 1;
    columna = yycolumn + 1;
    return 6;
}

"+" {
    System.out.println("SUMA: " + yytext());
    lexema = yytext();
    fila = yyline + 1;
    columna = yycolumn + 1;
    return 3;
}

"-" {
    System.out.println("RESTA: " + yytext());
    lexema = yytext();
    fila = yyline + 1;
    columna = yycolumn + 1;
    return 4;
}

"=" {
    System.out.println("ASIGNACION: " + yytext());
    lexema = yytext();
    fila = yyline + 1;
    columna = yycolumn + 1;
    return 2;
}

/* SÍMBOLOS ESTRUCTURALES */

"(" {
    System.out.println("PARENTESIS IZQUIERDO: " + yytext());
    lexema = yytext();
    fila = yyline + 1;
    columna = yycolumn + 1;
    return 7;
}

")" {
    System.out.println("PARENTESIS DERECHO: " + yytext());
    lexema = yytext();
    fila = yyline + 1;
    columna = yycolumn + 1;
    return 8;
}

/* TOKEN NO RECONOCIDO */

. {
    System.out.println("ERROR LEXICO: " + yytext());
    lexema = yytext();
    fila = yyline + 1;
    columna = yycolumn + 1;
    return 999;
}

/* FIN DE ARCHIVO */

<<EOF>> {
    return YYEOF;
}
