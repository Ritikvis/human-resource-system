# HRMS System Documentation

## 1. System Overview

This Human Resource Management System (HRMS) handles the end-to-end lifecycle of an employee's daily operations, from **Onboarding** to **Payroll Generation**.

---

## 2. Database Schema (ER Diagram)

The following diagram illustrates how the entities in the system relate to each other.

```mermaid
erDiagram
    COMPANY ||--|{ DEPARTMENT : has
    COMPANY ||--|{ EMPLOYEE : employs
    DEPARTMENT ||--|{ DESIGNATION : contains
    DEPARTMENT ||--|{ EMPLOYEE : "assigned to"
    DESIGNATION ||--|{ EMPLOYEE : "holds role"

    EMPLOYEE ||--|| SALARY_DETAIL : has
    EMPLOYEE ||--|{ ATTENDANCE : "marks daily"
    EMPLOYEE ||--|{ LEAVE : "applies for"
    EMPLOYEE ||--|{ PAYROLL : "receives monthly"

    COMPANY {
        int companyId PK
        string companyName
    }
    DEPARTMENT {
        int deptId PK
        string deptName
        string deptCode
    }
    DESIGNATION {
        int designationId PK
        string designation
    }
    EMPLOYEE {
        int empId PK
        string email
        string role
        boolean isActive
    }
    ATTENDANCE {
        int id PK
        date date
        time checkIn
        time checkOut
        string status
    }
    LEAVE {
        int leaveId PK
        date fromDate
        date toDate
        string status
    }
    PAYROLL {
        int payrollId PK
        string month
        decimal netSalary
        string status
    }
```

---

## 3. Operational Flow

### A. The Dependency Chain

Dependencies dictate the order of creation. You cannot build the roof before the foundation.

```mermaid
graph TD
    subgraph Setup Phase
    ID1[1. Company] --> ID2[2. Department]
    ID2 --> ID3[3. Designation]
    ID1 --> ID4[4. Employee]
    ID2 --> ID4
    ID3 --> ID4
    end

    subgraph Operations Phase
    ID4 --> Ops1[Attendance]
    ID4 --> Ops2[Leave]
    Ops1 --> Pay[Payroll Generation]
    Ops2 --> Pay
    ID4 --> Pay
    end

    style Start fill:#f9f,stroke:#333
```

---

## 4. Module Workflows

### Attendance Logic

- **Clock In**: Sets `checkIn` time. Status = `PRESENT`.
- **Clock Out**: Sets `checkOut` time. Calculates `workingHours`.
- **Constraints**: One record per employee per day.

### Leave Logic

- **Apply**: Employee requests leave. Status starts as `PENDING`.
- **Approve/Reject**: Admin Updates status.
- **Impact**: `APPROVED` unpaid leaves reduce the `PresentDays` count in Payroll.

### Payroll Logic (Calculation)

The system calculates salary using the formula:
$$ \text{Net Pay} = \left( \frac{\text{Gross Salary}}{30} \right) \times \text{Present Days} $$

---

## 5. Quick Links

- [Setup Guide](setup_guide.md)
- [Attendance API](attendance_guide.md)
- [Leave API](leave_guide.md)
- [Payroll API](payroll_guide.md)
