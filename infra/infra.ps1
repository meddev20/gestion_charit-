# One command to create or destroy the whole environment:
#   .\infra\infra.ps1 up      .\infra\infra.ps1 down
param([Parameter(Mandatory)][ValidateSet('login','plan','up','down','configure','output')][string]$Action,
      [string]$Location, [string]$VmSize)
$root = Split-Path $PSScriptRoot -Parent
docker build -q -t charity-toolbox "$PSScriptRoot\toolbox" | Out-Null
if ($LASTEXITCODE -ne 0) { throw 'Toolbox build failed. Is Docker Desktop running?' }
# Credentials and SSH key stay in the Docker volume "charity-toolbox", outside the repository
docker run --rm -v "${root}:/work" -v charity-toolbox:/root -e "LOCATION=$Location" -e "VM_SIZE=$VmSize" charity-toolbox $Action
exit $LASTEXITCODE
