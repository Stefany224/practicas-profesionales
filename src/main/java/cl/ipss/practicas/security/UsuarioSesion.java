package cl.ipss.practicas.security;

import cl.ipss.practicas.entity.Usuario;
import cl.ipss.practicas.enums.Rol;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

// UsuarioSesion es el usuario que inicio sesion, guarda solo lo necesario y no la entidad completa
// porque la sesion vive mas que la transaccion y una entidad ahi quedaria desconectada de la base
public final class UsuarioSesion implements UserDetails {

    private static final long serialVersionUID = 1L;

    private final Long id;
    private final String email;
    private final String password;
    private final Rol rol;
    private final boolean activo;

    public UsuarioSesion(Usuario usuario) {
        this.id = usuario.getId();
        this.email = usuario.getEmail();
        this.password = usuario.getPassword();
        this.rol = usuario.getRol();
        this.activo = usuario.isActivo();
    }

    public Long getId() { return id; }
    public Rol getRol() { return rol; }

    public boolean esProfesor() {
        return rol == Rol.PROFESOR;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + rol.name()));
    }

    @Override
    public String getPassword() { return password; }

    @Override
    public String getUsername() { return email; }

    @Override
    public boolean isEnabled() { return activo; }
}
