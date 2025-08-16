package com.cms.CMSMicroservice.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ResponseBodyEntity {

    @JsonIgnore
    private ObjectMapper mapper;
    private int code;
    private String description;
    private ObjectNode data;

   
    public ResponseBodyEntity() {
        super();
        mapper = new ObjectMapper();
        data = mapper.createObjectNode();
    }


    public void addData(String key, Object value) {
        data.putPOJO(key, value);
    }
}
