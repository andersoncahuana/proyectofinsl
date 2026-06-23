package pe.edu.upeu.proyectoVentas.dto;

import pe.edu.upeu.proyectoVentas.model.Usuario;

public class SessionManager {
    private static SessionManager instance;
    private Usuario usuarioLogueado;

    private SessionManager() {}

    public static synchronized SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    public Usuario getUsuarioLogueado() {
        return usuarioLogueado;
    }

    public void setUsuarioLogueado(Usuario usuarioLogueado) {
        this.usuarioLogueado = usuarioLogueado;
    }
}
