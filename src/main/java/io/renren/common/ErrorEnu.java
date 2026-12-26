package io.renren.common;

public enum ErrorEnu {
    SUCCESS(0, "ok"),
    PARAMS_ERROR(4002, "请求参数异常"),
    LABEL_NOBANDING_ERROR(4003, "标签未绑定鸽笼"),
    CAGE_NULL(4004, "空笼");

    private final Integer errorCode;

    private final String errorMsg;

    ErrorEnu(Integer errorCode, String errorMsg) {
        this.errorCode = errorCode;
        this.errorMsg = errorMsg;
    }

    public Integer getErrorCode() {
        return errorCode;
    }

    public String getErrorMsg() {
        return errorMsg;
    }
}
