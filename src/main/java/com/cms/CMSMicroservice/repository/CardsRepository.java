package com.cms.CMSMicroservice.repository;

import java.util.UUID;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.cms.CMSMicroservice.model.Card;

@Repository
public interface CardsRepository extends CrudRepository<Card, UUID>{

}
