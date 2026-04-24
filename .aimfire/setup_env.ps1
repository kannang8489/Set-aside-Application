# Setup environment variables from additional_settings.json
function Create-EnvFile {
    param (
        [string]$TargetPath,
        [string]$JsonKey
    )
    
    $scriptDir = Split-Path -Parent $MyInvocation.ScriptName
    $jsonPath = Join-Path $scriptDir "additional_settings.json"
    
    if (-not (Test-Path $jsonPath)) {
        Write-Error "additional_settings.json not found at $jsonPath"
        exit 1
    }
    
    $config = Get-Content $jsonPath | ConvertFrom-Json
    $envVars = $config.$JsonKey
    
    if (-not $envVars) {
        Write-Error "Key '$JsonKey' not found in additional_settings.json"
        exit 1
    }
    
    $envContent = ""
    $envVars.PSObject.Properties | ForEach-Object {
        $envContent += "$($_.Name)=$($_.Value)`n"
    }
    
    $parentDir = Split-Path -Parent $scriptDir
    $fullPath = Join-Path $parentDir $TargetPath
    
    Set-Content -Path $fullPath -Value $envContent.TrimEnd()
    Write-Host "Created $fullPath"
}

# Create client .env file
Create-EnvFile -TargetPath "client\.env" -JsonKey "client-env"

# Create server .env file (at root)
Create-EnvFile -TargetPath ".env" -JsonKey "server-env"

Write-Host "Environment files created successfully!"
