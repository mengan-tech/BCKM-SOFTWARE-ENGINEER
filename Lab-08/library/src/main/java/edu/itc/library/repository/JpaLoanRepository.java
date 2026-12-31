package edu.itc.library.repository;

import edu.itc.library.domain.Loan;
import edu.itc.library.domain.LoanRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface JpaLoanRepository extends JpaRepository<Loan, UUID>, LoanRepository {
    @Override
    @Query("select l from Loan l where l.returnedOn is null and l.dueOn < :today")
    List<Loan> findOverdue(@Param("today") LocalDate today);
}