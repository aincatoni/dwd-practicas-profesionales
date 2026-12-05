package cl.ipss.practicas.validation;

/**
 * Utilidad compartida para normalizar y validar RUTs chilenos (módulo 11).
 */
public final class RutUtils {

    private RutUtils() {
    }

    /**
     * Normaliza un RUT removiendo puntos y espacios, y dejando el dígito verificador en mayúscula.
     */
    public static String normalizar(String rut) {
        if (rut == null) {
            return null;
        }
        return rut.trim().replace(".", "").replace(" ", "").toUpperCase();
    }

    public static boolean esValido(String rut) {
        String limpio = normalizar(rut);
        if (limpio == null || !limpio.matches("^\\d{7,8}-[0-9K]$")) {
            return false;
        }
        String[] partes = limpio.split("-");
        String cuerpo = partes[0];
        char dvIngresado = partes[1].charAt(0);

        int suma = 0;
        int factor = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += Character.getNumericValue(cuerpo.charAt(i)) * factor;
            factor = (factor == 7) ? 2 : factor + 1;
        }
        int resto = 11 - (suma % 11);
        char dvEsperado = switch (resto) {
            case 11 -> '0';
            case 10 -> 'K';
            default -> Character.forDigit(resto, 10);
        };
        return dvIngresado == dvEsperado;
    }
}
