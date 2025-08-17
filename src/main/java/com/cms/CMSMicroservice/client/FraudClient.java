package com.cms.CMSMicroservice.client;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.cloud.openfeign.FeignClient;

import com.cms.CMSMicroservice.FeignConfig;
import com.cms.CMSMicroservice.dto.FraudCheckRequest;
import com.cms.CMSMicroservice.dto.FraudCheckResponse;



@FeignClient(name = "fraudService", url = "${fraud.service.url}" ,
configuration = FeignConfig.class)
public interface FraudClient {

    @PostMapping("/fraud/check")
    FraudCheckResponse check(@RequestBody FraudCheckRequest request);
}
