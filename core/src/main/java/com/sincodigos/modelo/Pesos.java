package com.sincodigos.modelo;

import java.util.Locale;

// Escribe una cantidad como se usa en Argentina: 160000 pasa a ser "$160.000".
public class Pesos {
    public static String formatear(int cantidad) {
        // %,d separa los miles con coma (formato de EE.UU.) y después se cambia por punto.
        return "$" + String.format(Locale.US, "%,d", cantidad).replace(',', '.');
    }
}
