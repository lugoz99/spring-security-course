package com.base.spring_security.util;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.Arrays;
import java.util.List;


@AllArgsConstructor
@Getter
public enum Rol {
    ROLE_ADMINISTRATOR(Arrays.asList(
            RolePermission.READ_ALL_PRODUCTS,
            RolePermission.READ_ONE_PRODUCT,
            RolePermission.CREATE_PRODUCT,
            RolePermission.UPDATE_CATEGORY,
            RolePermission.DISABLED_PRODUCT,
            RolePermission.READ_ALL_CATEGORIES,
            RolePermission.READ_ONE_CATEGORY,
            RolePermission.CREATE_CATEGORY,
            RolePermission.UPDATE_CATEGORY,
            RolePermission.DISABLED_CATEGORY,
            RolePermission.READ_MY_PROFILE

    )),
    ROLE_ASSISTANT_ADMINISTRATOR(Arrays.asList(
            RolePermission.READ_ALL_PRODUCTS,
            RolePermission.READ_ONE_PRODUCT,
            RolePermission.UPDATE_CATEGORY,
            RolePermission.READ_ALL_CATEGORIES,
            RolePermission.READ_ONE_CATEGORY,
            RolePermission.UPDATE_CATEGORY,
            RolePermission.READ_MY_PROFILE
    )),
    ROLE_CUSTOMER(List.of(
            RolePermission.READ_MY_PROFILE
    ));

    private final List<RolePermission> rolePermissionList;
}
