package com.cms.CMSMicroservice.model;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;


public class ResponseBuilder {

    private HttpStatus httpStatus;
    private HttpHeaders headers;
    private ResponseBodyEntity responseBodyEntity;

    private ResponseBuilder() {
        this.httpStatus = HttpStatus.OK;
        this.headers = new HttpHeaders();
        this.responseBodyEntity = new ResponseBodyEntity();
    }

    public static ResponseBuilder getInstance() {
        return new ResponseBuilder();
    }

    public ResponseBuilder setHttpStatus(HttpStatus httpStatus) {
        this.httpStatus = httpStatus;
        return this;
    }

    public ResponseBuilder addHttpHeader(String headerKey, String headerValue) {
        this.headers.add(headerKey, headerValue);
        return this;
    }

    public ResponseBuilder setHttpResponseEntityResultCode(int responseCode) {
        this.responseBodyEntity.setCode(responseCode);
        this.responseBodyEntity.setDescription(ResponseCode.getDescription(responseCode));
        return this;
    }

    public ResponseBuilder setHttpResponseEntityResultDescription(String description) {
        this.responseBodyEntity.setDescription(description);
        return this;
    }

    public ResponseBuilder addHttpResponseEntityData(String objectKey, Object data) {
        this.responseBodyEntity.addData(objectKey, data);
        return this;
    }

    public ResponseBuilder setHttpResponseEntity(ResponseBodyEntity responseBodyEntity) {
        this.responseBodyEntity = responseBodyEntity;
        return this;
    }

    public ResponseBodyEntity getHttpResponseEntity() {
        return this.responseBodyEntity;
    }
    
	public ResponseEntity<?> returnClientResponse() {
		return new ResponseEntity<Object>(this.responseBodyEntity, this.headers, this.httpStatus);
	}

	public ResponseBodyEntity getResponse() {
		return this.responseBodyEntity;
	}

}
