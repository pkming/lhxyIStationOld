package com.lhxy.istationdevice.retrofit;

/**
 * @Description:接收数据的单一
 * @author：GaomingShuo
 * @date：${DATA} 10:56
 */
public class Result<T> {
    private String result; // 响应码
    private String message; // 响应码描述
    private String messageType;
    private String nofityId;
    private String contentId;
    private String $id;
    private T data;// 具体的业务有不同的返回参数

    public String get$id() {
        return $id;
    }

    public void set$id(String $id) {
        this.$id = $id;
    }

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getMessageType() {
        return messageType;
    }

    public void setMessageType(String messageType) {
        this.messageType = messageType;
    }

    public String getNofityId() {
        return nofityId;
    }

    public void setNofityId(String nofityId) {
        this.nofityId = nofityId;
    }

    public String getContentId() {
        return contentId;
    }

    public void setContentId(String contentId) {
        this.contentId = contentId;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    @Override
    public String toString() {
        return "Result{" +
                "result='" + result + '\'' +
                ", message='" + message + '\'' +
                ", messageType='" + messageType + '\'' +
                ", nofityId='" + nofityId + '\'' +
                ", contentId='" + contentId + '\'' +
                ", data=" + data +
                '}';
    }
}
