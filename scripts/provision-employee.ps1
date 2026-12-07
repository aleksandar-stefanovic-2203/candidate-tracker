param(
    [Parameter(Mandatory = $true)]
    [string]$Name,

    [Parameter(Mandatory = $true)]
    [string]$Email,

    [Parameter(Mandatory = $true)]
    [SecureString]$Password
)

$passwordMinLength = 12
$passwordMaxLength = 72

$passwordPointer = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($Password)
try {
    $plainPassword = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($passwordPointer)

    if ($plainPassword.Length -lt $passwordMinLength -or $plainPassword.Length -gt $passwordMaxLength) {
        throw "Employee password must contain $passwordMinLength-$passwordMaxLength characters."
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
