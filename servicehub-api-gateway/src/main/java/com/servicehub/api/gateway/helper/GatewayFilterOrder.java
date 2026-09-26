package com.servicehub.api.gateway.helper;

public final class GatewayFilterOrder {
     private GatewayFilterOrder() {}

    public static final int CORRELATION_ID = -3;   // must exist before anything else can reference it
    public static final int REQUEST_LOGGING = -2;   // wants the correlation id already set, wraps everything after it in timing
    public static final int RATE_LIMIT = -1;         // cheap check — reject abusive callers before spending effort on JWT parsing
    public static final int JWT_AUTH = 0;
}
