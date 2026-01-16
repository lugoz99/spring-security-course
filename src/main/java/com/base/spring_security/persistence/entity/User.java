package com.base.spring_security.persistence.entity;

import com.base.spring_security.util.Rol;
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
@Table(name = "\"users\"")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class User implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(unique = true)
    private String username;

    private String password;

    @Enumerated(EnumType.STRING)
    private Rol role;

    /* Devuelve los roles/permisos del usuario como GrantedAuthority para Spring Security */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        if (role == null || role.getRolePermissionList() == null) {
            return Collections.emptyList(); // Lista vacía si no hay rol/permiso
        }
        List<SimpleGrantedAuthority> authorityList = new ArrayList<>(role.getRolePermissionList().stream()
                .map(each -> new SimpleGrantedAuthority(each.name()))
                .toList());
        authorityList.add(new SimpleGrantedAuthority("ROLE_"+this.role.name()));
        return authorityList;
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
