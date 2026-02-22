package com.ymft.scenic_spot.dao;


import com.ymft.domain.ticket.CTicket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CTicketDao extends JpaRepository<CTicket, Integer>, JpaSpecificationExecutor<CTicket> {

}
