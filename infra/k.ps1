# Runs kubectl on the server, for example: .\infra\k.ps1 -n recette get pods
$ip = (Get-Content "$PSScriptRoot\.out\BASE_DOMAIN.txt" -Raw).Trim() -replace '\.sslip\.io$', ''
docker run --rm -v charity-toolbox:/root --entrypoint ssh charity-toolbox -i /root/.ssh/charity "azureuser@$ip" "sudo k3s kubectl $args"
exit $LASTEXITCODE
