package ar.edu.uade.municipio_frontend.Utilities;

public class PhoneValidation {
    /** Devuelve el teléfono como entero de 32 bits, o null si no lo es. */
    public static Integer parse(String phone) {
        try {
            return Integer.parseInt(phone);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
