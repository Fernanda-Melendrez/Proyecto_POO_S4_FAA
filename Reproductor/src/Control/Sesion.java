package Control;

/** Identifica al usuario que inicio sesion y sus permisos. */
public final class Sesion {
    private final Usuario usuario;

    Sesion(Usuario usuario) {
        if (usuario == null) throw new IllegalArgumentException("Usuario no valido.");
        this.usuario = usuario;
    }

    public String getNombreUsuario() { return usuario.getNombre(); }
    public Rol getRol() { return usuario.getRol(); }
    public boolean esAdministrador() { return usuario.getRol() == Rol.ADMINISTRADOR; }
}
