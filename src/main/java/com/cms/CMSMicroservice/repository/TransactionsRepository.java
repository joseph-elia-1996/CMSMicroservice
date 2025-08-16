package com.cms.CMSMicroservice.repository;

import com.cms.CMSMicroservice.model.Transaction;

import java.util.UUID;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface TransactionsRepository extends CrudRepository<Transaction, UUID> {
}

