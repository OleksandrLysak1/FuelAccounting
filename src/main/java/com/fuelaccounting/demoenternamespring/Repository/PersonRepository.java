package com.fuelaccounting.demoenternamespring.Repository;

import com.fuelaccounting.demoenternamespring.model.Person;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PersonRepository extends JpaRepository<Person, Long> {
}
