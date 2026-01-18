package com.base.spring_security.persistence.entity.security;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

@Entity
@Table(name = "\"user\"")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@EqualsAndHashCode(of = "id") // SOLO CAMPARA IDS
public class User implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(unique = true)
    private String username;

    private String password;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "role_id")
    private Role role;

    // ========== MÉTODOS DE UserDetails ==========

    /**
     * Devuelve los roles y permisos del usuario como GrantedAuthority.
     * Todo:Spring Security usa este método para verificar permisos con @PreAuthorize.
     * <p>
     * Ejemplo de retorno:
     * [
     *   SimpleGrantedAuthority("ROLE_ADMIN"),
     *   SimpleGrantedAuthority("READ_USERS"),
     *   SimpleGrantedAuthority("WRITE_USERS")
     * ]
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // Validación: si no hay rol o no hay permisos, retorna lista vacía
        if (role == null || role.getGrantedPermissions() == null) {
            return Collections.emptyList();
        }

        // Lista mutable donde agregaremos todas las authorities
        List<SimpleGrantedAuthority> authorities = new ArrayList<>();

        // PASO 1: Agregar el ROL (con prefijo "ROLE_")
        // Spring Security requiere el prefijo "ROLE_" para hasRole()
        // Ejemplo: "ADMIN" se convierte en "ROLE_ADMIN"
        authorities.add(new SimpleGrantedAuthority("ROLE_" + role.getName()));

        // PASO 2: Agregar los PERMISOS ESPECÍFICOS
        // Recorremos todos los permisos asociados al rol
        role.getGrantedPermissions().stream()
                // Transformamos cada GrantedPermission en SimpleGrantedAuthority
                .map(grantedPermission -> {
                    // grantedPermission.getOperation() → Objeto Operation
                    // .getName() → Nombre de la operación (ej: "READ_USERS")
                    String operationName = grantedPermission.getOperation().getName();

                    // Creamos el SimpleGrantedAuthority con el nombre de la operación
                    return new SimpleGrantedAuthority(operationName);
                })
                // Agregamos cada authority a nuestra lista
                .forEach(authorities::add); // Equivale a: authority -> authorities.add(authority)

        // Retornamos la lista completa: [ROLE_XXX, PERMISSION1, PERMISSION2, ...]
        return authorities;
    }


    /* Devuelve el nombre de usuario que se usará para login */
    @Override
    public String getUsername() {
        return username;
    }

    /* Password getter ya viene de Lombok (@Getter) */
    // public String getPassword() { return password; }  <-- no hace falta

    /* Los demás métodos de UserDetails usan el valor por defecto (true) */
    // isAccountNonExpired(), isAccountNonLocked(), isCredentialsNonExpired(), isEnabled()
    // no son necesarios si no quieres lógica extra
}
