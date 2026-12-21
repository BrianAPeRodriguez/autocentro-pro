package com.autocentro.dto.request;

public class MercadoPagoWebhookRequest {

    private String type;
    private String topic;
    private String action;
    private String id;
    private WebhookData data;

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getTopic() {
        return topic;
    }

    public void setTopic(String topic) {
        this.topic = topic;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public WebhookData getData() {
        return data;
    }

    public void setData(WebhookData data) {
        this.data = data;
    }

    public String eventoTipo() {
        return type != null ? type : topic;
    }

    public String pagoId() {
        if (data != null && data.getId() != null && !data.getId().isBlank()) {
            return data.getId();
        }
        return id;
    }

    public static class WebhookData {

        private String id;

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }
    }
}
