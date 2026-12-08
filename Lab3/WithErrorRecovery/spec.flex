// import section
import java_cup.runtime.*;

%%

%class MPLexer

%cup

%line
%column

%eofval{
	return new Symbol(sym.EOF);
%eofval}

%{
   public int getLine()
   {
      return yyline;
   }
%}

%xstate COMMENT

letter = [a-zA-Z]
digit = [0-9]
digits = {digit}+
exponent = E[+-]?{digits}

%%

"--" { yybegin( COMMENT ); }
<COMMENT>~"--" { yybegin( YYINITIAL ); }

[\t\n\r ] { ; }
"(" { return new Symbol( sym.LEFTPAR, yyline, yycolumn ); }
")" { return new Symbol( sym.RIGHTPAR, yyline, yycolumn ); }
"{" { return new Symbol( sym.LEFTBRACE, yyline, yycolumn ); }
"}" { return new Symbol( sym.RIGHTBRACE, yyline, yycolumn ); }

// separators
":" { return new Symbol( sym.COLON, yyline, yycolumn ); }
"=>" { return new Symbol( sym.ARROW, yyline, yycolumn ); }
"," { return new Symbol( sym.COMMA, yyline, yycolumn ); }
"=" { return new Symbol( sym.ASSIGN, yyline, yycolumn ); }
";" { return new Symbol( sym.SEMICOLON, yyline, yycolumn ); }

// keywords
"program" { return new Symbol( sym.PROGRAM, yyline, yycolumn ); }
"int" { return new Symbol( sym.INT, yyline, yycolumn ); }
"char" { return new Symbol( sym.CHAR, yyline, yycolumn ); }
"float" { return new Symbol( sym.FLOAT, yyline, yycolumn ); }
"end" { return new Symbol( sym.END, yyline, yycolumn ); }

// identifiers
{letter}({letter}|{digit})* { return new Symbol( sym.ID, yyline, yycolumn, yytext() ); }

// constants
// int
0[0-7]+ { return new Symbol( sym.CONST, yyline, yycolumn, yytext() ); }
0x[0-9a-fA-F]+ { return new Symbol( sym.CONST, yyline, yycolumn, yytext() ); }
{digits} { return new Symbol( sym.CONST, yyline, yycolumn, yytext() ); }

// float
{digits}\.{digits}?{exponent}? { return new Symbol( sym.CONST, yyline, yycolumn, yytext() ); }
\.{digits}{exponent}? { return new Symbol( sym.CONST, yyline, yycolumn, yytext() ); }

// char
\'[^]\' { return new Symbol( sym.CONST, yyline, yycolumn, yytext() ); }

// error handling
. { if (yytext() != null && yytext().length() > 0) System.out.println( "ERROR: " + yytext() ); }