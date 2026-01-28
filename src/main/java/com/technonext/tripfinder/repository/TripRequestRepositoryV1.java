package com.technonext.tripfinder.repository;

import com.technonext.tripfinder.model.entity.TripRequestV1;
import org.springframework.data.cassandra.repository.CassandraRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface TripRequestRepositoryV1 extends CassandraRepository<TripRequestV1, UUID> {
}
