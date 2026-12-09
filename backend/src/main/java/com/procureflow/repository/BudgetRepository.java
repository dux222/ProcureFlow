package com.procureflow.repository;
import com.procureflow.model.Budget;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;
public interface BudgetRepository extends JpaRepository<Budget,Long> {
 Optional<Budget> findByDepartmentIgnoreCaseAndFiscalYear(String department,Integer fiscalYear);
 @Lock(LockModeType.PESSIMISTIC_WRITE)
 @Query("select b from Budget b where lower(b.department)=lower(:department) and b.fiscalYear=:year")
 Optional<Budget> findForUpdate(@Param("department") String department,@Param("year") Integer year);
}
