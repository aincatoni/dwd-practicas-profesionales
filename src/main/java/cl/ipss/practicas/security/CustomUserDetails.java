package cl.ipss.practicas.security;

import cl.ipss.practicas.model.Persona;
import cl.ipss.practicas.model.RolUsuario;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/**
 * Adaptador de Persona a UserDetails de Spring Security, conservando ID, nombre completo y rol.
 */
@Getter
public class CustomUserDetails implements UserDetails {

    private final Long id;
    private final String username;
    private final String password;
    private final String nombreCompleto;
    private final RolUsuario rol;
    private final List<GrantedAuthority> authorities;

    public CustomUserDetails(Persona persona) {
        this.id = persona.getId();
        this.username = persona.getUsername();
        this.password = persona.getPasswordHash();
        this.nombreCompleto = persona.getNombreCompleto();
        this.rol = persona.getRol();
        this.authorities = List.of(new SimpleGrantedAuthority("ROLE_" + persona.getRol().name()));
    }

    public UsuarioActual toUsuarioActual() {
        return new UsuarioActual(id, username, rol);
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return username;
    }
}
