package com.base.spring_security.util;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.List;


@AllArgsConstructor
@Getter
public enum RolEnum {
    ADMINISTRATOR(Arrays.asList(
            RolePermissionEnum.READ_ALL_PRODUCTS,
            RolePermissionEnum.READ_ONE_PRODUCT,
            RolePermissionEnum.CREATE_PRODUCT,
            RolePermissionEnum.UPDATE_CATEGORY,
            RolePermissionEnum.DISABLED_PRODUCT,
            RolePermissionEnum.READ_ALL_CATEGORIES,
            RolePermissionEnum.READ_ONE_CATEGORY,
            RolePermissionEnum.CREATE_CATEGORY,
            RolePermissionEnum.UPDATE_CATEGORY,
            RolePermissionEnum.DISABLED_CATEGORY,
            RolePermissionEnum.READ_MY_PROFILE

    )),
    ASSISTANT_ADMINISTRATOR(Arrays.asList(
            RolePermissionEnum.READ_ALL_PRODUCTS,
            RolePermissionEnum.READ_ONE_PRODUCT,
            RolePermissionEnum.UPDATE_CATEGORY,
            RolePermissionEnum.READ_ALL_CATEGORIES,
            RolePermissionEnum.READ_ONE_CATEGORY,
            RolePermissionEnum.UPDATE_CATEGORY,
            RolePermissionEnum.READ_MY_PROFILE
    )),
    CUSTOMER(List.of(
            RolePermissionEnum.READ_MY_PROFILE
    ));

    private final List<RolePermissionEnum> rolePermissionEnumList;
}
