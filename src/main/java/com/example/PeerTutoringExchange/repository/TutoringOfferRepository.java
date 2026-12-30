package com.example.PeerTutoringExchange.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.PeerTutoringExchange.model.TutoringOffer;

public interface TutoringOfferRepository extends JpaRepository<TutoringOffer, Long> {

    @Query(value = "select distinct o from TutoringOffer o join o.tags t where lower(t) = lower(:tag)",
            countQuery = "select count(distinct o) from TutoringOffer o join o.tags t where lower(t) = lower(:tag)")
    Page<TutoringOffer> findDistinctByTag(@Param("tag") String tag, Pageable pageable);

    @Query(value = "select o from TutoringOffer o where o.owner.tutorId = :ownerId",
            countQuery = "select count(o) from TutoringOffer o where o.owner.tutorId = :ownerId")
    Page<TutoringOffer> findByOwner_Id(@Param("ownerId") Long ownerId, Pageable pageable);
}
