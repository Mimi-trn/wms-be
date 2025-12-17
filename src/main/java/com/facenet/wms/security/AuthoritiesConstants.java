package com.facenet.wms.security;

/**
 * Constants for Spring Security authorities.
 */
public final class AuthoritiesConstants {

    public static final String ADMIN = "WMS_GROUP_ADMIN";

    public static final String USER = "ROLE_USER";

    public static final String ANONYMOUS = "ROLE_ANONYMOUS";

    public static final String KEEPER = "WMS_GROUP_KEEPER";

    public static final String BUYER = "WMS_GROUP_BUYER";

    public static final String QCER = "WMS_GROUP_QCER";

    public static final String SALER = "WMS_GROUP_SALER";
    public static final String CHIEF_ACCOUNTANT = "WMS_GROUP_CHIEF-ACCOUNTANT";
    public static final String WAREHOUSE_STAFF = "WMS_GROUP_WAREHOUSE_STAFF";
    public static final String FCIM_ADMIN = "FCIM_ADMIN";
    private AuthoritiesConstants() {}
}
