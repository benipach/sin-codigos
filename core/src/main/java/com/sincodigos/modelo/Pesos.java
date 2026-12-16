package com.sincodigos.modelo;

import java.util.Locale;

// escribe la plata como en Argentina, 160000 queda "$160.000"
public class Pesos {
    public static String formatear(int cantidad) {
        // %,d separa los miles con coma (estilo EEUU) y después la cambio por punto
        return "$" + String.format(Locale.US, "%,d", cantidad).replace(',', '.');
    }
}
