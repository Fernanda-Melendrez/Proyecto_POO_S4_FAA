package Control;

/**
 * Acceso de demostracion para la etapa 3, parte 3.
 * Las cuentas fijas se sustituiran por cuentas guardadas en una etapa posterior.
 */
public final class ServicioAutenticacion {
    public Sesion iniciarSesion(String nombre, char[] contrasena) {
        if (nombre == null || contrasena == null || nombre.isBlank() || contrasena.length == 0) {
            throw new IllegalArgumentException("Escribe usuario y contrasena.");
        }
        String usuario = nombre.trim();
        String clave = new String(contrasena);
        if ("admin".equalsIgnoreCase(usuario) && "Admin1234!".equals(clave)) {
            return new Sesion(new Usuario("admin", Rol.ADMINISTRADOR));
        }
        if ("usuario".equalsIgnoreCase(usuario) && "Usuario1234!".equals(clave)) {
            return new Sesion(new Usuario("usuario", Rol.USUARIO));
        }
        throw new IllegalArgumentException("Usuario o contrasena incorrectos.");
    }
}
