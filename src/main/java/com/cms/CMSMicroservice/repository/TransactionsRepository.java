package com.cms.CMSMicroservice.repository;

import com.cms.CMSMicroservice.model.Transaction;

import java.sql.Timestamp;
import java.util.List;
import java.util.UUID;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface TransactionsRepository extends CrudRepository<Transaction, UUID> {
	
	 List<Transaction> findByCardIdAndTransactionDateBetween(UUID cardId, Timestamp from, Timestamp to);
}

