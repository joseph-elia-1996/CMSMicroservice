package com.cms.CMSMicroservice.repository;

import java.util.UUID;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.cms.CMSMicroservice.model.Account;

@Repository
public interface AccountsRepository extends CrudRepository<Account, UUID> {

}
