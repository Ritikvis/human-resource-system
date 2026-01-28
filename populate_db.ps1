$ErrorActionPreference = 'Stop'
$baseUrl = "http://localhost:8080/api"

function Post-Req($path, $body, $token=$null) {
    $headers = @{}
    if ($token) { $headers["Authorization"] = "Bearer $token" }
    $json = $body | ConvertTo-Json -Depth 5
    Invoke-RestMethod -Uri "$baseUrl$path" -Method Post -Body $json -ContentType "application/json" -Headers $headers
}

try {
    Write-Host "1. Registering Company..."
    try {
        $comp = Post-Req "/companies/register" @{
            companyName="SeederCorp"; registrationNumber="SC-$(Get-Random)"; 
            contactEmail="info_$(Get-Random)@seedercorp.com"; contactPhone="5555555555"; address="123 Seeder Ln"
        }
    } catch {
        Write-Host "   Company might already exist, assuming ID 1 for fallback."
        $comp = @{ companyId = 1 }
    }
    $compId = $comp.companyId
    Write-Host "   Company ID: $compId"

    Write-Host "2. Creating Departments..."
    try {
        $deptIt = Post-Req "/departments?companyId=$compId" @{ deptName="IT" }
        $deptHr = Post-Req "/departments?companyId=$compId" @{ deptName="HR" }
    } catch {
        Write-Host "   Depts might already exist. Proceeding..."
        $deptIt = @{ deptId = 1; deptCode = "IT01" } # Fallback guess if recreated
        $deptHr = @{ deptId = 2; deptCode = "HR01" }
    }
    Write-Host "   Departments Ready"

    Write-Host "3. Creating Designations..."
    try {
        $desDev = Post-Req "/designation/add" @{ designation="Developer"; deptId=$deptIt.deptId }
        $desMgr = Post-Req "/designation/add" @{ designation="HR Manager"; deptId=$deptHr.deptId }
    } catch { 
        Write-Host "   Designations might exist."
        $desDev = @{ designationId = 1 }
        $desMgr = @{ designationId = 2 }
    }
    Write-Host "   Designations Ready"

    Write-Host "4. Registering Employees..."
    function Create-Emp($role, $name, $email, $deptCode, $desId) {
        $rand = Get-Random
        try {
            # Check if exists by logging in? No, just try register
            Post-Req "/auth/register" @{
                firstName=$name; lastName="User"; email=$email; password="Password@123";
                mobile="9$(Get-Random -Minimum 100000000 -Maximum 999999999)"; gender="MALE"; role=$role;
                companyId=$compId; departmentCode=$deptCode; designationId=$desId;
                basicSalary=5000; houseRentAllowance=2000; medicalAllowance=1000; otherAllowances=500;
                accountNumber="ACC$rand"; bankName="Bank"; ifscCode="IFSC"
            }
        } catch {
            Write-Host "   User $email might exist. Skipping creation."
            return $null
        }
    }

    # Using random emails to ensure fresh run if DB isn't cleared
    $suffix = Get-Random
    $adminEmail = "admin_$suffix@hrms.com"
    $hrEmail    = "hr_$suffix@hrms.com"
    $userEmail  = "user_$suffix@hrms.com"

    $admin = Create-Emp "ADMIN" "Admin" $adminEmail $deptIt.deptCode $desDev.designationId
    $hr    = Create-Emp "HR"    "Harry" $hrEmail    $deptHr.deptCode $desMgr.designationId
    $user  = Create-Emp "USER"  "Ursula" $userEmail $deptIt.deptCode $desDev.designationId
    
    if (!$admin -or !$hr -or !$user) {
        throw "Failed to create one or more users. Please ensure clean DB or unique emails."
    }
    
    Write-Host "   Employees Created: $adminEmail, $hrEmail, $userEmail"

    Write-Host "5. Logging In..."
    $tokenAdmin = (Post-Req "/auth/login" @{ username=$adminEmail; password="Password@123" }).token
    $tokenHr    = (Post-Req "/auth/login" @{ username=$hrEmail;    password="Password@123" }).token
    $tokenUser  = (Post-Req "/auth/login" @{ username=$userEmail;  password="Password@123" }).token
    
    $userId = $user.empId
    $hrId = $hr.empId
    
    Write-Host "6. Simulating Attendance for User (ID: $userId)..."
    Post-Req "/attendance/clock-in?empId=$userId" @{ notes="Morning Shift" } $tokenUser | Out-Null
    Write-Host "   Clocked In"
    Post-Req "/attendance/clock-out?empId=$userId" @{} $tokenUser | Out-Null
    Write-Host "   Clocked Out"

    Write-Host "7. Simulating Leave for User..."
    $leave = Post-Req "/leave/apply?empId=$userId" @{
        fromDate="2026-03-01"; toDate="2026-03-02"; leaveType="SICK"; reason="Viral Fever"
    } $tokenUser
    Write-Host "   Leave Applied (ID: $($leave.leaveId))"

    Write-Host "8. HR Approving Leave..."
    Invoke-RestMethod -Uri "$baseUrl/leave/$($leave.leaveId)/status?status=APPROVED" -Method Put -Headers @{Authorization="Bearer $tokenHr"} | Out-Null
    Write-Host "   Leave Approved"

    Write-Host "9. Admin Generating Payroll for User..."
    # Payroll for JAN 2026 (matching today's date logic in attendance if running today, Jan 19)
    Post-Req "/payroll/generate?empId=$userId&month=JAN&year=2026" @{} $tokenAdmin | Out-Null
    Write-Host "   Payroll Generated"

    Write-Host "`n=== SUCCESS! Database Populated ===="
} catch {
    Write-Host "`nERROR: $($_.Exception.Message)"
    if ($_.Exception.Response) {
        $reader = New-Object System.IO.StreamReader $_.Exception.Response.GetResponseStream()
        Write-Host "Response Body: $($reader.ReadToEnd())"
    }
    exit 1
}
