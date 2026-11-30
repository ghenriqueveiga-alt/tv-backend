package com.hvs.ws.back.domain.entity.usuario;

public enum UsuarioStatus {

    ACTIVE("AT", "Active"),
    INACTIVE("IN", "Inactive"),
    DELETED("DE", "Deleted");

    private final String code;
    private final String desc;

    UsuarioStatus(String aCode, String aDesc) {
        this.code = aCode;
        this.desc = aDesc;
    }

    public static UsuarioStatus findByCode(String aCode) {
        if (aCode != null) {
            for (UsuarioStatus status : values()) {
                if (aCode.equals(status.getCode())) {
                    return status;
                }
            }
        }
        return null;
    }

    public static UsuarioStatus findByDesc(String aDesc) {
        if (aDesc != null) {
            for (UsuarioStatus status : values()) {
                if (aDesc.equals(status.getDesc())) {
                    return status;
                }
            }
        }
        return null;
    }

    public String getCode() { return code; }
    public String getDesc() { return desc; }
}
