param(
    [Parameter(Mandatory = $true)]
    [string]$Name,

    [Parameter(Mandatory = $true)]
    [string]$Email,

    [Parameter(Mandatory = $true)]
    [SecureString]$Password
)

$passwordPointer = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($Password)
try {
    $plainPassword = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($passwordPointer)

    if ($plainPassword.Length -lt 8 -or $plainPassword.Length -gt 72) {
        throw "Employee password must contain 8-72 characters."
    }

    $env:EMPLOYEE_PROVISION_NAME = $Name
    $env:EMPLOYEE_PROVISION_EMAIL = $Email
    $env:EMPLOYEE_PROVISION_PASSWORD = $plainPassword

    Push-Location (Split-Path -Parent $PSScriptRoot)
    try {
        docker compose up --build -d db api frontend
        if ($LASTEXITCODE -ne 0) {
            throw "Docker Compose failed while starting the application."
        }
    }
    finally {
        Pop-Location
    }
}
finally {
    [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($passwordPointer)
    Remove-Item Env:EMPLOYEE_PROVISION_NAME -ErrorAction SilentlyContinue
    Remove-Item Env:EMPLOYEE_PROVISION_EMAIL -ErrorAction SilentlyContinue
    Remove-Item Env:EMPLOYEE_PROVISION_PASSWORD -ErrorAction SilentlyContinue
}
